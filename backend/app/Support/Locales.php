<?php

namespace App\Support;

use Carbon\Carbon;
use Illuminate\Http\Request;

/** The admin and API languages (config/blumen.php). */
class Locales
{
    /** @return array<string, string> code => name in its own language */
    public static function all(): array
    {
        return config('blumen.locales');
    }

    public static function supports(?string $locale): bool
    {
        return $locale !== null && array_key_exists($locale, static::all());
    }

    /** Best match for the request's Accept-Language header, or null. */
    public static function fromRequest(Request $request): ?string
    {
        $codes = array_keys(static::all());
        // Browsers send sr-Latn / sr; both mean the Latin BCMS text here. me = Montenegro.
        $aliases = ['sr' => 'sr_Latn', 'sr_Latn' => 'sr_Latn', 'sr_ME' => 'cnr', 'sr_Latn_ME' => 'cnr'];

        foreach ($request->getLanguages() as $language) {
            if (in_array($language, $codes, true)) {
                return $language;
            }
            if (isset($aliases[$language])) {
                return $aliases[$language];
            }
            $base = strtok($language, '_');
            if (in_array($base, $codes, true)) {
                return $base;
            }
        }

        return null;
    }

    public static function apply(string $locale): void
    {
        app()->setLocale($locale);
        Carbon::setLocale(config("blumen.carbon_locales.{$locale}", $locale));
    }

    /**
     * Order in which translations are looked up: hr, sr_Latn and cnr read their
     * own files first (Filament ships hr and sr_Latn), then the shared BCMS text
     * under bs, then English.
     *
     * @param  array<int, string>  $locales
     * @return array<int, string>
     */
    public static function lookupOrder(array $locales): array
    {
        $first = $locales[0] ?? null;
        $extra = config("blumen.locale_fallbacks.{$first}");

        return array_values(array_unique(array_filter([$first, $extra, ...array_slice($locales, 1)])));
    }
}
