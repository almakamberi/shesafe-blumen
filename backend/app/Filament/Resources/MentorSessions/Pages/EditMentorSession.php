<?php

namespace App\Filament\Resources\MentorSessions\Pages;

use App\Filament\Resources\MentorSessions\MentorSessionResource;
use Filament\Actions\DeleteAction;
use Filament\Resources\Pages\EditRecord;

class EditMentorSession extends EditRecord
{
    protected static string $resource = MentorSessionResource::class;

    protected function getHeaderActions(): array
    {
        return [
            DeleteAction::make(),
        ];
    }
}
