package com.termux.app.vnc;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import androidx.preference.PreferenceManager;

public final class TermuxVncPreferences {

    public static final String KEY_USE_CUSTOM_URL = "vnc_use_custom_url";
    public static final String KEY_CUSTOM_URL = "vnc_custom_url";
    public static final String KEY_HOST = "vnc_host";
    public static final String KEY_HTTP_PORT = "vnc_http_port";
    public static final String KEY_PATH = "vnc_path";
    public static final String KEY_DISPLAY = "vnc_display";
    public static final String KEY_VNC_PORT = "vnc_port";
    public static final String KEY_GEOMETRY = "vnc_geometry";
    public static final String KEY_LOCALHOST_ONLY = "vnc_localhost_only";
    public static final String KEY_AUTO_CONNECT = "vnc_auto_connect";
    public static final String KEY_AUTO_START_GUI = "vnc_auto_start_gui";
    public static final String KEY_DESKTOP_ENV = "vnc_desktop_env";
    public static final String KEY_VNC_PASSWORD = "vnc_password";

    public static final String DESKTOP_XFCE = "xfce4";
    public static final String DESKTOP_LXDE = "lxde";
    public static final String DESKTOP_MATE = "mate";

    private TermuxVncPreferences() {
    }

    private static SharedPreferences prefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static boolean useCustomUrl(Context context) {
        return prefs(context).getBoolean(KEY_USE_CUSTOM_URL, false);
    }

    public static String getCustomUrl(Context context) {
        return prefs(context).getString(KEY_CUSTOM_URL, "");
    }

    public static String getHost(Context context) {
        return prefs(context).getString(KEY_HOST, "127.0.0.1");
    }

    public static int getHttpPort(Context context) {
        return parseInt(prefs(context).getString(KEY_HTTP_PORT, "6080"), 6080);
    }

    public static String getPath(Context context) {
        String path = prefs(context).getString(KEY_PATH, "/");
        if (TextUtils.isEmpty(path)) return "/";
        return path.startsWith("/") ? path : "/" + path;
    }

    public static int getDisplay(Context context) {
        return parseInt(prefs(context).getString(KEY_DISPLAY, "1"), 1);
    }

    public static int getVncPort(Context context) {
        int configured = parseInt(prefs(context).getString(KEY_VNC_PORT, ""), -1);
        if (configured > 0) return configured;
        return 5900 + getDisplay(context);
    }

    public static String getGeometry(Context context) {
        return prefs(context).getString(KEY_GEOMETRY, "1280x720");
    }

    public static boolean isLocalhostOnly(Context context) {
        return prefs(context).getBoolean(KEY_LOCALHOST_ONLY, true);
    }

    public static boolean isAutoConnect(Context context) {
        return prefs(context).getBoolean(KEY_AUTO_CONNECT, true);
    }

    public static boolean isAutoStartGui(Context context) {
        return prefs(context).getBoolean(KEY_AUTO_START_GUI, false);
    }

    public static String getDesktopEnv(Context context) {
        return prefs(context).getString(KEY_DESKTOP_ENV, DESKTOP_XFCE);
    }

    public static String getVncPassword(Context context) {
        return prefs(context).getString(KEY_VNC_PASSWORD, "");
    }

    public static String getVncUrl(Context context) {
        if (useCustomUrl(context)) {
            String custom = getCustomUrl(context);
            if (!TextUtils.isEmpty(custom)) return custom.trim();
        }

        String host = getHost(context);
        if (TextUtils.isEmpty(host)) host = "127.0.0.1";
        int port = getHttpPort(context);
        String path = getPath(context);
        return "http://" + host + ":" + port + path;
    }

    private static int parseInt(String value, int fallback) {
        if (TextUtils.isEmpty(value)) return fallback;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
