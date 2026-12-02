/*
 * Copyright (C) 2026 The MosaicOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.sound;

import android.content.Context;
import android.os.UserManager;
import android.provider.Settings.Global;

import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.SliderPreferenceController;
import com.android.settings.notification.AudioHelper;
import com.android.settings.notification.NotificationVolumePreference;
import com.android.settings.notification.SeparateRingVolumePreference;
import com.android.settingslib.widget.SliderPreference;

public class VolumeStepsPreferenceController extends SliderPreferenceController {
    public VolumeStepsPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        if (Global.MAX_RING_VOLUME.equals(getPreferenceKey())
                && !new SeparateRingVolumePreference(mContext).isAvailable(mContext)) {
            return UNSUPPORTED_ON_DEVICE;
        }
        if (Global.MAX_NOTIFICATION_VOLUME.equals(getPreferenceKey())
                && !new NotificationVolumePreference(new AudioHelper(mContext)).isAvailable(mContext)) {
            return UNSUPPORTED_ON_DEVICE;
        }
        return AVAILABLE;
    }

    @Override
    public int getMin() {
        return Global.getInt(mContext.getContentResolver(), "default_" + getPreferenceKey(), 0);
    }

    @Override
    public int getMax() {
        return 100;
    }

    @Override
    public int getSliderPosition() {
        int min = getMin();
        int value = Global.getInt(mContext.getContentResolver(), getPreferenceKey(), min);
        return value >= min && value <= getMax() ? value : min;
    }

    private boolean canAdjust(int min) {
        return min > 0 && min < getMax() && !mContext.getSystemService(UserManager.class)
                .hasUserRestriction(UserManager.DISALLOW_ADJUST_VOLUME);
    }

    @Override
    public boolean setSliderPosition(int position) {
        int min = getMin();
        return canAdjust(min) && position >= min && position <= getMax()
                && Global.putInt(mContext.getContentResolver(), getPreferenceKey(), position);
    }

    @Override
    public void updateState(Preference preference) {
        SliderPreference slider = (SliderPreference) preference;
        int min = getMin();
        int value = getSliderPosition();
        slider.setEnabled(canAdjust(min));
        slider.setMax(getMax());
        // Material requires a nonempty range even for a disabled slider.
        slider.setMin(Math.max(0, Math.min(min, getMax() - 1)));
        slider.setSliderIncrement(1);
        slider.setValue(value);
        slider.setSummary(value > 0 ? mContext.getResources().getQuantityString(
                R.plurals.volume_steps_count, value, value) : null);
        slider.setOnPreferenceChangeListener((pref, newValue) -> {
            int steps = (int) newValue;
            if (!setSliderPosition(steps)) return false;
            slider.setSummary(mContext.getResources().getQuantityString(
                    R.plurals.volume_steps_count, steps, steps));
            return true;
        });
    }
}
