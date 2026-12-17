package com.littlecodesauce.oplusroot;

import android.content.Context;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Wireless debugging backend: pair with the device over SPAKE2, then use the
 * resulting ADB shell (uid 2000) as a Shizuku-less shell channel.
 */
public final class WirelessAdb {
    private static final Object LOCK = new Object();
    private static volatile boolean connected;
    private static volatile String host = "127.0.0.1";
    private static volatile int port = -1;
    private static volatile AdbKey key;
    private static volatile Context appContext;

    private static final String RC_MARK = "__WADB_RC__";

    public static void init(Context ctx) {
        appContext = ctx.getApplicationContext();
    }

    public static boolean isConnected() {
        return connected;
    }

    public static String status() {
        return connected ? ("connected " + host + ":" + port) : "disconnected";
    }

    public static boolean pair(Context ctx, String host, int pairPort, String code) throws Exception {
        AdbKey k = AdbKey.load(ctx, "oplusroot");
        AdbPairingClient c = new AdbPairingClient(host, pairPort, code, k);
        try {
            return c.start();
        } finally {
            c.close();
        }
    }

    public static boolean connect(Context ctx, String host, int connectPort) throws Exception {
        synchronized (LOCK) {
            AdbKey k = AdbKey.load(ctx, "oplusroot");
            AdbClient c = new AdbClient(host, connectPort, k);
            try {
                c.connect();
            } finally {
                c.close();
            }
            key = k;
            WirelessAdb.host = host;
            WirelessAdb.port = connectPort;
            connected = true;
            return true;
        }
    }

    public static void disconnect() {
        synchronized (LOCK) {
            connected = false;
            port = -1;
            key = null;
        }
    }

    private static String quote(String s) {
        return "'" + s.replace("'", "'\\''") + "'";
    }

    private static String buildCommand(String[] argv, String[] env, String dir) {
        StringBuilder sb = new StringBuilder();
        if (dir != null && !dir.isEmpty()) {
            sb.append("cd ").append(quote(dir)).append(" && ");
        }
        if (env != null) {
            for (String e : env) {
                int eq = e.indexOf('=');
                if (eq <= 0) continue;
                sb.append(e, 0, eq).append('=').append(quote(e.substring(eq + 1))).append(' ');
            }
        }
        for (int i = 0; i < argv.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(quote(argv[i]));
        }
        return sb.toString();
    }

    /** Drop-in replacement for Shz.exec over the ADB shell transport. */
    public static String exec(String[] argv, String[] env, String dir) {
        if (!connected || key == null) return "__ERR__wireless adb not connected\n";
        final String cmd = buildCommand(argv, env, dir);
        final StringBuilder out = new StringBuilder();
        final int[] rc = {-1};
        final boolean[] sawMarker = {false};
        final AdbClient[] holder = new AdbClient[1];
        try {
            AdbClient c = new AdbClient(host, port, key);
            holder[0] = c;
            c.connect();
            c.shellCommand("(" + cmd + "); echo " + RC_MARK + "=$?", new AdbClient.ShellListener() {
                @Override public void onData(byte[] chunk) {
                    out.append(new String(chunk, StandardCharsets.UTF_8));
                    int idx = out.indexOf(RC_MARK + "=");
                    if (idx >= 0) {
                        int nl = out.indexOf("\n", idx);
                        if (nl < 0) nl = out.length();
                        String line = out.substring(idx + RC_MARK.length() + 1, nl).trim();
                        try { rc[0] = Integer.parseInt(line); } catch (Throwable ignored) {}
                        out.delete(idx, nl + 1);
                        sawMarker[0] = true;
                        try { holder[0].close(); } catch (Throwable ignored) {}
                    }
                }
            });
        } catch (Throwable t) {
            if (!sawMarker[0]) out.append("__ERR__").append(t).append('\n');
        } finally {
            if (holder[0] != null) holder[0].close();
        }
        if (!sawMarker[0] && rc[0] < 0) return out.append("__EXIT__-1\n").toString();
        return out.append("__EXIT__").append(rc[0]).append('\n').toString();
    }
}