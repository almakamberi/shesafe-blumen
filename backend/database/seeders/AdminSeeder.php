<?php

namespace Database\Seeders;

use App\Models\Admin;
use Illuminate\Database\Seeder;

/** Creates (or updates) the admin login from ADMIN_* values in .env. */
class AdminSeeder extends Seeder
{
    public function run(): void
    {
        $email = config('blumen.admin.email');
        $password = config('blumen.admin.password');

        if (blank($email) || blank($password)) {
            $this->command?->warn('ADMIN_EMAIL / ADMIN_PASSWORD are not set in .env, so no admin login was created.');

            return;
        }

        Admin::updateOrCreate(
            ['email' => $email],
            ['name' => config('blumen.admin.name'), 'password' => $password],
        );

        $this->command?->info("Admin login ready for {$email}.");
    }
}
