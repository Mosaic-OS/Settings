/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.statusbar;

import android.app.settings.SettingsEnums;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.TwoStatePreference;

import com.android.internal.util.StatusBarClockPosition;
import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

/** Settings &gt; System &gt; Status bar — host screen for the status bar features. */
@SearchIndexable(forTarget = SearchIndexable.MOBILE)
public class StatusBarSettingsFragment extends DashboardFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String TAG = "StatusBarSettingsFragment";

    // AOSP's StatusBarSettings inflates the same XML, so our entries are hidden there by default.
    private static final String[] MOSAIC_KEYS = {
            "status_bar_quick_qs_pulldown", "network_traffic_settings",
            "status_bar_system_icons", "status_bar_clock_category"};

    private static final String QUICK_PULLDOWN_TAG = "StatusBarQuickPulldown";
    private static final String STATUS_BAR_QUICK_QS_PULLDOWN = "status_bar_quick_qs_pulldown";

    private static final String CLOCK_SECONDS = "clock_seconds";

    private static final int PULLDOWN_DIR_NONE = 0;
    private static final int PULLDOWN_DIR_RIGHT = 1;
    private static final int PULLDOWN_DIR_LEFT = 2;
    private static final int PULLDOWN_DIR_BOTH = 3;

    private ListPreference mQuickPulldown;
    private ListPreference mClockPosition;
    private TwoStatePreference mClockSeconds;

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

        mQuickPulldown = findPreference(STATUS_BAR_QUICK_QS_PULLDOWN);
        if (mQuickPulldown != null) {
            mQuickPulldown.setOnPreferenceChangeListener(this);
        }
        mClockPosition = findPreference(StatusBarClockPosition.SETTING);
        if (mClockPosition != null) {
            mClockPosition.setOnPreferenceChangeListener(this);
        }
        mClockSeconds = findPreference(CLOCK_SECONDS);
        if (mClockSeconds != null) {
            mClockSeconds.setOnPreferenceChangeListener(this);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() != null) {
            getActivity().setTitle(getString(R.string.status_bar_settings));
        }
        updateQuickPulldown();
        updateClockPreferences();
    }

    private void updateClockPreferences() {
        if (mClockPosition != null) {
            // The center is only offered where no camera cutout would cover the clock.
            final boolean centerAllowed = StatusBarClockPosition.isCenterAllowed(getContext());
            final String left = getString(R.string.status_bar_custom_clock_left);
            final String right = getString(R.string.status_bar_custom_clock_right);
            mClockPosition.setEntries(centerAllowed
                    ? new CharSequence[] {
                            left, getString(R.string.status_bar_custom_clock_center), right}
                    : new CharSequence[] {left, right});
            mClockPosition.setEntryValues(centerAllowed
                    ? new CharSequence[] {StatusBarClockPosition.LEFT,
                            StatusBarClockPosition.CENTER, StatusBarClockPosition.RIGHT}
                    : new CharSequence[] {
                            StatusBarClockPosition.LEFT, StatusBarClockPosition.RIGHT});
            mClockPosition.setValue(StatusBarClockPosition.resolve(getContext(),
                    Settings.Secure.getString(
                            getContentResolver(), StatusBarClockPosition.SETTING)));
        }
        if (mClockSeconds != null) {
            mClockSeconds.setChecked(
                    Settings.Secure.getInt(getContentResolver(), CLOCK_SECONDS, 0) != 0);
        }
    }

    private void updateQuickPulldown() {
        if (mQuickPulldown == null) return;
        // RTL swaps the left/right entry labels.
        mQuickPulldown.setEntries(isRtl()
                ? R.array.status_bar_quick_qs_pulldown_entries_rtl
                : R.array.status_bar_quick_qs_pulldown_entries);
        mQuickPulldown.setEntryValues(R.array.status_bar_quick_qs_pulldown_values);
        final int val = Settings.Secure.getInt(getContext().getContentResolver(),
                STATUS_BAR_QUICK_QS_PULLDOWN, PULLDOWN_DIR_NONE);
        mQuickPulldown.setValue(String.valueOf(val));
        updateQuickPulldownSummary(val);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference == mClockPosition) {
            return Settings.Secure.putString(getContentResolver(),
                    StatusBarClockPosition.SETTING, (String) newValue);
        }
        if (preference == mClockSeconds) {
            return Settings.Secure.putInt(
                    getContentResolver(), CLOCK_SECONDS, (Boolean) newValue ? 1 : 0);
        }
        if (preference == mQuickPulldown) {
            if (!(newValue instanceof String)) {
                Log.w(QUICK_PULLDOWN_TAG, "Invalid quick pulldown selection type");
                return false;
            }
            final int val;
            try {
                val = Integer.parseInt((String) newValue);
            } catch (NumberFormatException e) {
                Log.w(QUICK_PULLDOWN_TAG, "Invalid quick pulldown selection");
                return false;
            }
            if (val < PULLDOWN_DIR_NONE || val > PULLDOWN_DIR_BOTH) {
                Log.w(QUICK_PULLDOWN_TAG, "Quick pulldown selection out of range: " + val);
                return false;
            }
            final ContentResolver resolver = preference.getContext().getContentResolver();
            boolean writeSucceeded = false;
            int readback = -1;
            String writeError = "none";
            String readError = "none";
            try {
                writeSucceeded = Settings.Secure.putInt(resolver, STATUS_BAR_QUICK_QS_PULLDOWN, val);
            } catch (RuntimeException e) {
                writeError = e.getClass().getSimpleName();
            }
            try {
                readback = Settings.Secure.getInt(resolver, STATUS_BAR_QUICK_QS_PULLDOWN, -1);
            } catch (RuntimeException e) {
                readError = e.getClass().getSimpleName();
            }
            final boolean accepted = writeSucceeded && val == readback;
            final String result = "selection chosen=" + val + " user=" + resolver.getUserId()
                    + " write=" + writeSucceeded + " readback=" + readback + " accepted=" + accepted
                    + " writeError=" + writeError + " readError=" + readError;
            if (accepted) {
                Log.d(QUICK_PULLDOWN_TAG, result);
                updateQuickPulldownSummary(val);
            } else {
                Log.w(QUICK_PULLDOWN_TAG, result);
            }
            return accepted;
        }
        return false;
    }

    private void updateQuickPulldownSummary(int value) {
        if (mQuickPulldown == null) return;
        final String summary;
        switch (value) {
            case PULLDOWN_DIR_BOTH:
                summary = getString(R.string.status_bar_quick_qs_pulldown_summary,
                        getString(R.string.status_bar_quick_qs_pulldown_summary_both));
                break;
            case PULLDOWN_DIR_LEFT:
            case PULLDOWN_DIR_RIGHT:
                // RTL swaps the left/right meaning in the displayed text.
                summary = getString(R.string.status_bar_quick_qs_pulldown_summary,
                        getString((value == PULLDOWN_DIR_LEFT) ^ isRtl()
                                ? R.string.status_bar_quick_qs_pulldown_summary_left
                                : R.string.status_bar_quick_qs_pulldown_summary_right));
                break;
            default:
                summary = getString(R.string.status_bar_quick_qs_pulldown_off);
                break;
        }
        mQuickPulldown.setSummary(summary);
    }

    private boolean isRtl() {
        return getResources().getConfiguration().getLayoutDirection()
                == View.LAYOUT_DIRECTION_RTL;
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
