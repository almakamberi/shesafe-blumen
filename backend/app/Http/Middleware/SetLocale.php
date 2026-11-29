<?php

namespace App\Http\Middleware;

use App\Models\Admin;
use App\Support\Locales;
use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

/**
 * Picks the language: the signed-in admin's choice, then the one picked on the
 * sign-in page (session), then the browser's or app's Accept-Language, then English.
 */
class SetLocale
{
    public function handle(Request $request, Closure $next): Response
    {
        $admin = $request->hasSession() ? auth('admin')->user() : null;

        $candidates = [
            $admin instanceof Admin ? $admin->locale : null,
            $request->hasSession() ? $request->session()->get('locale') : null,
            Locales::fromRequest($request),
        ];

        $locale = collect($candidates)->first(fn (?string $code) => Locales::supports($code)) ?? config('app.fallback_locale');

        Locales::apply($locale);

        return $next($request);
    }
}
