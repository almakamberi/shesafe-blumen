<?php

namespace Database\Factories;

use App\Enums\SessionMode;
use App\Enums\SessionStatus;
use App\Models\Mentor;
use App\Models\MentorSession;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/** @extends Factory<MentorSession> */
class MentorSessionFactory extends Factory
{
    public function definition(): array
    {
        return [
            'mentor_id' => Mentor::factory()->approved(),
            'user_id' => User::factory(),
            'starts_at' => now()->addDays(fake()->numberBetween(1, 14))->setTime(fake()->numberBetween(9, 19), 0),
            'mode' => fake()->randomElement(SessionMode::cases()),
            'duration_minutes' => fake()->randomElement([30, 45, 60]),
            'status' => SessionStatus::Scheduled,
            'notes' => null,
        ];
    }
}
