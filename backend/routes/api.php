<?php

use App\Http\Controllers\Api\AlertController;
use App\Http\Controllers\Api\AuthController;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;

// API for the Android app. Everything except sign-in needs `Authorization: Bearer <token>`.

Route::post('/login', [AuthController::class, 'login'])->middleware('throttle:10,1');

Route::middleware(['auth:sanctum', 'throttle:60,1'])->group(function () {
    Route::get('/user', fn (Request $request) => $request->user()->only(['id', 'name', 'helper_opt_in', 'is_paused']));
    Route::post('/logout', [AuthController::class, 'logout']);

    // Changing an alert also needs the X-Alert-Token header returned when it was created.
    Route::post('/alerts', [AlertController::class, 'store']);
    Route::patch('/alerts/{alert:alert_uid}', [AlertController::class, 'update'])->whereUuid('alert');
    Route::post('/alerts/{alert:alert_uid}/end', [AlertController::class, 'end'])->whereUuid('alert');
});
