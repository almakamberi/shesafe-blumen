<?php

namespace App\Enums;

use Filament\Support\Contracts\HasColor;
use Filament\Support\Contracts\HasLabel;

enum MentorType: string implements HasColor, HasLabel
{
    /** A community volunteer, vetted by the b.lumen team. */
    case Volunteer = 'volunteer';

    /** A professional from a partner organisation. */
    case Professional = 'professional';

    public function getLabel(): string
    {
        return match ($this) {
            self::Volunteer => __('Volunteer'),
            self::Professional => __('Professional'),
        };
    }

    public function getColor(): string
    {
        return match ($this) {
            self::Volunteer => 'info',
            self::Professional => 'primary',
        };
    }
}
