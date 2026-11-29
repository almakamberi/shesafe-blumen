<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * The phone that raised an alert gets a one-off secret, so only that
     * phone can update or end it. Only a hash is stored, and there is still
     * no link from an alert to the sender's account.
     */
    public function up(): void
    {
        Schema::table('alerts', function (Blueprint $table) {
            $table->string('control_token_hash', 64)->nullable()->after('sender_pseudonym');
        });
    }

    public function down(): void
    {
        Schema::table('alerts', function (Blueprint $table) {
            $table->dropColumn('control_token_hash');
        });
    }
};
