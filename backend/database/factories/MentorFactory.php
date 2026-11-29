<?php

namespace Database\Factories;

use App\Enums\MentorType;
use App\Enums\VettingStatus;
use App\Models\Mentor;
use App\Models\PartnerOrganisation;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * Clearly synthetic mentors. No real people.
 *
 * @extends Factory<Mentor>
 */
class MentorFactory extends Factory
{
    public function definition(): array
    {
        $n = fake()->unique()->numberBetween(1, 9999);

        return [
            'name' => sprintf('Demo mentor %02d', $n),
            'email' => sprintf('demo.mentor%02d@example.test', $n),
            'type' => MentorType::Volunteer,
            'partner_organisation_id' => null,
            'focus' => fake()->randomElement([
                'Moving to a new city',
                'Getting home safely at night',
                'Confidence at work',
                'Studying and careers',
                'Talking through a hard week',
            ]),
            'bio' => 'Synthetic mentor profile for the demo.',
            'vetting_status' => VettingStatus::Pending,
        ];
    }

    public function professional(?PartnerOrganisation $partner = null): static
    {
        return $this->state(fn () => [
            'type' => MentorType::Professional,
            'partner_organisation_id' => $partner?->getKey() ?? PartnerOrganisation::factory(),
        ]);
    }

    public function approved(): static
    {
        return $this->state(['vetting_status' => VettingStatus::Approved])
            ->afterMaking(fn (Mentor $m) => $m->vetted_at = now()->subDays(fake()->numberBetween(1, 30)));
    }

    public function rejected(): static
    {
        return $this->state(['vetting_status' => VettingStatus::Rejected])
            ->afterMaking(fn (Mentor $m) => $m->vetted_at = now()->subDays(fake()->numberBetween(1, 30)));
    }
}
