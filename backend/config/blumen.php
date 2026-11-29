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
    | Admin colour tokens. The palette is not final: change it here only.
    | `alert` is used for active alerts and nothing else.
    */
    'palette' => [
        'primary' => env('BLUMEN_COLOR_PRIMARY', '#0E9F9A'), // teal
        'navy' => env('BLUMEN_COLOR_NAVY', '#0F2A4A'),
        'alert' => env('BLUMEN_COLOR_ALERT', '#C8352D'),
        'gray' => env('BLUMEN_COLOR_MUTED', '#5B6B7F'),
    ],

    'font' => env('BLUMEN_FONT', 'Public Sans'),

];
