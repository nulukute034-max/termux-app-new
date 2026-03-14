package com.termux.app.fragments.settings;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.termux.R;
import com.termux.app.TermuxActivity;
import com.termux.app.util.TermuxCommandRunner;
import com.termux.app.vnc.TermuxVncCommands;

public class TermuxVNCPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.termux_vnc_preferences, rootKey);

        configureActionPreference("vnc_install_desktop", TermuxVncCommands.buildInstallCommand(getContext()));
        configureActionPreference("vnc_start_gui", TermuxVncCommands.buildStartGuiCommand(getContext()));
        configureActionPreference("vnc_stop_gui", TermuxVncCommands.buildStopGuiCommand(getContext()));
        configureActionPreference("vnc_status", TermuxVncCommands.buildStatusCommand(getContext()));
        configureActionPreference("vnc_set_password", "proot-distro login --shared-tmp debian -- bash -lc \"vncpasswd\"");
        configureActionPreference("vnc_enable_autostart", TermuxVncCommands.buildEnableAutostartCommand(getContext()));
        configureActionPreference("vnc_disable_autostart", TermuxVncCommands.buildDisableAutostartCommand());

        Preference openTab = findPreference("vnc_open_tab");
        if (openTab != null) {
            openTab.setOnPreferenceClickListener(preference -> {
                Context context = getContext();
                if (context != null) {
                    Intent intent = new Intent(context, TermuxActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    intent.putExtra(TermuxActivity.EXTRA_OPEN_VNC_TAB, true);
                    context.startActivity(intent);
                }
                return true;
            });
        }
    }

    private void configureActionPreference(String key, @Nullable String command) {
        Preference pref = findPreference(key);
        if (pref == null || command == null) return;
        pref.setOnPreferenceClickListener(preference -> {
            Context context = getContext();
            if (context != null) {
                TermuxCommandRunner.runInNewSession(context, command, pref.getTitle().toString());
            }
            return true;
        });
    }
}
