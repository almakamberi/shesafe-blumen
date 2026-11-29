<?php

return [

    /*
    | The first admin login, created by `php artisan db:seed` (AdminSeeder).
    | Set these in .env. backend/.env.example holds local test values only.
    */
    'admin' => [
        'name' => env('ADMIN_NAME', 'b.lumen team'),
        'email' => env('ADMIN_EMAIL'),
        'password' => env('ADMIN_PASSWORD'),
    ],

    /*
    | Design tokens, the same values as the Android app's BlumenColors
    | (app/src/main/java/com/blumen/app/ui/theme/Tokens.kt). The palette is not
    | final: when it changes there, change it here too. Nothing else in the
    | admin holds a colour.
    |
    | `alert` is for active alerts only. Nothing else in the admin is red.
    */
    'tokens' => [
        'ground' => '#000000',    // the only background
        'ink' => '#FFFFFF',       // text, icons, and the fill of primary actions
        'ink_muted' => '#8A8A8A', // secondary text (6.1:1 on black)
        'rule' => '#2A2A2A',      // 1px hairlines
        'raised' => '#111111',    // dialogs, dropdowns, hover rows
        'alert' => '#FF3B30',     // active alerts only
    ],

    'corner' => '4px',

    /*
    | Languages of the admin and the API, each named in its own language.
    | English is the source text and the last fallback.
    | BCMS: one shared Latin, ijekavian text. lang/translations.py writes it to
    | bs/hr/sr_Latn/cnr.json. The fallbacks below cover the PHP lang files
    | (validation) and Filament's own strings, which exist for hr and sr_Latn but not cnr.
    */
    'locales' => [
        'en' => 'English',
        'sq' => 'Shqip',
        'mk' => 'Македонски',
        'bs' => 'Bosanski',
        'hr' => 'Hrvatski',
        'sr_Latn' => 'Srpski',
        'cnr' => 'Crnogorski',
    ],

    'locale_fallbacks' => [
        'hr' => 'bs',
        'sr_Latn' => 'bs',
        'cnr' => 'bs',
    ],

    // Dates use Carbon, which has no `cnr`.
    'carbon_locales' => [
        'cnr' => 'sr_Latn_ME',
    ],

    /*
    | An active alert with no update from the phone for this many minutes is
    | marked expired by `alerts:expire` (run every minute by the scheduler),
    | which deletes its location.
    */
    'alert_expire_minutes' => (int) env('ALERT_EXPIRE_MINUTES', 60),

];
