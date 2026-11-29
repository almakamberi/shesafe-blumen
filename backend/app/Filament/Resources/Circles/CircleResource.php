<?php

namespace App\Filament\Resources\Circles;

use App\Filament\Resources\Circles\Pages\CreateCircle;
use App\Filament\Resources\Circles\Pages\EditCircle;
use App\Filament\Resources\Circles\Pages\ListCircles;
use App\Models\Circle;
use App\Filament\AdminSection;
use BackedEnum;
use Filament\Actions\EditAction;
use Filament\Forms\Components\Select;
use Filament\Forms\Components\Textarea;
use Filament\Forms\Components\TextInput;
use Filament\Resources\Resource;
use Filament\Schemas\Components\Section;
use Filament\Schemas\Schema;
use Filament\Support\Icons\Heroicon;
use Filament\Tables\Columns\TextColumn;
use Filament\Tables\Table;
use UnitEnum;

class CircleResource extends Resource
{
    protected static ?string $model = Circle::class;

    protected static string|BackedEnum|null $navigationIcon = Heroicon::OutlinedUserGroup;

    protected static string|UnitEnum|null $navigationGroup = AdminSection::Community;

    protected static ?int $navigationSort = 2;

    protected static ?string $recordTitleAttribute = 'name';

    public static function getModelLabel(): string
    {
        return __('circle');
    }

    public static function getPluralModelLabel(): string
    {
        return __('circles');
    }

    public static function form(Schema $schema): Schema
    {
        return $schema->components([
            Section::make(__('Circle'))->columns(2)->schema([
                TextInput::make('name')->required()->maxLength(255),
                Select::make('owner_id')
                    ->label('Owner')
                    ->relationship('owner', 'name')
                    ->searchable()
                    ->preload()
                    ->required(),
                Textarea::make('description')->rows(2)->columnSpanFull(),
                Select::make('members')
                    ->relationship('members', 'name')
                    ->multiple()
                    ->searchable()
                    ->preload()
                    ->helperText(__('Members choose to join and can leave at any time from the app.'))
                    ->columnSpanFull(),
            ]),
        ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                TextColumn::make('name')->searchable()->sortable(),
                TextColumn::make('owner.name')->label('Owner')->searchable(),
                TextColumn::make('members_count')->counts('members')->label('Members')->fontFamily('mono')->sortable(),
                TextColumn::make('created_at')->label('Created')->date()->fontFamily('mono')->sortable(),
            ])
            ->defaultSort('created_at', 'desc')
            ->recordActions([
                EditAction::make(),
            ]);
    }

    public static function getPages(): array
    {
        return [
            'index' => ListCircles::route('/'),
            'create' => CreateCircle::route('/create'),
            'edit' => EditCircle::route('/{record}/edit'),
        ];
    }
}
