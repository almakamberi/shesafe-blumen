<?php

namespace Tests\Feature;

use App\Enums\AlertStatus;
use App\Models\Alert;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class AlertPrivacyTest extends TestCase
{
    use RefreshDatabase;

    public function test_an_active_alert_keeps_its_location(): void
    {
        $alert = Alert::factory()->active()->create();

        $this->assertTrue($alert->fresh()->hasLocation());
    }

    public function test_ending_an_alert_deletes_its_location(): void
    {
        $alert = Alert::factory()->active()->create();

        $alert->end();

        $alert->refresh();
        $this->assertSame(AlertStatus::Ended, $alert->status);
        $this->assertNotNull($alert->ended_at);
        $this->assertNull($alert->latitude);
        $this->assertNull($alert->longitude);
    }

    public function test_an_expired_alert_deletes_its_location(): void
    {
        $alert = Alert::factory()->active()->create();

        $alert->end(AlertStatus::Expired);

        $this->assertFalse($alert->fresh()->hasLocation());
    }

    public function test_a_finished_alert_cannot_be_saved_with_a_location(): void
    {
        $alert = Alert::factory()->create(['latitude' => 42.66, 'longitude' => 21.16]);

        $this->assertFalse($alert->fresh()->hasLocation());
    }

    public function test_coordinates_are_never_serialised(): void
    {
        $alert = Alert::factory()->active()->create();

        $this->assertArrayNotHasKey('latitude', $alert->toArray());
        $this->assertArrayNotHasKey('longitude', $alert->toArray());
    }

    public function test_new_alerts_get_an_id(): void
    {
        $alert = Alert::create(['sender_pseudonym' => 'Lumen-TEST', 'status' => AlertStatus::Active]);

        $this->assertNotEmpty($alert->alert_uid);
    }
}
