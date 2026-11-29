<?php

namespace App\Models;

use App\Enums\SessionMode;
use App\Enums\SessionStatus;
use Database\Factories\MentorSessionFactory;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class MentorSession extends Model
{
    /** @use HasFactory<MentorSessionFactory> */
    use HasFactory;

    protected $fillable = ['mentor_id', 'user_id', 'starts_at', 'mode', 'duration_minutes', 'status', 'notes'];

    protected function casts(): array
    {
        return [
            'starts_at' => 'datetime',
            'mode' => SessionMode::class,
            'status' => SessionStatus::class,
            'duration_minutes' => 'integer',
        ];
    }

    public function mentor(): BelongsTo
    {
        return $this->belongsTo(Mentor::class);
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function scopeThisWeek(Builder $query): Builder
    {
        return $query->whereBetween('starts_at', [now()->startOfWeek(), now()->endOfWeek()]);
    }
}
