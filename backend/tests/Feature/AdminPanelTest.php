<?php

namespace Tests\Feature;

use App\Models\Admin;
use App\Models\Alert;
use App\Models\Circle;
use App\Models\Mentor;
use App\Models\MentorSession;
use App\Models\PartnerOrganisation;
use App\Models\User;
use Database\Seeders\DatabaseSeeder;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class AdminPanelTest extends TestCase
{
    use RefreshDatabase;

    public function test_guests_are_sent_to_the_login_page(): void
    {
        $this->get('/admin')->assertRedirect('/admin/login');
        $this->get('/admin/login')->assertOk();
    }

    public function test_the_admin_uses_the_app_design_tokens(): void
    {
        $this->get('/admin/login')
            ->assertOk()
            ->assertSee('css/blumen/admin.css', false)
            ->assertSee('css/blumen/fonts.css', false)
            ->assertSee('--bl-ground:#000000', false)
            ->assertSee('--bl-alert:#FF3B30', false);
    }

    public function test_app_users_cannot_open_the_admin(): void
    {
        $this->actingAs(User::factory()->create(), 'web')
            ->get('/admin')
            ->assertRedirect('/admin/login');
    }

    public function test_every_admin_page_loads_with_demo_data(): void
    {
        $this->seed(DatabaseSeeder::class);
        $this->actingAs(Admin::factory()->create(), 'admin');

        $pages = [
            '/admin',
            '/admin/users', '/admin/users/create', '/admin/users/'.User::first()->id.'/edit',
            '/admin/mentors', '/admin/mentors/create', '/admin/mentors/'.Mentor::first()->id.'/edit',
            '/admin/mentors?tab=pending',
            '/admin/partner-organisations', '/admin/partner-organisations/create',
            '/admin/partner-organisations/'.PartnerOrganisation::first()->id.'/edit',
            '/admin/mentor-sessions', '/admin/mentor-sessions/create',
            '/admin/mentor-sessions/'.MentorSession::first()->id.'/edit',
            '/admin/circles', '/admin/circles/create', '/admin/circles/'.Circle::first()->id.'/edit',
            '/admin/alerts', '/admin/alerts/'.Alert::first()->id,
        ];

        foreach ($pages as $page) {
            $this->get($page)->assertOk();
        }
    }

    public function test_alerts_are_read_only(): void
    {
        $this->actingAs(Admin::factory()->create(), 'admin');
        $alert = Alert::factory()->create();

        $this->get('/admin/alerts/create')->assertNotFound();
        $this->get("/admin/alerts/{$alert->id}/edit")->assertNotFound();
    }

    public function test_alert_pages_never_show_coordinates(): void
    {
        $this->actingAs(Admin::factory()->create(), 'admin');
        $alert = Alert::factory()->active()->create(['latitude' => 42.661234, 'longitude' => 21.164321]);

        foreach (['/admin/alerts', "/admin/alerts/{$alert->id}"] as $page) {
            $this->get($page)
                ->assertOk()
                ->assertSee($alert->sender_pseudonym)
                ->assertDontSee('42.661234')
                ->assertDontSee('21.164321');
        }
    }
}
