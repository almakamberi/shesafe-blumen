<?php

namespace Database\Factories;

use App\Models\Admin;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;

/** @extends Factory<Admin> */
class AdminFactory extends Factory
{
    public function definition(): array
    {
        $n = fake()->unique()->numberBetween(1, 9999);

        return [
            'name' => "Demo admin {$n}",
            'email' => "demo.admin{$n}@example.test",
            'password' => Hash::make('password'),
            'remember_token' => Str::random(10),
        ];
    }
}
