<?php

namespace App\Filament\Resources\Users;

use App\Filament\Resources\Users\Pages\CreateUser;
use App\Filament\Resources\Users\Pages\EditUser;
use App\Filament\Resources\Users\Pages\ListUsers;
use App\Models\User;
use App\Filament\AdminSection;
use BackedEnum;
use Filament\Actions\EditAction;
use Filament\Forms\Components\TextInput;
use Filament\Forms\Components\Toggle;
use Filament\Resources\Resource;
use Filament\Schemas\Components\Section;
use Filament\Schemas\Schema;
use Filament\Support\Icons\Heroicon;
use Filament\Tables\Columns\IconColumn;
use Filament\Tables\Columns\TextColumn;
use Filament\Tables\Filters\TernaryFilter;
use Filament\Tables\Table;
use UnitEnum;

class UserResource extends Resource
{
    protected static ?string $model = User::class;

    protected static string|BackedEnum|null $navigationIcon = Heroicon::OutlinedUsers;

    protected static string|UnitEnum|null $navigationGroup = AdminSection::Community;

    protected static ?int $navigationSort = 1;

    protected static ?string $recordTitleAttribute = 'name';

    public static function getModelLabel(): string
    {
        return __('user');
    }

    public static function getPluralModelLabel(): string
    {
        return __('users');
    }

    public static function form(Schema $schema): Schema
    {
        return $schema->components([
            Section::make(__('Profile'))->columns(2)->schema([
                TextInput::make('name')->required()->maxLength(255),
                TextInput::make('email')->email()->required()->unique(ignoreRecord: true),
                TextInput::make('phone')->tel()->maxLength(32),
                TextInput::make('password')
                    ->password()
                    ->revealable()
                    ->required(fn (string $operation) => $operation === 'create')
                    ->dehydrated(fn (?string $state) => filled($state))
                    ->helperText(__('Leave empty to keep the current password.'))
                    ->hiddenOn('view'),
            ]),
            Section::make(__('Helper settings'))
                ->description(__('She controls these in the app. Change them here only if she asks the team to.'))
                ->columns(2)
                ->schema([
                    Toggle::make('helper_opt_in')
                        ->label('Helper')
                        ->helperText(__('Receives nearby alerts.')),
                    Toggle::make('is_paused')
                        ->label('Paused')
                        ->helperText(__('Alerts are paused for now.')),
                ]),
        ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                TextColumn::make('name')->searchable()->sortable(),
                TextColumn::make('email')->searchable()->toggleable(),
                IconColumn::make('helper_opt_in')->label('Helper')->boolean(),
                IconColumn::make('is_paused')->label('Paused')->boolean()
                    ->trueIcon(Heroicon::OutlinedPauseCircle)->falseIcon(Heroicon::OutlinedMinus)
                    ->trueColor('warning')->falseColor('gray'),
                TextColumn::make('circles_count')->counts('circles')->label('Circles')->fontFamily('mono')->sortable(),
                TextColumn::make('created_at')->label('Joined')->date()->fontFamily('mono')->sortable(),
            ])
            ->defaultSort('created_at', 'desc')
            ->filters([
                TernaryFilter::make('helper_opt_in')->label('Helper'),
                TernaryFilter::make('is_paused')->label('Paused'),
            ])
            ->recordActions([
                EditAction::make(),
            ]);
    }

    public static function getPages(): array
    {
        return [
            'index' => ListUsers::route('/'),
            'create' => CreateUser::route('/create'),
            'edit' => EditUser::route('/{record}/edit'),
        ];
    }
}
