<?php

namespace App\Models;

use Database\Factories\UserFactory;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Relations\BelongsToMany;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Foundation\Auth\User as Authenticatable;
use Illuminate\Notifications\Notifiable;
use Laravel\Sanctum\HasApiTokens;

/**
 * A woman using the b.lumen app. She signs in from the phone with a Sanctum
 * token; she never signs in to the admin (team members are {@see Admin}).
 */
class User extends Authenticatable
{
    /** @use HasFactory<UserFactory> */
    use HasApiTokens, HasFactory, Notifiable;

    protected $fillable = [
        'name',
        'email',
        'phone',
        'password',
        'helper_opt_in',
        'is_paused',
    ];

    protected $hidden = [
        'password',
        'remember_token',
    ];

    protected function casts(): array
    {
        return [
            'email_verified_at' => 'datetime',
            'helper_opted_in_at' => 'datetime',
            'helper_opt_in' => 'boolean',
            'is_paused' => 'boolean',
            'password' => 'hashed',
        ];
    }

    protected static function booted(): void
    {
        static::saving(function (User $user) {
            if ($user->isDirty('helper_opt_in')) {
                $user->helper_opted_in_at = $user->helper_opt_in ? now() : null;
            }
        });
    }

    /** Helpers who will currently receive nearby alerts. */
    public function scopeAvailableHelpers(Builder $query): Builder
    {
        return $query->where('helper_opt_in', true)->where('is_paused', false);
    }

    public function ownedCircles(): HasMany
    {
        return $this->hasMany(Circle::class, 'owner_id');
    }

    public function circles(): BelongsToMany
    {
        return $this->belongsToMany(Circle::class)->withTimestamps();
    }

    public function mentorSessions(): HasMany
    {
        return $this->hasMany(MentorSession::class);
    }
}
