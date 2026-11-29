<?php

namespace Tests\Feature;

use App\Filament\Widgets\OperateStats;
use App\Models\Admin;
use App\Models\Alert;
use App\Models\Mentor;
use App\Models\MentorSession;
use App\Models\User;
use Database\Seeders\AdminSeeder;
use Database\Seeders\DatabaseSeeder;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Hash;
use Livewire\Livewire;
use Tests\TestCase;

class SeedingAndStatsTest extends TestCase
{
    use RefreshDatabase;

    public function test_admin_login_comes_from_config(): void
    {
        config([
            'blumen.admin.email' => 'admin@blumen.test',
            'blumen.admin.password' => 'test-only-password',
        ]);

        $this->seed(AdminSeeder::class);
        $this->seed(AdminSeeder::class); // running twice does not duplicate

        $admin = Admin::sole();
        $this->assertSame('admin@blumen.test', $admin->email);
        $this->assertTrue(Hash::check('test-only-password', $admin->password));
    }

    public function test_no_admin_is_created_without_credentials(): void
    {
        config(['blumen.admin.email' => null, 'blumen.admin.password' => null]);

        $this->seed(AdminSeeder::class);

        $this->assertSame(0, Admin::count());
    }

    public function test_demo_data_is_clearly_synthetic(): void
    {
        $this->seed(DatabaseSeeder::class);

        $this->assertGreaterThan(0, User::count());
        $this->assertTrue(User::pluck('email')->every(fn ($e) => str_ends_with($e, '@example.test')));
        $this->assertTrue(Mentor::pluck('name')->every(fn ($n) => str_starts_with($n, 'Demo ')));
        $this->assertSame(1, Alert::active()->count());
        $this->assertSame(0, Alert::where('status', '!=', 'active')->whereNotNull('latitude')->count());
    }

    public function test_dashboard_stats(): void
    {
        $this->actingAs(Admin::factory()->create(), 'admin');

        Mentor::factory()->count(2)->create();
        Mentor::factory()->approved()->create();
        MentorSession::factory()->create(['starts_at' => now()]);
        MentorSession::factory()->create(['starts_at' => now()->addWeeks(3)]);
        Alert::factory()->active()->create();
        Alert::factory()->create();
        User::factory()->count(3)->helper()->create();
        User::factory()->helper()->paused()->create();

        Livewire::test(OperateStats::class)
            ->assertSeeInOrder([
                'Mentors waiting for vetting', '2',
                'Sessions this week', '1',
                'Active alerts', '1',
                'Opted-in helpers', '4', '3 receiving alerts, 1 paused',
            ]);
    }
}
