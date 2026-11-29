<?php

namespace App\Filament\Resources\PartnerOrganisations\Pages;

use App\Filament\Resources\PartnerOrganisations\PartnerOrganisationResource;
use Filament\Actions\DeleteAction;
use Filament\Resources\Pages\EditRecord;

class EditPartnerOrganisation extends EditRecord
{
    protected static string $resource = PartnerOrganisationResource::class;

    protected function getHeaderActions(): array
    {
        return [
            DeleteAction::make(),
        ];
    }
}
