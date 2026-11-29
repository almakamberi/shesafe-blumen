<?php

namespace App\Filament\Widgets;

use App\Enums\VettingStatus;
use App\Filament\Resources\Alerts\AlertResource;
use App\Filament\Resources\Mentors\MentorResource;
use App\Filament\Resources\MentorSessions\MentorSessionResource;
use App\Filament\Resources\Users\UserResource;
use App\Models\Alert;
use App\Models\Mentor;
use App\Models\MentorSession;
use App\Models\User;
use Filament\Support\Icons\Heroicon;
use Filament\Widgets\StatsOverviewWidget;
use Filament\Widgets\StatsOverviewWidget\Stat;

class OperateStats extends StatsOverviewWidget
{
    protected static ?int $sort = 1;

    protected ?string $pollingInterval = '15s';

    protected function getStats(): array
    {
        $pending = Mentor::where('vetting_status', VettingStatus::Pending)->count();
        $sessions = MentorSession::thisWeek()->count();
        $active = Alert::active()->count();
        $helpers = User::where('helper_opt_in', true)->count();
        $available = User::availableHelpers()->count();

        return [
            Stat::make(__('Mentors waiting for vetting'), $pending)
                ->icon(Heroicon::OutlinedAcademicCap)
                ->color($pending > 0 ? 'warning' : 'gray')
                ->description($pending > 0 ? __('Review in Mentors') : __('Nothing waiting'))
                ->url(MentorResource::getUrl('index', ['tab' => 'pending'])),

            Stat::make(__('Sessions this week'), $sessions)
                ->icon(Heroicon::OutlinedCalendarDays)
                ->description(now()->startOfWeek()->translatedFormat('j M').' – '.now()->endOfWeek()->translatedFormat('j M'))
                ->url(MentorSessionResource::getUrl('index', ['filters' => ['this_week' => ['isActive' => true]]])),

            Stat::make(__('Active alerts'), $active)
                ->icon(Heroicon::OutlinedBellAlert)
                // Alert red only when an alert is live right now.
                ->color($active > 0 ? 'alert' : 'gray')
                ->description($active > 0 ? __('Live now') : __('No live alerts'))
                ->url(AlertResource::getUrl('index')),

            Stat::make(__('Opted-in helpers'), $helpers)
                ->icon(Heroicon::OutlinedHeart)
                ->description(__(':available receiving alerts, :paused paused', ['available' => $available, 'paused' => $helpers - $available]))
                ->url(UserResource::getUrl('index', ['filters' => ['helper_opt_in' => ['value' => true]]])),
        ];
    }
}
