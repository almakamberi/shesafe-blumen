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
            ->label(__('Approve'))
            ->icon(Heroicon::OutlinedCheckCircle)
            ->color('primary')
            ->visible(fn (Mentor $record) => $record->vetting_status !== VettingStatus::Approved)
            ->requiresConfirmation()
            ->modalHeading(fn (Mentor $record) => __('Approve :name?', ['name' => $record->name]))
            ->modalDescription(__('They can offer sessions in the app once approved.'))
            ->schema([
                Textarea::make('note')->label(__('Note for the team (optional)'))->rows(2),
            ])
            ->action(function (Mentor $record, array $data) {
                $record->approve(static::admin(), $data['note'] ?? null);
                Notification::make()->title(__(':name is approved', ['name' => $record->name]))->success()->send();
            });
    }

    public static function reject(): Action
    {
        return Action::make('reject')
            ->label(__('Reject'))
            ->icon(Heroicon::OutlinedXCircle)
            ->color('gray')
            ->visible(fn (Mentor $record) => $record->vetting_status !== VettingStatus::Rejected)
            ->requiresConfirmation()
            ->modalHeading(fn (Mentor $record) => __('Reject :name?', ['name' => $record->name]))
            ->modalDescription(__('They will not be listed as a mentor. You can still approve them later.'))
            ->schema([
                Textarea::make('note')->label(__('Reason, for the team'))->required()->rows(2),
            ])
            ->action(function (Mentor $record, array $data) {
                $record->reject(static::admin(), $data['note']);
                Notification::make()->title(__(':name is not approved', ['name' => $record->name]))->send();
            });
    }

    private static function admin(): ?Admin
    {
        $user = Filament::auth()->user();

        return $user instanceof Admin ? $user : null;
    }
}
