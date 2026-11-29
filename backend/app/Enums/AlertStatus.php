<?php

namespace App\Enums;

use Filament\Support\Contracts\HasColor;
use Filament\Support\Contracts\HasLabel;

enum AlertStatus: string implements HasColor, HasLabel
{
    /** Live right now. The only state in which a location may be stored. */
    case Active = 'active';

    /** She ended it ("I'm safe, end alert"). */
    case Ended = 'ended';

    /** It ran out without being ended from the phone. */
    case Expired = 'expired';

    public function getLabel(): string
    {
        return match ($this) {
            self::Active => 'Active',
            self::Ended => 'Ended',
            self::Expired => 'Expired',
        };
    }

    public function getColor(): string
    {
        return match ($this) {
            // Alert red is reserved for alerts that are live right now.
            self::Active => 'alert',
            self::Ended, self::Expired => 'gray',
        };
    }
}
