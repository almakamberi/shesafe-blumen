<?php

namespace App\Http\Controllers\Api;

use App\Enums\AlertStatus;
use App\Http\Controllers\Controller;
use App\Models\Alert;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

/**
 * The server copy of an alert. The alert itself travels phone to phone; the
 * app reports it here so the team can see it in Operate.
 *
 * Privacy:
 * - The alert is not linked to the signed-in account. The sender is known only
 *   by her rotating pseudonym.
 * - The phone that raised it gets a one-off control token (X-Alert-Token);
 *   only that phone can update or end it.
 * - A location is kept only while the alert is active and is never returned.
 */
class AlertController extends Controller
{
    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'alert_uid' => ['nullable', 'uuid', 'unique:alerts,alert_uid'],
            'sender_pseudonym' => ['required', 'string', 'max:40'],
            'latitude' => ['required', 'numeric', 'between:-90,90'],
            'longitude' => ['required', 'numeric', 'between:-180,180'],
            'phones_reached' => ['nullable', 'integer', 'min:0'],
        ]);

        $data = array_filter($data, fn ($value) => $value !== null);
        $alert = new Alert([...$data, 'status' => AlertStatus::Active]);
        $token = $alert->issueControlToken();
        $alert->save();

        return response()->json([...$this->present($alert), 'control_token' => $token], 201);
    }

    public function update(Request $request, Alert $alert): JsonResponse
    {
        $this->authorizeControl($request, $alert);

        $data = $request->validate([
            'phones_reached' => ['nullable', 'integer', 'min:0'],
            'responders_count' => ['nullable', 'integer', 'min:0'],
            'latitude' => ['nullable', 'numeric', 'between:-90,90', 'required_with:longitude'],
            'longitude' => ['nullable', 'numeric', 'between:-180,180', 'required_with:latitude'],
        ]);

        if ($alert->status !== AlertStatus::Active) {
            return response()->json(['message' => __('This alert has already ended.'), ...$this->present($alert)], 409);
        }

        // Counts only go up: phones report what they have seen so far.
        foreach (['phones_reached', 'responders_count'] as $count) {
            if (isset($data[$count])) {
                $alert->{$count} = max($alert->{$count}, $data[$count]);
            }
        }
        if (isset($data['latitude'])) {
            $alert->latitude = $data['latitude'];
            $alert->longitude = $data['longitude'];
        }

        // Every update counts as a sign of life, even when nothing changed.
        $alert->updated_at = now();
        $alert->save();

        return response()->json($this->present($alert));
    }

    /** "I'm safe, end alert". Deletes the location. Safe to repeat. */
    public function end(Request $request, Alert $alert): JsonResponse
    {
        $this->authorizeControl($request, $alert);

        if ($alert->status === AlertStatus::Active) {
            $alert->end();
        }

        return response()->json($this->present($alert));
    }

    private function authorizeControl(Request $request, Alert $alert): void
    {
        abort_unless(
            $alert->controlTokenMatches($request->header('X-Alert-Token')),
            403,
            __('Only the phone that sent this alert can change it.'),
        );
    }

    /** @return array<string, mixed> */
    private function present(Alert $alert): array
    {
        return [
            'alert_uid' => $alert->alert_uid,
            'sender_pseudonym' => $alert->sender_pseudonym,
            'status' => $alert->status->value,
            'phones_reached' => $alert->phones_reached,
            'responders_count' => $alert->responders_count,
            'location_stored' => $alert->hasLocation(),
            'created_at' => $alert->created_at?->toIso8601String(),
            'ended_at' => $alert->ended_at?->toIso8601String(),
        ];
    }
}
