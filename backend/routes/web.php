<?php

use Illuminate\Support\Facades\Route;

Route::get('/', function () {
    return view('welcome');
});

// Admin language switcher (links in the user menu and on the sign-in page).
Route::get('/admin/language/{locale}', \App\Http\Controllers\LocaleController::class)
    ->middleware('throttle:30,1')
    ->name('admin.locale');
