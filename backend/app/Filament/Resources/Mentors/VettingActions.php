<?php

namespace App\Filament\Resources\Mentors;

use App\Enums\VettingStatus;
use App\Models\Admin;
use App\Models\Mentor;
use Filament\Actions\Action;
use Filament\Facades\Filament;
use Filament\Forms\Components\Textarea;
use Filament\Notifications\Notification;
use Filament\Support\Icons\Heroicon;

/** Approve / reject actions, shared by the mentors table and the edit page. */
class VettingActions
{
    public static function approve(): Action
    {
        return Action::make('approve')
            ->label('Approve')
            ->icon(Heroicon::OutlinedCheckCircle)
            ->color('success')
            ->visible(fn (Mentor $record) => $record->vetting_status !== VettingStatus::Approved)
            ->requiresConfirmation()
            ->modalHeading(fn (Mentor $record) => "Approve {$record->name}?")
            ->modalDescription('They can offer sessions in the app once approved.')
            ->schema([
                Textarea::make('note')->label('Note for the team (optional)')->rows(2),
            ])
            ->action(function (Mentor $record, array $data) {
                $record->approve(static::admin(), $data['note'] ?? null);
                Notification::make()->title("{$record->name} is approved")->success()->send();
            });
    }

    public static function reject(): Action
    {
        return Action::make('reject')
            ->label('Reject')
            ->icon(Heroicon::OutlinedXCircle)
            ->color('gray')
            ->visible(fn (Mentor $record) => $record->vetting_status !== VettingStatus::Rejected)
            ->requiresConfirmation()
            ->modalHeading(fn (Mentor $record) => "Reject {$record->name}?")
            ->modalDescription('They will not be listed as a mentor. You can still approve them later.')
            ->schema([
                Textarea::make('note')->label('Reason, for the team')->required()->rows(2),
            ])
            ->action(function (Mentor $record, array $data) {
                $record->reject(static::admin(), $data['note']);
                Notification::make()->title("{$record->name} is not approved")->send();
            });
    }

    private static function admin(): ?Admin
    {
        $user = Filament::auth()->user();

        return $user instanceof Admin ? $user : null;
    }
}
