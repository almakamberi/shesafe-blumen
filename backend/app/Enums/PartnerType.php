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
            self::Counselling => 'Counselling',
            self::Ngo => 'NGO',
            self::SafetyTraining => 'Safety training',
            self::Other => 'Other',
        };
    }
}
