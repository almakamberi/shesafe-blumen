<?php

namespace Tests\Feature;

use App\Enums\AlertStatus;
use App\Models\Admin;
use App\Models\Alert;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Symfony\Component\Finder\Finder;
use Tests\TestCase;

class LocalisationTest extends TestCase
{
    use RefreshDatabase;

    private function translations(string $locale): array
    {
        return json_decode(file_get_contents(lang_path("{$locale}.json")), true, flags: JSON_THROW_ON_ERROR);
    }

    public function test_every_string_in_the_code_has_a_translation(): void
    {
        $keys = [];
        $finder = (new Finder)->files()->in([app_path(), resource_path('views')])->name(['*.php']);
        foreach ($finder as $file) {
            preg_match_all("/__\\('((?:[^'\\\\]|\\\\.)+)'/", $file->getContents(), $m);
            $keys = [...$keys, ...$m[1]];
            // Field, column, entry and filter labels go through __() too (AppServiceProvider).
            preg_match_all("/->label\\('((?:[^'\\\\]|\\\\.)+)'\\)/", $file->getContents(), $m);
            $keys = [...$keys, ...$m[1]];
        }
        $keys = array_unique($keys);
        $this->assertGreaterThan(50, count($keys));

        foreach (['sq', 'mk', 'bs', 'hr', 'sr_Latn', 'cnr'] as $locale) {
            $missing = array_diff($keys, array_keys($this->translations($locale)));
            $this->assertSame([], array_values($missing), "Missing in lang/{$locale}.json");
        }
    }

    public function test_all_languages_have_the_same_strings(): void
    {
        $keys = array_keys($this->translations('sq'));
        $this->assertSame($keys, array_keys($this->translations('mk')));
        $this->assertSame($keys, array_keys($this->translations('bs')));
    }

    public function test_an_admin_can_switch_language_and_it_is_remembered(): void
    {
        $admin = Admin::factory()->create();

        $this->actingAs($admin, 'admin')
            ->from('/admin/users')
            ->get('/admin/language/sq')
            ->assertRedirect('/admin/users');

        $this->assertSame('sq', $admin->fresh()->locale);

        // A new session still gets her choice.
        $this->flushSession();
        $this->actingAs($admin->fresh(), 'admin')
            ->get('/admin/users')
            ->assertOk()
            ->assertSee('Përdoruese')
            ->assertSee('Komuniteti')
            ->assertSee('Shqip');
    }

    public function test_macedonian_is_cyrillic(): void
    {
        $admin = Admin::factory()->create(['locale' => 'mk']);

        $this->actingAs($admin, 'admin')->get('/admin/mentors')
            ->assertOk()
            ->assertSee('Ментори')
            ->assertSee('Менторство');
    }

    public function test_croatian_serbian_and_montenegrin_read_the_shared_bcms_text(): void
    {
        foreach (['bs', 'hr', 'sr_Latn', 'cnr'] as $locale) {
            $admin = Admin::factory()->create(['locale' => $locale]);
            // A fresh session per admin, as in real use.
            $this->flushSession();
            $this->app['auth']->forgetGuards();

            $this->actingAs($admin, 'admin')->get('/admin/alerts')
                ->assertOk()
                ->assertSee('Evidencija samo za čitanje', false)
                ->assertSee('Sigurnost');
        }
    }

    public function test_unknown_languages_are_refused(): void
    {
        $this->get('/admin/language/xx')->assertNotFound();
    }

    public function test_the_sign_in_page_follows_the_browser_and_offers_every_language(): void
    {
        $this->withHeader('Accept-Language', 'mk-MK,mk;q=0.9')
            ->get('/admin/login')
            ->assertOk()
            ->assertSee('lang="mk"', false)
            ->assertSee('Македонски')
            ->assertSee('Crnogorski')
            ->assertSee('Shqip');
    }

    public function test_status_labels_are_translated_but_data_is_not(): void
    {
        Alert::factory()->active()->create(['sender_pseudonym' => 'Lumen-ABCD']);
        $admin = Admin::factory()->create(['locale' => 'sq']);

        $this->actingAs($admin, 'admin')->get('/admin/alerts')
            ->assertOk()
            ->assertSee('Lumen-ABCD')
            ->assertSee(__('Active', locale: 'sq'));
        $this->assertSame('Aktiv', AlertStatus::Active->getLabel());
    }

    public function test_api_messages_follow_accept_language(): void
    {
        Sanctum::actingAs(User::factory()->create());
        $alert = Alert::factory()->active()->create();

        $this->withHeader('Accept-Language', 'sq')
            ->postJson("/api/alerts/{$alert->alert_uid}/end")
            ->assertForbidden()
            ->assertJson(['message' => 'Vetëm telefoni që e dërgoi këtë alarm mund ta ndryshojë.']);

        $this->withHeader('Accept-Language', 'sr-Latn')
            ->postJson('/api/alerts', [])
            ->assertUnprocessable()
            ->assertJsonPath('errors.latitude.0', fn ($message) => str_starts_with($message, 'Popunite polje'));
    }
}
