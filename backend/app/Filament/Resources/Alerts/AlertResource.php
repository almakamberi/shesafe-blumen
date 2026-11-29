<?php

namespace App\Filament\Resources\Alerts;

use App\Enums\AlertStatus;
use App\Filament\Resources\Alerts\Pages\ListAlerts;
use App\Filament\Resources\Alerts\Pages\ViewAlert;
use App\Models\Alert;
use App\Filament\AdminSection;
use BackedEnum;
use Filament\Actions\ViewAction;
use Filament\Infolists\Components\TextEntry;
use Filament\Resources\Resource;
use Filament\Schemas\Components\Section;
use Filament\Schemas\Schema;
use Filament\Support\Icons\Heroicon;
use Filament\Tables\Columns\TextColumn;
use Filament\Tables\Filters\SelectFilter;
use Filament\Tables\Table;
use Illuminate\Database\Eloquent\Model;
use UnitEnum;

/**
 * Read-only alert log. Coordinates are never shown here, not even while an
 * alert is active: helpers see her location on their phones, the team does not.
 */
class AlertResource extends Resource
{
    protected static ?string $model = Alert::class;

    protected static string|BackedEnum|null $navigationIcon = Heroicon::OutlinedBellAlert;

    protected static string|UnitEnum|null $navigationGroup = AdminSection::Safety;

    protected static ?string $recordTitleAttribute = 'sender_pseudonym';

    public static function getNavigationBadge(): ?string
    {
        $active = Alert::active()->count();

        return $active > 0 ? __(':count active', ['count' => $active]) : null;
    }

    public static function getNavigationBadgeColor(): ?string
    {
        return 'alert';
    }

    /** Alert URLs take a numeric id only, so e.g. /alerts/create is a 404, not a database error. */
    public static function resolveRecordRouteBinding(int|string $key, ?\Closure $modifyQuery = null): ?Model
    {
        if (! ctype_digit((string) $key)) {
            return null;
        }

        return parent::resolveRecordRouteBinding($key, $modifyQuery);
    }

    public static function canCreate(): bool
    {
        return false;
    }

    public static function canEdit(Model $record): bool
    {
        return false;
    }

    public static function canDelete(Model $record): bool
    {
        return false;
    }

    public static function canDeleteAny(): bool
    {
        return false;
    }

    public static function getModelLabel(): string
    {
        return __('alert');
    }

    public static function getPluralModelLabel(): string
    {
        return __('alerts');
    }

    public static function infolist(Schema $schema): Schema
    {
        return $schema->components([
            Section::make(__('Alert'))->columns(3)->schema([
                TextEntry::make('alert_uid')->label('Alert ID')->copyable()->fontFamily('mono')->columnSpan(2),
                TextEntry::make('status')->badge(),
                TextEntry::make('sender_pseudonym')->label('Sender pseudonym'),
                TextEntry::make('created_at')->label('Started')->dateTime(),
                TextEntry::make('ended_at')->label('Ended')->dateTime()->placeholder(__('Still active')),
                TextEntry::make('phones_reached')->label('Phones reached'),
                TextEntry::make('responders_count')->label('Responders'),
                TextEntry::make('location')
                    ->label('Location')
                    ->state(fn (Alert $record) => $record->status === AlertStatus::Active
                        ? __('Shared with nearby helpers while active. Not shown here.')
                        : __('Deleted when the alert ended.')),
            ]),
        ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                TextColumn::make('alert_uid')
                    ->label('Alert ID')
                    ->formatStateUsing(fn (string $state) => substr($state, 0, 8))
                    ->tooltip(fn (Alert $record) => $record->alert_uid)
                    ->copyable()
                    ->copyableState(fn (Alert $record) => $record->alert_uid)
                    ->fontFamily('mono')
                    ->searchable(),
                TextColumn::make('sender_pseudonym')->label('Pseudonym')->searchable(),
                TextColumn::make('status')->badge()->sortable(),
                TextColumn::make('created_at')->label('Started')->dateTime('j M Y, H:i')->fontFamily('mono')->sortable(),
                TextColumn::make('ended_at')->label('Ended')->dateTime('j M Y, H:i')->placeholder(__('Still active'))->fontFamily('mono')->sortable(),
                TextColumn::make('phones_reached')->label('Phones reached')->numeric()->fontFamily('mono')->sortable(),
                TextColumn::make('responders_count')->label('Responders')->numeric()->fontFamily('mono')->sortable(),
            ])
            ->defaultSort('created_at', 'desc')
            ->poll('15s')
            ->filters([
                SelectFilter::make('status')->options(AlertStatus::class),
            ])
            ->recordActions([
                ViewAction::make(),
            ]);
    }

    public static function getPages(): array
    {
        return [
            'index' => ListAlerts::route('/'),
            'view' => ViewAlert::route('/{record}'),
        ];
    }
}
