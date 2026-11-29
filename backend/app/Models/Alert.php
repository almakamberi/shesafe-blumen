<?php

namespace App\Models;

use App\Enums\AlertStatus;
use Database\Factories\AlertFactory;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Support\Str;

/**
 * One alert, as logged by the server.
 *
 * Privacy rules from PRODUCT.md:
 * - The sender is known only by a rotating pseudonym; there is no user_id.
 * - A precise location exists only while the alert is active. Saving an alert
 *   in any other state wipes it (and Postgres has a CHECK constraint too).
 * - The admin never shows coordinates, not even for active alerts.
 */
class Alert extends Model
{
    /** @use HasFactory<AlertFactory> */
    use HasFactory;

    protected $fillable = [
        'alert_uid',
        'sender_pseudonym',
        'status',
        'latitude',
        'longitude',
        'phones_reached',
        'responders_count',
        'ended_at',
    ];

    protected $attributes = [
        'phones_reached' => 0,
        'responders_count' => 0,
    ];

    /** Never serialise coordinates or the control token hash (API responses, logs, exports). */
    protected $hidden = ['latitude', 'longitude', 'control_token_hash'];

    protected function casts(): array
    {
        return [
            'status' => AlertStatus::class,
            'ended_at' => 'datetime',
            'phones_reached' => 'integer',
            'responders_count' => 'integer',
        ];
    }

    protected static function booted(): void
    {
        static::creating(function (Alert $alert) {
            $alert->alert_uid ??= (string) Str::uuid();
        });

        static::saving(function (Alert $alert) {
            if ($alert->status !== AlertStatus::Active) {
                $alert->latitude = null;
                $alert->longitude = null;
                $alert->ended_at ??= now();
            }
        });
    }

    public function scopeActive(Builder $query): Builder
    {
        return $query->where('status', AlertStatus::Active);
    }

    /** "I'm safe, end alert", or the alert ran out. Wipes the location. */
    public function end(AlertStatus $as = AlertStatus::Ended): void
    {
        $this->status = $as;
        $this->ended_at = now();
        $this->save();
    }

    /** Creates a fresh control token, stores its hash, and returns the plain token once. */
    public function issueControlToken(): string
    {
        $token = Str::random(48);
        $this->control_token_hash = hash('sha256', $token);

        return $token;
    }

    public function controlTokenMatches(?string $token): bool
    {
        return filled($token)
            && filled($this->control_token_hash)
            && hash_equals($this->control_token_hash, hash('sha256', $token));
    }

    /** Active alerts with no update for this many minutes are expired (and lose their location). */
    public function scopeStale(Builder $query, int $minutes): Builder
    {
        return $query->active()->where('updated_at', '<', now()->subMinutes($minutes));
    }

    public function hasLocation(): bool
    {
        return $this->latitude !== null && $this->longitude !== null;
    }
}
