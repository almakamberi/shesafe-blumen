<?php

namespace Database\Factories;

use App\Enums\PartnerType;
use App\Models\PartnerOrganisation;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * Clearly synthetic partner organisations. No real organisations.
 *
 * @extends Factory<PartnerOrganisation>
 */
class PartnerOrganisationFactory extends Factory
{
    public function definition(): array
    {
        $type = fake()->randomElement(PartnerType::cases());
        $n = fake()->unique()->numberBetween(1, 999);
        $slug = "demo-partner-{$n}";

        return [
            'name' => "Demo partner {$n} ({$type->getLabel()})",
            'type' => $type,
            'contact_email' => "contact@{$slug}.example.test",
            'website' => "https://{$slug}.example.test",
            'notes' => 'Synthetic record for the demo.',
            'is_active' => true,
        ];
    }
}
