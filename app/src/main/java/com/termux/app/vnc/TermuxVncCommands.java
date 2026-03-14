package com.termux.app.vnc;

import android.content.Context;

import com.termux.shared.termux.TermuxConstants;

public final class TermuxVncCommands {

    private TermuxVncCommands() {
    }

    public static String buildInstallCommand(Context context) {
        String desktopPackages = getDesktopPackages(TermuxVncPreferences.getDesktopEnv(context));
        return "pkg update -y && " +
            "pkg install -y proot-distro && " +
            "proot-distro install debian || true && " +
            "proot-distro login --shared-tmp debian -- bash -lc \"apt update && apt install -y tigervnc-standalone-server novnc websockify " + desktopPackages + "\"";
    }

    public static String buildStartGuiCommand(Context context) {
        int display = TermuxVncPreferences.getDisplay(context);
        String geometry = TermuxVncPreferences.getGeometry(context);
        boolean localhostOnly = TermuxVncPreferences.isLocalhostOnly(context);
        int vncPort = TermuxVncPreferences.getVncPort(context);
        int httpPort = TermuxVncPreferences.getHttpPort(context);
        String desktopEnv = TermuxVncPreferences.getDesktopEnv(context);
        String password = TermuxVncPreferences.getVncPassword(context);

        String vncArgs = ":" + display + " -geometry " + geometry + " -depth 24";
        if (localhostOnly) vncArgs += " -localhost";

        String xstartup = buildXstartupContent(desktopEnv);
        String xstartupPath = "$HOME/.vnc/xstartup";

        String passwordSetup = "";
        if (password != null && !password.isEmpty()) {
            String escaped = password.replace("'", "'\\''");
            passwordSetup = "printf '%s\\n%s\\n\\n' '" + escaped + "' '" + escaped + "' | vncpasswd >/dev/null 2>&1 && ";
        }

        return "proot-distro login --shared-tmp debian -- bash -lc \"mkdir -p $HOME/.vnc && " +
            "cat > " + xstartupPath + " <<'EOF'\n" + xstartup + "\nEOF\n" +
            "chmod +x " + xstartupPath + " && " +
            passwordSetup +
            "vncserver " + vncArgs + " && " +
            "pkill -f 'websockify.*" + httpPort + "' >/dev/null 2>&1 || true && " +
            "nohup websockify --web=/usr/share/novnc/ " + httpPort + " localhost:" + vncPort + " >/dev/null 2>&1 &\"";
    }

    public static String buildStopGuiCommand(Context context) {
        int display = TermuxVncPreferences.getDisplay(context);
        int httpPort = TermuxVncPreferences.getHttpPort(context);
        return "proot-distro login --shared-tmp debian -- bash -lc \"vncserver -kill :" + display + " >/dev/null 2>&1 || true && " +
            "pkill -f 'websockify.*" + httpPort + "' >/dev/null 2>&1 || true\"";
    }

    public static String buildStatusCommand(Context context) {
        int display = TermuxVncPreferences.getDisplay(context);
        int httpPort = TermuxVncPreferences.getHttpPort(context);
        return "proot-distro login --shared-tmp debian -- bash -lc \"vncserver -list || true; " +
            "pgrep -a websockify || true; " +
            "ss -ltnp 2>/dev/null | grep :" + httpPort + " || true\"";
    }

    public static String buildEnableAutostartCommand(Context context) {
        String scriptPath = "$HOME/.termux/boot/start-gui.sh";
        String startCommand = buildStartGuiCommand(context);
        return "mkdir -p $HOME/.termux/boot && " +
            "cat > " + scriptPath + " <<'EOF'\n" +
            "#!/data/data/com.termux/files/usr/bin/bash\n" +
            "export PATH=$PATH:/data/data/com.termux/files/usr/bin\n" +
            startCommand + "\nEOF\n" +
            "chmod +x " + scriptPath;
    }

    public static String buildDisableAutostartCommand() {
        return "rm -f $HOME/.termux/boot/start-gui.sh";
    }

    private static String buildXstartupContent(String desktopEnv) {
        String desktopCommand;
        switch (desktopEnv) {
            case TermuxVncPreferences.DESKTOP_LXDE:
                desktopCommand = "startlxde";
                break;
            case TermuxVncPreferences.DESKTOP_MATE:
                desktopCommand = "mate-session";
                break;
            case TermuxVncPreferences.DESKTOP_XFCE:
            default:
                desktopCommand = "startxfce4";
                break;
        }

        return "#!/data/data/com.termux/files/usr/bin/sh\n" +
            "export PULSE_SERVER=127.0.0.1\n" +
            "dbus-launch --exit-with-session " + desktopCommand + "\n";
    }

    private static String getDesktopPackages(String desktopEnv) {
        switch (desktopEnv) {
            case TermuxVncPreferences.DESKTOP_LXDE:
                return "lxde";
            case TermuxVncPreferences.DESKTOP_MATE:
                return "mate-desktop-environment";
            case TermuxVncPreferences.DESKTOP_XFCE:
            default:
                return "xfce4 xfce4-goodies";
        }
    }
}
