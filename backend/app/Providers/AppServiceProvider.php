<?php

namespace App\Providers;

use Illuminate\Support\ServiceProvider;

class AppServiceProvider extends ServiceProvider
{
    /**
     * Register any application services.
     */
    public function register(): void
    {
        //
    }

    /**
     * Bootstrap any application services.
     */
    public function boot(): void
    {
        // hr, sr_Latn and cnr fall back to the shared BCMS text (bs), then English.
        $this->app['translator']->determineLocalesUsing(fn (array $locales) => \App\Support\Locales::lookupOrder($locales));

        // Admin labels, written in English, go through the lang/*.json files.
        foreach ([
            \Filament\Forms\Components\Field::class,
            \Filament\Infolists\Components\Entry::class,
            \Filament\Tables\Columns\Column::class,
            \Filament\Tables\Filters\BaseFilter::class,
        ] as $component) {
            $component::configureUsing(fn ($instance) => $instance->translateLabel());
        }

        // Online, every link and asset is served over HTTPS.
        if ($this->app->isProduction()) {
            \Illuminate\Support\Facades\URL::forceScheme('https');
        }
    }
}
