<?php

namespace Database\Seeders;

use App\Enums\PartnerType;
use App\Enums\SessionMode;
use App\Enums\SessionStatus;
use App\Models\Alert;
use App\Models\Circle;
use App\Models\Mentor;
use App\Models\MentorSession;
use App\Models\PartnerOrganisation;
use App\Models\User;
use Illuminate\Database\Seeder;

/**
 * Clearly synthetic demo data: every name starts with "Demo" and every
 * address ends in example.test. No real organisations or people.
 */
class DemoSeeder extends Seeder
{
    public function run(): void
    {
        // Partner organisations
        $partners = collect([
            ['Demo Counselling Partner', PartnerType::Counselling],
            ['Demo NGO Partner', PartnerType::Ngo],
            ['Demo Safety Training Partner', PartnerType::SafetyTraining],
        ])->map(fn ($p, $i) => PartnerOrganisation::factory()->create([
            'name' => $p[0],
            'type' => $p[1],
            'contact_email' => 'contact@demo-partner-'.($i + 1).'.example.test',
            'website' => 'https://demo-partner-'.($i + 1).'.example.test',
        ]));

        // App users: some helpers, one helper on pause
        $helpers = User::factory()->count(12)->helper()->create();
        User::factory()->count(2)->helper()->paused()->create();
        $users = User::factory()->count(10)->create();
        $everyone = $helpers->concat($users);

        // Mentors: volunteers in each vetting state, professionals from partners
        $volunteers = Mentor::factory()->count(4)->approved()->create();
        Mentor::factory()->count(3)->create(); // pending vetting
        Mentor::factory()->rejected()->create(['vetting_note' => 'Synthetic example: references could not be confirmed.']);

        $professionals = $partners->flatMap(fn ($partner) => Mentor::factory()->count(2)->professional($partner)->approved()->create());
        Mentor::factory()->professional($partners->first())->create(); // pending

        $approved = $volunteers->concat($professionals);

        // Mentor sessions: some this week, some past, some upcoming
        foreach (range(0, 6) as $day) {
            MentorSession::factory()->create([
                'mentor_id' => $approved->random()->id,
                'user_id' => $everyone->random()->id,
                'starts_at' => now()->startOfWeek()->addDays($day)->setTime(10 + $day, 0),
                'status' => now()->startOfWeek()->addDays($day)->isPast() ? SessionStatus::Completed : SessionStatus::Scheduled,
            ]);
        }
        foreach (range(1, 6) as $i) {
            MentorSession::factory()->create([
                'mentor_id' => $approved->random()->id,
                'user_id' => $everyone->random()->id,
                'starts_at' => now()->subWeeks(fake()->numberBetween(1, 4))->setTime(17, 30),
                'status' => fake()->randomElement([SessionStatus::Completed, SessionStatus::Completed, SessionStatus::Cancelled, SessionStatus::Missed]),
            ]);
        }
        MentorSession::factory()->count(5)->create([
            'mentor_id' => fn () => $approved->random()->id,
            'user_id' => fn () => $everyone->random()->id,
            'mode' => SessionMode::Video,
        ]);

        // Circles
        foreach (['Demo circle: flatmates', 'Demo circle: evening class', 'Demo circle: night shift'] as $name) {
            $owner = $everyone->random();
            $circle = Circle::factory()->create(['name' => $name, 'owner_id' => $owner->id]);
            $circle->members()->attach(
                $everyone->reject(fn (User $u) => $u->is($owner))->random(4)->pluck('id')->push($owner->id)->all()
            );
        }

        // Alerts: a log of ended ones and one that is live right now
        Alert::factory()->count(14)->create();
        Alert::factory()->count(2)->expired()->create();
        Alert::factory()->active()->create(['phones_reached' => 9, 'responders_count' => 2]);
    }
}
