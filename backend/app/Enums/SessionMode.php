<?php

namespace App\Enums;

use Filament\Support\Contracts\HasColor;
use Filament\Support\Contracts\HasLabel;

enum SessionMode: string implements HasColor, HasLabel
{
    case Video = 'video';
    case InPerson = 'in_person';

    public function getLabel(): string
    {
        return match ($this) {
            self::Video => __('Video'),
            self::InPerson => __('In person'),
        };
    }

    public function getColor(): string
    {
        return match ($this) {
            self::Video => 'info',
            self::InPerson => 'primary',
        };
    }
}
