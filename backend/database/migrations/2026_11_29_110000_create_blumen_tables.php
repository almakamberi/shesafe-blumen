<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('partner_organisations', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->string('type')->default('other');
            $table->string('contact_email')->nullable();
            $table->string('website')->nullable();
            $table->text('notes')->nullable();
            $table->boolean('is_active')->default(true);
            $table->timestamps();
        });

        Schema::create('mentors', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->string('email')->unique();
            $table->string('type'); // volunteer | professional
            $table->foreignId('partner_organisation_id')->nullable()
                ->constrained('partner_organisations')->nullOnDelete();
            $table->string('focus')->nullable();
            $table->text('bio')->nullable();
            $table->string('vetting_status')->default('pending')->index();
            $table->timestamp('vetted_at')->nullable();
            $table->foreignId('vetted_by')->nullable()->constrained('admins')->nullOnDelete();
            $table->text('vetting_note')->nullable();
            $table->timestamps();
        });

        Schema::create('mentor_sessions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('mentor_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->timestamp('starts_at')->index();
            $table->string('mode'); // video | in_person
            $table->unsignedSmallInteger('duration_minutes')->default(45);
            $table->string('status')->default('scheduled');
            $table->text('notes')->nullable();
            $table->timestamps();
        });

        Schema::create('circles', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->foreignId('owner_id')->constrained('users')->cascadeOnDelete();
            $table->text('description')->nullable();
            $table->timestamps();
        });

        Schema::create('circle_user', function (Blueprint $table) {
            $table->id();
            $table->foreignId('circle_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->timestamps();
            $table->unique(['circle_id', 'user_id']);
        });

        // Log of alerts. There is no link to the sender's account: she is known
        // here only by a rotating pseudonym. A location is kept only while the
        // alert is active and is wiped the moment it ends.
        Schema::create('alerts', function (Blueprint $table) {
            $table->id();
            $table->uuid('alert_uid')->unique();
            $table->string('sender_pseudonym');
            $table->string('status')->default('active')->index();
            $table->decimal('latitude', 9, 6)->nullable();
            $table->decimal('longitude', 9, 6)->nullable();
            $table->unsignedInteger('phones_reached')->default(0);
            $table->unsignedInteger('responders_count')->default(0);
            $table->timestamp('ended_at')->nullable();
            $table->timestamps();
        });

        if (DB::getDriverName() === 'pgsql') {
            DB::statement(<<<'SQL'
                ALTER TABLE alerts ADD CONSTRAINT alerts_location_only_while_active
                CHECK (status = 'active' OR (latitude IS NULL AND longitude IS NULL))
            SQL);
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('alerts');
        Schema::dropIfExists('circle_user');
        Schema::dropIfExists('circles');
        Schema::dropIfExists('mentor_sessions');
        Schema::dropIfExists('mentors');
        Schema::dropIfExists('partner_organisations');
    }
};
