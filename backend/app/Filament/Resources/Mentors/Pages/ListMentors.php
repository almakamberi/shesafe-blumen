<?php

namespace App\Filament\Resources\Mentors\Pages;

use App\Enums\VettingStatus;
use App\Filament\Resources\Mentors\MentorResource;
use App\Models\Mentor;
use Filament\Actions\CreateAction;
use Filament\Resources\Pages\ListRecords;
use Filament\Schemas\Components\Tabs\Tab;
use Illuminate\Database\Eloquent\Builder;

class ListMentors extends ListRecords
{
    protected static string $resource = MentorResource::class;

    protected function getHeaderActions(): array
    {
        return [
            CreateAction::make(),
        ];
    }

    public function getTabs(): array
    {
        $tab = fn (VettingStatus $status) => Tab::make($status->getLabel())
            ->badge(Mentor::where('vetting_status', $status)->count())
            ->modifyQueryUsing(fn (Builder $query) => $query->where('vetting_status', $status));

        return [
            'all' => Tab::make(__('All')),
            'pending' => $tab(VettingStatus::Pending)->badgeColor('warning'),
            'approved' => $tab(VettingStatus::Approved),
            'rejected' => $tab(VettingStatus::Rejected),
        ];
    }
}
