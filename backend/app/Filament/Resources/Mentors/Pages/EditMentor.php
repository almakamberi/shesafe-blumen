<?php

namespace App\Filament\Resources\Mentors\Pages;

use App\Filament\Resources\Mentors\MentorResource;
use App\Filament\Resources\Mentors\VettingActions;
use Filament\Actions\DeleteAction;
use Filament\Resources\Pages\EditRecord;

class EditMentor extends EditRecord
{
    protected static string $resource = MentorResource::class;

    protected function getHeaderActions(): array
    {
        return [
            VettingActions::approve()->after(fn () => $this->refreshFormData(['vetting_status'])),
            VettingActions::reject()->after(fn () => $this->refreshFormData(['vetting_status'])),
            DeleteAction::make(),
        ];
    }
}
