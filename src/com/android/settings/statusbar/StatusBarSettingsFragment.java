/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.statusbar;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.os.Bundle;

import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

/** Settings &gt; System &gt; Status bar — host screen for the status bar features. */
@SearchIndexable(forTarget = SearchIndexable.MOBILE)
public class StatusBarSettingsFragment extends DashboardFragment {

    private static final String TAG = "StatusBarSettingsFragment";

    // AOSP's StatusBarSettings inflates the same XML, so our entries are hidden there by default.
    private static final String[] MOSAIC_KEYS = {"network_traffic_settings"};

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.status_bar_settings;
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        super.onCreatePreferences(savedInstanceState, rootKey);
        for (String key : MOSAIC_KEYS) {
            final Preference pref = findPreference(key);
            if (pref != null) pref.setVisible(true);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() != null) {
            getActivity().setTitle(getString(R.string.status_bar_settings));
        }
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DISPLAY;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.status_bar_settings) {
                @Override
                protected boolean isPageSearchEnabled(Context context) {
                    return true;
                }
            };
}
