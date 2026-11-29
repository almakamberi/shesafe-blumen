<?php

namespace App\Enums;

use Filament\Support\Contracts\HasLabel;

enum PartnerType: string implements HasLabel
{
    case Counselling = 'counselling';
    case Ngo = 'ngo';
    case SafetyTraining = 'safety_training';
    case Other = 'other';

    public function getLabel(): string
    {
        return match ($this) {
            self::Counselling => __('Counselling'),
            self::Ngo => __('NGO'),
            self::SafetyTraining => __('Safety training'),
            self::Other => __('Other'),
        };
    }
}
