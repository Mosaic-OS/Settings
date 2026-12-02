/*
 * Copyright (C) 2026 The MosaicOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.sound;

import android.app.settings.SettingsEnums;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;

import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

@SearchIndexable
public class VolumeStepsSettings extends DashboardFragment {
    private final BroadcastReceiver mRangeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updatePreferenceStates();
        }
    };

    @Override
    public void onStart() {
        super.onStart();
        requireContext().registerReceiver(mRangeReceiver, new IntentFilter(AudioManager.ACTION_MAX_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);
        updatePreferenceStates();
    }

    @Override
    public void onStop() {
        requireContext().unregisterReceiver(mRangeReceiver);
        super.onStop();
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.volume_steps_settings;
    }

    @Override
    protected String getLogTag() {
        return "VolumeStepsSettings";
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.SOUND;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.volume_steps_settings);
}
