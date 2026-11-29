<?php

namespace Database\Factories;

use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;

/**
 * Clearly synthetic app users ("Demo user 042", @example.test). No real people.
 *
 * @extends Factory<User>
 */
class UserFactory extends Factory
{
    protected static ?string $password;

    public function definition(): array
    {
        $n = fake()->unique()->numberBetween(1, 99999);

        return [
            'name' => sprintf('Demo user %03d', $n),
            'email' => sprintf('demo.user%03d@example.test', $n),
            'phone' => null,
            'email_verified_at' => now(),
            'password' => static::$password ??= Hash::make('password'),
            'helper_opt_in' => false,
            'is_paused' => false,
            'remember_token' => Str::random(10),
        ];
    }

    public function helper(): static
    {
        return $this->state(['helper_opt_in' => true]);
    }

    public function paused(): static
    {
        return $this->state(['is_paused' => true]);
    }

    public function unverified(): static
    {
        return $this->state(['email_verified_at' => null]);
    }
}
