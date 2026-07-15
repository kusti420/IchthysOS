/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.systemui.statusbar.notification.row;

import android.content.Context;
import android.provider.Settings;

/** Helpers for the Custom Options pitch-black + vivid-accent theme in notifications. */
final class PitchBlackTheme {

    private PitchBlackTheme() {}

    static boolean isEnabled(Context context) {
        return Settings.Secure.getInt(context.getContentResolver(), "custom_pitch_black", 0) == 1;
    }

    /** The exact accent seed the user picked (vivid), or a fuchsia fallback. */
    static int accentColor(Context context) {
        try {
            String json =
                    Settings.Secure.getString(
                            context.getContentResolver(),
                            "theme_customization_overlay_packages");
            if (json != null) {
                int i = json.indexOf("system_palette");
                if (i >= 0) {
                    int q = json.indexOf('"', json.indexOf(':', i)) + 1;
                    int e = json.indexOf('"', q);
                    return (int) Long.parseLong(json.substring(q, e), 16);
                }
            }
        } catch (Exception ignored) {
        }
        return 0xFFFF0080;
    }
}
