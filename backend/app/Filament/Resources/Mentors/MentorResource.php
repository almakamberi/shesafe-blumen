<?php

namespace App\Filament\Resources\Mentors;

use App\Enums\MentorType;
use App\Enums\VettingStatus;
use App\Filament\Resources\Mentors\Pages\CreateMentor;
use App\Filament\Resources\Mentors\Pages\EditMentor;
use App\Filament\Resources\Mentors\Pages\ListMentors;
use App\Models\Mentor;
use App\Filament\AdminSection;
use BackedEnum;
use Filament\Actions\ActionGroup;
use Filament\Actions\EditAction;
use Filament\Forms\Components\Select;
use Filament\Forms\Components\Textarea;
use Filament\Forms\Components\TextInput;
use Filament\Forms\Components\ToggleButtons;
use Filament\Infolists\Components\TextEntry;
use Filament\Resources\Resource;
use Filament\Schemas\Components\Section;
use Filament\Schemas\Components\Utilities\Get;
use Filament\Schemas\Schema;
use Filament\Support\Icons\Heroicon;
use Filament\Tables\Columns\TextColumn;
use Filament\Tables\Filters\SelectFilter;
use Filament\Tables\Table;
use UnitEnum;

class MentorResource extends Resource
{
    protected static ?string $model = Mentor::class;

    protected static string|BackedEnum|null $navigationIcon = Heroicon::OutlinedAcademicCap;

    protected static string|UnitEnum|null $navigationGroup = AdminSection::Mentoring;

    protected static ?int $navigationSort = 1;

    protected static ?string $recordTitleAttribute = 'name';

    public static function getNavigationBadge(): ?string
    {
        $pending = Mentor::where('vetting_status', VettingStatus::Pending)->count();

        return $pending > 0 ? (string) $pending : null;
    }

    public static function getNavigationBadgeColor(): ?string
    {
        return 'warning';
    }

    public static function getNavigationBadgeTooltip(): ?string
    {
        return __('Waiting for vetting');
    }

    public static function getModelLabel(): string
    {
        return __('mentor');
    }

    public static function getPluralModelLabel(): string
    {
        return __('mentors');
    }

    public static function form(Schema $schema): Schema
    {
        return $schema->components([
            Section::make(__('Mentor'))->columns(2)->schema([
                TextInput::make('name')->required()->maxLength(255),
                TextInput::make('email')->email()->required()->unique(ignoreRecord: true),
                ToggleButtons::make('type')
                    ->options(MentorType::class)
                    ->inline()
                    ->required()
                    ->live()
                    ->default(MentorType::Volunteer),
                Select::make('partner_organisation_id')
                    ->label('Partner organisation')
                    ->relationship('partnerOrganisation', 'name')
                    ->searchable()
                    ->preload()
                    ->visible(fn (Get $get) => static::isProfessional($get('type')))
                    ->required(fn (Get $get) => static::isProfessional($get('type'))),
                TextInput::make('focus')->label('Focus area')->maxLength(255),
                Textarea::make('bio')->rows(3)->columnSpanFull(),
            ]),
            Section::make(__('Vetting'))
                ->columns(3)
                ->visibleOn('edit')
                ->schema([
                    TextEntry::make('vetting_status')->label('Status')->badge(),
                    TextEntry::make('vetted_at')->label('Decided')->dateTime()->placeholder(__('Not yet')),
                    TextEntry::make('vettedBy.name')->label('By')->placeholder('—'),
                    TextEntry::make('vetting_note')->label('Note')->placeholder('—')->columnSpanFull(),
                ]),
        ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                TextColumn::make('name')->searchable()->sortable(),
                TextColumn::make('type')->badge()->sortable(),
                TextColumn::make('partnerOrganisation.name')->label('Partner')->placeholder('—')->toggleable(),
                TextColumn::make('focus')->label('Focus area')->toggleable()->limit(30),
                TextColumn::make('vetting_status')->label('Vetting')->badge()->sortable(),
                TextColumn::make('sessions_count')->counts('sessions')->label('Sessions')->fontFamily('mono')->sortable(),
                TextColumn::make('created_at')->label('Applied')->date()->fontFamily('mono')->sortable()->toggleable(isToggledHiddenByDefault: true),
            ])
            ->defaultSort('created_at', 'desc')
            ->filters([
                SelectFilter::make('type')->options(MentorType::class),
                SelectFilter::make('vetting_status')->label('Vetting')->options(VettingStatus::class),
                SelectFilter::make('partner_organisation_id')->label('Partner')->relationship('partnerOrganisation', 'name'),
            ])
            ->recordActions([
                VettingActions::approve(),
                ActionGroup::make([
                    EditAction::make(),
                    VettingActions::reject(),
                ]),
            ]);
    }

    public static function getPages(): array
    {
        return [
            'index' => ListMentors::route('/'),
            'create' => CreateMentor::route('/create'),
            'edit' => EditMentor::route('/{record}/edit'),
        ];
    }

    private static function isProfessional(mixed $type): bool
    {
        return ($type instanceof MentorType ? $type : MentorType::tryFrom((string) $type)) === MentorType::Professional;
    }
}
