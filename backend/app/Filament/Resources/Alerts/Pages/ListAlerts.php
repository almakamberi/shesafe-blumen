<?php

namespace App\Filament\Resources\Alerts\Pages;

use App\Filament\Resources\Alerts\AlertResource;
use Filament\Resources\Pages\ListRecords;

class ListAlerts extends ListRecords
{
    protected static string $resource = AlertResource::class;

    public function getSubheading(): ?string
    {
        return __('A read-only log. Senders appear only under a rotating pseudonym, and locations are deleted when an alert ends.');
    }
}
