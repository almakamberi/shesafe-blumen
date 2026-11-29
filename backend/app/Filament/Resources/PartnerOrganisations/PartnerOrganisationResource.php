<?php

namespace App\Filament\Resources\PartnerOrganisations;

use App\Enums\PartnerType;
use App\Filament\Resources\PartnerOrganisations\Pages\CreatePartnerOrganisation;
use App\Filament\Resources\PartnerOrganisations\Pages\EditPartnerOrganisation;
use App\Filament\Resources\PartnerOrganisations\Pages\ListPartnerOrganisations;
use App\Models\PartnerOrganisation;
use App\Filament\AdminSection;
use BackedEnum;
use Filament\Actions\EditAction;
use Filament\Forms\Components\Select;
use Filament\Forms\Components\Textarea;
use Filament\Forms\Components\TextInput;
use Filament\Forms\Components\Toggle;
use Filament\Resources\Resource;
use Filament\Schemas\Components\Section;
use Filament\Schemas\Schema;
use Filament\Support\Icons\Heroicon;
use Filament\Tables\Columns\IconColumn;
use Filament\Tables\Columns\TextColumn;
use Filament\Tables\Filters\SelectFilter;
use Filament\Tables\Filters\TernaryFilter;
use Filament\Tables\Table;
use UnitEnum;

class PartnerOrganisationResource extends Resource
{
    protected static ?string $model = PartnerOrganisation::class;

    protected static string|BackedEnum|null $navigationIcon = Heroicon::OutlinedBuildingOffice2;

    protected static string|UnitEnum|null $navigationGroup = AdminSection::Mentoring;

    protected static ?int $navigationSort = 3;



    protected static ?string $recordTitleAttribute = 'name';

    public static function getModelLabel(): string
    {
        return __('partner organisation');
    }

    public static function getPluralModelLabel(): string
    {
        return __('partner organisations');
    }

    public static function getNavigationLabel(): string
    {
        return __('Partners');
    }

    public static function form(Schema $schema): Schema
    {
        return $schema->components([
            Section::make(__('Organisation'))->columns(2)->schema([
                TextInput::make('name')->required()->maxLength(255),
                Select::make('type')->options(PartnerType::class)->required()->default(PartnerType::Other),
                TextInput::make('contact_email')->email(),
                TextInput::make('website')->url(),
                Textarea::make('notes')->rows(3)->columnSpanFull(),
                Toggle::make('is_active')->label('Active partner')->default(true),
            ]),
        ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                TextColumn::make('name')->searchable()->sortable(),
                TextColumn::make('type')->badge()->color('gray'),
                TextColumn::make('contact_email')->label('Contact')->toggleable(),
                TextColumn::make('mentors_count')->counts('mentors')->label('Mentors')->fontFamily('mono')->sortable(),
                IconColumn::make('is_active')->label('Active')->boolean(),
            ])
            ->defaultSort('name')
            ->filters([
                SelectFilter::make('type')->options(PartnerType::class),
                TernaryFilter::make('is_active')->label('Active'),
            ])
            ->recordActions([
                EditAction::make(),
            ]);
    }

    public static function getPages(): array
    {
        return [
            'index' => ListPartnerOrganisations::route('/'),
            'create' => CreatePartnerOrganisation::route('/create'),
            'edit' => EditPartnerOrganisation::route('/{record}/edit'),
        ];
    }
}
