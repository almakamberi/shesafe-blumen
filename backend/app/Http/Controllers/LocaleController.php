<?php

namespace App\Http\Controllers;

use App\Models\Admin;
use App\Support\Locales;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;

/** The admin's language switcher. The choice is saved on the admin, so it follows them. */
class LocaleController extends Controller
{
    public function __invoke(Request $request, string $locale): RedirectResponse
    {
        abort_unless(Locales::supports($locale), 404);

        $request->session()->put('locale', $locale);

        $admin = auth('admin')->user();
        if ($admin instanceof Admin) {
            $admin->forceFill(['locale' => $locale])->save();
        }

        // Back to the page they were on, but only within this site.
        $back = url()->previous();

        return redirect()->to(str_starts_with($back, url('/')) ? $back : url('/admin'));
    }
}
