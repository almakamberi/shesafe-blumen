<?php

use App\Enums\AlertStatus;
use App\Models\Alert;
use Illuminate\Support\Facades\Artisan;
use Illuminate\Support\Facades\Schedule;

/*
 * If a phone goes quiet (battery, no signal) its alert would stay "active" and
 * keep a location forever. Alerts with no update for ALERT_EXPIRE_MINUTES are
 * marked expired, which deletes the location.
 */
Artisan::command('alerts:expire', function () {
    $minutes = (int) config('blumen.alert_expire_minutes');
    $count = 0;

    Alert::stale($minutes)->each(function (Alert $alert) use (&$count) {
        $alert->end(AlertStatus::Expired);
        $count++;
    });

    $this->info("Expired {$count} alert(s) with no update for {$minutes} minutes.");
})->purpose('Expire active alerts that stopped updating, and delete their location');

Artisan::command('blumen:demo-if-empty', function () {
    if (\App\Models\User::exists()) {
        $this->info('Users already exist, so no demo data was added.');

        return;
    }

    $this->call('db:seed', ['--class' => \Database\Seeders\DemoSeeder::class, '--force' => true]);
})->purpose('Add the synthetic demo data, but only to an empty database');

Schedule::command('alerts:expire')->everyMinute()->withoutOverlapping();
