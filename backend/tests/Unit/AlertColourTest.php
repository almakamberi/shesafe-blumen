<?php

namespace Tests\Unit;

use App\Enums\AlertStatus;
use App\Enums\MentorType;
use App\Enums\PartnerType;
use App\Enums\SessionMode;
use App\Enums\SessionStatus;
use App\Enums\VettingStatus;
use Tests\TestCase; // labels go through the translator, so the app must boot

class AlertColourTest extends TestCase
{
    public function test_alert_red_is_used_only_for_active_alerts(): void
    {
        $withColour = [
            ...AlertStatus::cases(),
            ...MentorType::cases(),
            ...SessionMode::cases(),
            ...SessionStatus::cases(),
            ...VettingStatus::cases(),
        ];

        $usingAlert = array_values(array_filter($withColour, fn ($case) => in_array($case->getColor(), ['alert', 'danger'], true)));

        $this->assertSame([AlertStatus::Active], $usingAlert);
    }

    public function test_every_case_has_a_plain_label(): void
    {
        foreach ([AlertStatus::class, MentorType::class, PartnerType::class, SessionMode::class, SessionStatus::class, VettingStatus::class] as $enum) {
            foreach ($enum::cases() as $case) {
                $this->assertNotSame('', $case->getLabel());
            }
        }
    }
}
