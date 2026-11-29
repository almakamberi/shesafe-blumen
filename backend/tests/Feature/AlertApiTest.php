<?php

namespace Tests\Feature;

use App\Enums\AlertStatus;
use App\Models\Alert;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Str;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class AlertApiTest extends TestCase
{
    use RefreshDatabase;

    private function send(array $overrides = []): array
    {
        return $this->postJson('/api/alerts', [
            'sender_pseudonym' => 'Lumen-TEST',
            'latitude' => 42.662914,
            'longitude' => 21.165503,
            ...$overrides,
        ])->assertCreated()->json();
    }

    public function test_sign_in_returns_a_token_that_works(): void
    {
        $user = User::factory()->create(['password' => 'test-only-password']);

        $token = $this->postJson('/api/login', [
            'email' => $user->email,
            'password' => 'test-only-password',
            'device_name' => 'Test phone',
        ])->assertOk()->json('token');

        $this->withToken($token)->getJson('/api/user')->assertOk()->assertJson(['id' => $user->id]);
    }

    public function test_wrong_password_is_refused(): void
    {
        $user = User::factory()->create(['password' => 'test-only-password']);

        $this->postJson('/api/login', ['email' => $user->email, 'password' => 'nope', 'device_name' => 'Test phone'])
            ->assertUnprocessable();
    }

    public function test_alerts_need_a_signed_in_user(): void
    {
        $this->postJson('/api/alerts', ['sender_pseudonym' => 'Lumen-TEST', 'latitude' => 42.66, 'longitude' => 21.16])
            ->assertUnauthorized();
    }

    public function test_sending_an_alert_logs_it_without_linking_the_account(): void
    {
        Sanctum::actingAs(User::factory()->create());
        $uid = (string) Str::uuid();

        $json = $this->send(['alert_uid' => $uid]);

        $this->assertSame($uid, $json['alert_uid']);
        $this->assertSame('active', $json['status']);
        $this->assertSame(0, $json['phones_reached']);
        $this->assertSame(0, $json['responders_count']);
        $this->assertTrue($json['location_stored']);
        $this->assertNotEmpty($json['control_token']);
        $this->assertArrayNotHasKey('latitude', $json);
        $this->assertArrayNotHasKey('longitude', $json);

        $alert = Alert::where('alert_uid', $uid)->sole();
        $this->assertSame(AlertStatus::Active, $alert->status);
        $this->assertNotContains('user_id', array_keys($alert->getAttributes()));
        $this->assertNotSame($json['control_token'], $alert->control_token_hash);
    }

    public function test_the_same_alert_cannot_be_sent_twice(): void
    {
        Sanctum::actingAs(User::factory()->create());
        $uid = (string) Str::uuid();
        $this->send(['alert_uid' => $uid]);

        $this->postJson('/api/alerts', ['alert_uid' => $uid, 'sender_pseudonym' => 'Lumen-TEST', 'latitude' => 1, 'longitude' => 1])
            ->assertUnprocessable()
            ->assertJsonValidationErrors('alert_uid');
    }

    public function test_the_sending_phone_can_update_counts(): void
    {
        Sanctum::actingAs(User::factory()->create());
        $json = $this->send();

        $this->withHeader('X-Alert-Token', $json['control_token'])
            ->patchJson("/api/alerts/{$json['alert_uid']}", ['phones_reached' => 14, 'responders_count' => 2])
            ->assertOk()
            ->assertJson(['phones_reached' => 14, 'responders_count' => 2]);

        // Counts never go down.
        $this->withHeader('X-Alert-Token', $json['control_token'])
            ->patchJson("/api/alerts/{$json['alert_uid']}", ['phones_reached' => 3])
            ->assertOk()
            ->assertJson(['phones_reached' => 14]);
    }

    public function test_other_phones_cannot_change_an_alert(): void
    {
        Sanctum::actingAs(User::factory()->create());
        $json = $this->send();

        $this->patchJson("/api/alerts/{$json['alert_uid']}", ['phones_reached' => 99])->assertForbidden();
        $this->withHeader('X-Alert-Token', 'wrong')->postJson("/api/alerts/{$json['alert_uid']}/end")->assertForbidden();

        $this->assertSame(AlertStatus::Active, Alert::sole()->status);
    }

    public function test_ending_an_alert_deletes_the_location(): void
    {
        Sanctum::actingAs(User::factory()->create());
        $json = $this->send();

        $this->withHeader('X-Alert-Token', $json['control_token'])
            ->postJson("/api/alerts/{$json['alert_uid']}/end")
            ->assertOk()
            ->assertJson(['status' => 'ended', 'location_stored' => false]);

        $alert = Alert::sole();
        $this->assertNull($alert->latitude);
        $this->assertNotNull($alert->ended_at);

        // Ending twice is fine; updating an ended alert is refused.
        $this->withHeader('X-Alert-Token', $json['control_token'])->postJson("/api/alerts/{$json['alert_uid']}/end")->assertOk();
        $this->withHeader('X-Alert-Token', $json['control_token'])
            ->patchJson("/api/alerts/{$json['alert_uid']}", ['latitude' => 1, 'longitude' => 1])
            ->assertStatus(409);
        $this->assertNull(Alert::sole()->latitude);
    }

    public function test_unknown_or_malformed_alert_ids_are_404(): void
    {
        Sanctum::actingAs(User::factory()->create());

        $this->postJson('/api/alerts/'.Str::uuid().'/end')->assertNotFound();
        $this->postJson('/api/alerts/not-a-uuid/end')->assertNotFound();
    }

    public function test_quiet_alerts_expire_and_lose_their_location(): void
    {
        config(['blumen.alert_expire_minutes' => 60]);
        $quiet = Alert::factory()->active()->create(['updated_at' => now()->subMinutes(61)]);
        $live = Alert::factory()->active()->create(['updated_at' => now()->subMinutes(5)]);

        $this->artisan('alerts:expire')->assertSuccessful();

        $this->assertSame(AlertStatus::Expired, $quiet->fresh()->status);
        $this->assertFalse($quiet->fresh()->hasLocation());
        $this->assertSame(AlertStatus::Active, $live->fresh()->status);
        $this->assertTrue($live->fresh()->hasLocation());
    }

    public function test_an_api_alert_shows_up_in_the_admin(): void
    {
        Sanctum::actingAs(User::factory()->create());
        $json = $this->send(['sender_pseudonym' => 'Lumen-API1']);

        $this->actingAs(\App\Models\Admin::factory()->create(), 'admin')
            ->get('/admin/alerts')
            ->assertOk()
            ->assertSee('Lumen-API1')
            ->assertSee(substr($json['alert_uid'], 0, 8))
            ->assertDontSee('42.662914');
    }
}
