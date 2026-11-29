<?php

namespace App\Providers\Filament;

use App\Support\BlumenTheme;
use Filament\Enums\ThemeMode;
use Filament\FontProviders\LocalFontProvider;
use Filament\Http\Middleware\Authenticate;
use Filament\Http\Middleware\AuthenticateSession;
use Filament\Http\Middleware\DisableBladeIconComponents;
use Filament\Http\Middleware\DispatchServingFilamentEvent;
use Filament\Navigation\NavigationGroup;
use Filament\Pages\Dashboard;
use Filament\Panel;
use Filament\PanelProvider;
use Filament\View\PanelsRenderHook;
use Illuminate\Cookie\Middleware\AddQueuedCookiesToResponse;
use Illuminate\Cookie\Middleware\EncryptCookies;
use Illuminate\Foundation\Http\Middleware\VerifyCsrfToken;
use Illuminate\Routing\Middleware\SubstituteBindings;
use Illuminate\Session\Middleware\StartSession;
use Illuminate\Support\HtmlString;
use Illuminate\View\Middleware\ShareErrorsFromSession;

class AdminPanelProvider extends PanelProvider
{
    public function panel(Panel $panel): Panel
    {
        return $panel
            ->default()
            ->id('admin')
            ->path('admin')
            ->brandName('b.lumen Operate')
            ->login()
            ->authGuard('admin')
            // The app's "Data Field" world: always dark, tokens from config/blumen.php.
            ->defaultThemeMode(ThemeMode::Dark)
            ->darkMode(true, true)
            ->colors(BlumenTheme::colors())
            ->font('Public Sans', url: fn () => asset('css/blumen/fonts.css'), provider: LocalFontProvider::class)
            ->monoFont('JetBrains Mono', url: fn () => asset('css/blumen/fonts.css'), provider: LocalFontProvider::class)
            ->renderHook(PanelsRenderHook::STYLES_AFTER, fn () => new HtmlString(
                '<style>'.BlumenTheme::cssVariables().'</style>'
                .'<link rel="stylesheet" href="'.e(asset('css/blumen/admin.css')).'?v='.filemtime(public_path('css/blumen/admin.css')).'">'
            ))
            ->navigationGroups([
                NavigationGroup::make('Community'),
                NavigationGroup::make('Mentoring'),
                NavigationGroup::make('Safety'),
            ])
            ->discoverResources(in: app_path('Filament/Resources'), for: 'App\Filament\Resources')
            ->discoverPages(in: app_path('Filament/Pages'), for: 'App\Filament\Pages')
            ->pages([
                Dashboard::class,
            ])
            ->discoverWidgets(in: app_path('Filament/Widgets'), for: 'App\Filament\Widgets')
            ->widgets([])
            ->middleware([
                EncryptCookies::class,
                AddQueuedCookiesToResponse::class,
                StartSession::class,
                AuthenticateSession::class,
                ShareErrorsFromSession::class,
                VerifyCsrfToken::class,
                SubstituteBindings::class,
                DisableBladeIconComponents::class,
                DispatchServingFilamentEvent::class,
            ])
            ->authMiddleware([
                Authenticate::class,
            ]);
    }
}
