<?php

namespace App\Filament\Resources\MentorSessions;

use App\Enums\SessionMode;
use App\Enums\SessionStatus;
use App\Enums\VettingStatus;
use App\Filament\Resources\MentorSessions\Pages\CreateMentorSession;
use App\Filament\Resources\MentorSessions\Pages\EditMentorSession;
use App\Filament\Resources\MentorSessions\Pages\ListMentorSessions;
use App\Models\MentorSession;
use App\Filament\AdminSection;
use BackedEnum;
use Filament\Actions\EditAction;
use Filament\Forms\Components\DateTimePicker;
use Filament\Forms\Components\Select;
use Filament\Forms\Components\Textarea;
use Filament\Forms\Components\TextInput;
use Filament\Forms\Components\ToggleButtons;
use Filament\Resources\Resource;
use Filament\Schemas\Components\Section;
use Filament\Schemas\Schema;
use Filament\Support\Icons\Heroicon;
use Filament\Tables\Columns\TextColumn;
use Filament\Tables\Filters\Filter;
use Filament\Tables\Filters\SelectFilter;
use Filament\Tables\Table;
use Illuminate\Database\Eloquent\Builder;
use UnitEnum;

class MentorSessionResource extends Resource
{
    protected static ?string $model = MentorSession::class;

    protected static string|BackedEnum|null $navigationIcon = Heroicon::OutlinedCalendarDays;

    protected static string|UnitEnum|null $navigationGroup = AdminSection::Mentoring;

    protected static ?int $navigationSort = 2;



    public static function getModelLabel(): string
    {
        return __('mentor session');
    }

    public static function getPluralModelLabel(): string
    {
        return __('mentor sessions');
    }

    public static function getNavigationLabel(): string
    {
        return __('Sessions');
    }

    public static function form(Schema $schema): Schema
    {
        return $schema->components([
            Section::make(__('Session'))->columns(2)->schema([
                Select::make('mentor_id')
                    ->label('Mentor')
                    ->relationship('mentor', 'name', fn (Builder $query) => $query->where('vetting_status', VettingStatus::Approved))
                    ->helperText(__('Only approved mentors are listed.'))
                    ->searchable()
                    ->preload()
                    ->required(),
                Select::make('user_id')
                    ->label('User')
                    ->relationship('user', 'name')
                    ->searchable()
                    ->preload()
                    ->required(),
                DateTimePicker::make('starts_at')->label('Starts')->seconds(false)->required(),
                TextInput::make('duration_minutes')
                    ->label('Duration')
                    ->numeric()
                    ->minValue(15)
                    ->maxValue(240)
                    ->step(15)
                    ->suffix(__('min'))
                    ->default(45)
                    ->required(),
                ToggleButtons::make('mode')->options(SessionMode::class)->inline()->required()->default(SessionMode::Video),
                Select::make('status')->options(SessionStatus::class)->required()->default(SessionStatus::Scheduled),
                Textarea::make('notes')->rows(3)->columnSpanFull(),
            ]),
        ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                TextColumn::make('starts_at')->label('Starts')->dateTime('D j M Y · H:i')->fontFamily('mono')->sortable(),
                TextColumn::make('mentor.name')->label('Mentor')->searchable(),
                TextColumn::make('user.name')->label('User')->searchable(),
                TextColumn::make('mode')->badge(),
                TextColumn::make('duration_minutes')->label('Duration')->suffix(fn () => ' '.__('min'))->fontFamily('mono')->sortable(),
                TextColumn::make('status')->badge()->sortable(),
            ])
            ->defaultSort('starts_at', 'desc')
            ->filters([
                Filter::make('this_week')->label('This week')->query(fn (Builder $query) => $query->thisWeek()),
                SelectFilter::make('status')->options(SessionStatus::class),
                SelectFilter::make('mode')->options(SessionMode::class),
                SelectFilter::make('mentor_id')->label('Mentor')->relationship('mentor', 'name')->searchable(),
            ])
            ->recordActions([
                EditAction::make(),
            ]);
    }

    public static function getPages(): array
    {
        return [
            'index' => ListMentorSessions::route('/'),
            'create' => CreateMentorSession::route('/create'),
            'edit' => EditMentorSession::route('/{record}/edit'),
        ];
    }
}
