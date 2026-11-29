<?php

namespace Tests\Feature;

use App\Enums\MentorType;
use App\Enums\VettingStatus;
use App\Filament\Resources\Mentors\Pages\CreateMentor;
use App\Filament\Resources\Mentors\Pages\EditMentor;
use App\Filament\Resources\Mentors\Pages\ListMentors;
use App\Models\Admin;
use App\Models\Mentor;
use App\Models\PartnerOrganisation;
use Filament\Actions\Testing\TestAction;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Livewire\Livewire;
use Tests\TestCase;

class MentorVettingTest extends TestCase
{
    use RefreshDatabase;

    private Admin $admin;

    protected function setUp(): void
    {
        parent::setUp();
        $this->admin = Admin::factory()->create();
        $this->actingAs($this->admin, 'admin');
    }

    public function test_approving_a_mentor_from_the_table(): void
    {
        $mentor = Mentor::factory()->create();

        Livewire::test(ListMentors::class)
            ->callAction(TestAction::make('approve')->table($mentor), data: ['note' => 'References checked.'])
            ->assertHasNoActionErrors();

        $mentor->refresh();
        $this->assertSame(VettingStatus::Approved, $mentor->vetting_status);
        $this->assertNotNull($mentor->vetted_at);
        $this->assertTrue($mentor->vettedBy->is($this->admin));
        $this->assertSame('References checked.', $mentor->vetting_note);
    }

    public function test_rejecting_needs_a_reason(): void
    {
        $mentor = Mentor::factory()->create();

        Livewire::test(EditMentor::class, ['record' => $mentor->getKey()])
            ->callAction('reject', data: ['note' => ''])
            ->assertHasActionErrors(['note' => 'required']);

        $this->assertSame(VettingStatus::Pending, $mentor->fresh()->vetting_status);

        Livewire::test(EditMentor::class, ['record' => $mentor->getKey()])
            ->callAction('reject', data: ['note' => 'Could not confirm references.'])
            ->assertHasNoActionErrors();

        $this->assertSame(VettingStatus::Rejected, $mentor->fresh()->vetting_status);
    }

    public function test_approve_is_hidden_for_approved_mentors(): void
    {
        $mentor = Mentor::factory()->approved()->create();

        Livewire::test(ListMentors::class)
            ->assertActionHidden(TestAction::make('approve')->table($mentor))
            ->assertActionVisible(TestAction::make('reject')->table($mentor));
    }

    public function test_professional_mentors_need_a_partner_organisation(): void
    {
        $partner = PartnerOrganisation::factory()->create();
        $form = [
            'name' => 'Demo mentor 99',
            'email' => 'demo.mentor99@example.test',
            'type' => MentorType::Professional->value,
        ];

        Livewire::test(CreateMentor::class)
            ->fillForm($form)
            ->call('create')
            ->assertHasFormErrors(['partner_organisation_id' => 'required']);

        Livewire::test(CreateMentor::class)
            ->fillForm($form + ['partner_organisation_id' => $partner->id])
            ->call('create')
            ->assertHasNoFormErrors();

        $mentor = Mentor::where('email', 'demo.mentor99@example.test')->firstOrFail();
        $this->assertSame(MentorType::Professional, $mentor->type);
        $this->assertSame(VettingStatus::Pending, $mentor->vetting_status);
        $this->assertTrue($mentor->partnerOrganisation->is($partner));
    }
}
