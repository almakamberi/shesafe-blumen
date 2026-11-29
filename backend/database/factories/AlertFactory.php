<?php

namespace Database\Factories;

use App\Enums\AlertStatus;
use App\Models\Alert;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Str;

/** @extends Factory<Alert> */
class AlertFactory extends Factory
{
    public function definition(): array
    {
        $created = now()->subMinutes(fake()->numberBetween(60, 60 * 24 * 14));
        $phones = fake()->numberBetween(0, 25);

        return [
            'alert_uid' => (string) Str::uuid(),
            'sender_pseudonym' => static::pseudonym(),
            'status' => AlertStatus::Ended,
            'latitude' => null,
            'longitude' => null,
            'phones_reached' => $phones,
            'responders_count' => fake()->numberBetween(0, min(4, $phones)),
            'created_at' => $created,
            'ended_at' => (clone $created)->addMinutes(fake()->numberBetween(3, 40)),
        ];
    }

    /** A live alert. Synthetic coordinates scattered around central Prishtina. */
    public function active(): static
    {
        return $this->state(fn () => [
            'status' => AlertStatus::Active,
            'latitude' => fake()->latitude(42.655, 42.670),
            'longitude' => fake()->longitude(21.150, 21.175),
            'created_at' => now()->subMinutes(fake()->numberBetween(1, 8)),
            'ended_at' => null,
        ]);
    }

    public function expired(): static
    {
        return $this->state(['status' => AlertStatus::Expired, 'responders_count' => 0]);
    }

    public static function pseudonym(): string
    {
        return 'Lumen-'.strtoupper(Str::random(4));
    }
}
