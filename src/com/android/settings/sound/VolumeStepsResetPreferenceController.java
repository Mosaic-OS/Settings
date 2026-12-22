/*
 * Copyright (C) 2026 The MosaicOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.sound;

import android.content.ContentResolver;
import android.content.Context;
import android.os.UserManager;
import android.provider.Settings.Global;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.core.BasePreferenceController;
import com.android.settingslib.widget.ButtonPreference;

public class VolumeStepsResetPreferenceController extends BasePreferenceController {
    private static final String[] KEYS = {
            Global.MAX_MUSIC_VOLUME,
            Global.MAX_CALL_VOLUME,
            Global.MAX_RING_VOLUME,
            Global.MAX_NOTIFICATION_VOLUME,
            Global.MAX_ALARM_VOLUME,
    };

    public VolumeStepsResetPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        ButtonPreference button = screen.findPreference(getPreferenceKey());
        if (button == null) return;
        button.setOnClickListener(v -> {
            if (!canReset()) return;
            ContentResolver resolver = mContext.getContentResolver();
            // Clearing a choice makes AudioService fall back to the stream's stock maximum.
            for (String key : KEYS) {
                Global.putString(resolver, key, null);
            }
            updateState(button);
        });
    }

    @Override
    public void updateState(Preference preference) {
        preference.setEnabled(canReset());
    }

    private boolean canReset() {
        if (mContext.getSystemService(UserManager.class)
                .hasUserRestriction(UserManager.DISALLOW_ADJUST_VOLUME)) {
            return false;
        }
        ContentResolver resolver = mContext.getContentResolver();
        for (String key : KEYS) {
            int stock = Global.getInt(resolver, "default_" + key, 0);
            if (Global.getInt(resolver, key, stock) != stock) return true;
        }
        return false;
    }
}
