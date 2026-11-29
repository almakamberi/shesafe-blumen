<?php

namespace App\Support;

use Filament\Support\Colors\Color;

/**
 * Turns the b.lumen tokens (config/blumen.php) into Filament colour palettes
 * and the CSS variables used by public/css/blumen/admin.css.
 *
 * The admin follows the app's "Data Field" world: black ground, white ink,
 * one grey, hairlines, 4px corners, no red outside an active alert.
 */
class BlumenTheme
{
    /** @return array<string, array<int, string>> */
    public static function colors(): array
    {
        $t = config('blumen.tokens');

        $white = static::palette([
            50 => '#FFFFFF', 100 => '#FFFFFF', 200 => '#FFFFFF', 300 => '#FFFFFF', 400 => $t['ink'],
            500 => $t['ink'], 600 => $t['ink'], 700 => '#E5E5E5', 800 => '#CCCCCC', 900 => '#B3B3B3', 950 => '#999999',
        ]);

        // Neutral greys from the ground up: 950 = ground, 900 = raised, 800 = rule, 400/500 = ink-muted.
        $gray = static::palette([
            50 => '#FAFAFA', 100 => '#F2F2F2', 200 => '#E0E0E0', 300 => '#BDBDBD', 400 => $t['ink_muted'],
            500 => $t['ink_muted'], 600 => '#5E5E5E', 700 => '#3D3D3D', 800 => $t['rule'], 900 => $t['raised'], 950 => $t['ground'],
        ]);

        return [
            // White as a fill means "this is the action" (the app's Send alert slab).
            'primary' => $white,
            'gray' => $gray,
            // Status colours stay monochrome; meaning is always in the label text too.
            'warning' => $white,   // needs the team's attention (e.g. pending vetting)
            'success' => $gray,
            'info' => $gray,
            'danger' => $white,    // destructive actions: confirmed in a dialog, never red
            'alert' => Color::hex($t['alert']),
        ];
    }

    /** CSS variables for admin.css, printed in <head>. */
    public static function cssVariables(): string
    {
        $t = config('blumen.tokens');

        return sprintf(
            ':root{--bl-ground:%s;--bl-ink:%s;--bl-ink-muted:%s;--bl-rule:%s;--bl-raised:%s;--bl-alert:%s;--bl-corner:%s}',
            $t['ground'], $t['ink'], $t['ink_muted'], $t['rule'], $t['raised'], $t['alert'], config('blumen.corner'),
        );
    }

    /**
     * @param  array<int, string>  $hex
     * @return array<int, string>
     */
    private static function palette(array $hex): array
    {
        return array_map(fn (string $c) => Color::convertToOklch($c), $hex);
    }
}
