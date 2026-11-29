<?php

namespace App\Models;

use App\Enums\MentorType;
use App\Enums\VettingStatus;
use Database\Factories\MentorFactory;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Mentor extends Model
{
    /** @use HasFactory<MentorFactory> */
    use HasFactory;

    protected $fillable = [
        'name',
        'email',
        'type',
        'partner_organisation_id',
        'focus',
        'bio',
        'vetting_status',
        'vetting_note',
    ];

    protected function casts(): array
    {
        return [
            'type' => MentorType::class,
            'vetting_status' => VettingStatus::class,
            'vetted_at' => 'datetime',
        ];
    }

    public function partnerOrganisation(): BelongsTo
    {
        return $this->belongsTo(PartnerOrganisation::class);
    }

    public function vettedBy(): BelongsTo
    {
        return $this->belongsTo(Admin::class, 'vetted_by');
    }

    public function sessions(): HasMany
    {
        return $this->hasMany(MentorSession::class);
    }

    public function approve(?Admin $by = null, ?string $note = null): void
    {
        $this->recordVetting(VettingStatus::Approved, $by, $note);
    }

    public function reject(?Admin $by = null, ?string $note = null): void
    {
        $this->recordVetting(VettingStatus::Rejected, $by, $note);
    }

    private function recordVetting(VettingStatus $status, ?Admin $by, ?string $note): void
    {
        $this->vetting_status = $status;
        $this->vetted_at = now();
        $this->vetted_by = $by?->getKey();
        $this->vetting_note = $note;
        $this->save();
    }
}
