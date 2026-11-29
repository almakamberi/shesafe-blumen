<?php

namespace Database\Factories;

use App\Models\Circle;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/** @extends Factory<Circle> */
class CircleFactory extends Factory
{
    public function definition(): array
    {
        return [
            'name' => 'Demo circle '.fake()->unique()->numberBetween(1, 999),
            'owner_id' => User::factory(),
            'description' => 'Synthetic circle for the demo.',
        ];
    }
}
