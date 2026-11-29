<?php

namespace App\Filament;

use Filament\Support\Contracts\HasLabel;

/** The admin's navigation groups, in menu order. */
enum AdminSection implements HasLabel
{
    case Community;
    case Mentoring;
    case Safety;

    public function getLabel(): string
    {
        return __($this->name);
    }
}
