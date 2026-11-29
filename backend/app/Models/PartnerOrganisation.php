<?php

namespace App\Models;

use App\Enums\PartnerType;
use Database\Factories\PartnerOrganisationFactory;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class PartnerOrganisation extends Model
{
    /** @use HasFactory<PartnerOrganisationFactory> */
    use HasFactory;

    protected $fillable = ['name', 'type', 'contact_email', 'website', 'notes', 'is_active'];

    protected function casts(): array
    {
        return [
            'type' => PartnerType::class,
            'is_active' => 'boolean',
        ];
    }

    public function mentors(): HasMany
    {
        return $this->hasMany(Mentor::class);
    }
}
