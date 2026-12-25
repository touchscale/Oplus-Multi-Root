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
            /* 把成功的端口记下来：App 重启后静态状态清空，autoReconnectWadb
             * 靠这个端口直接重连（RSA key 一直存在 adbkey_material 里，
             * 设备端在配对时也记住了它，不需要重新配对）。
             * 走通知配对流程（WirelessDebugService）时也是从这里落盘。 */
            try {
                Context pc = appContext != null ? appContext : ctx;
                pc.getSharedPreferences("oplus_root", Context.MODE_PRIVATE)
                        .edit().putString("wadb_conn_port", String.valueOf(connectPort))
                        .apply();
            } catch (Throwable ignored) {}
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
    private static long lastRediscover;
    private static final Object REDISCOVER_LOCK = new Object();

    /**
     * 端口变了（接上就 ConnectException / EOF / 被断）时，用 mDNS 重新找一次
     * "_adb-tls-connect._tcp" 并重连。无线调试的端口每次开关都会换，旧端口会
     * 一直 ECONNREFUSED；不带这一步，App 只会在故障里反复拿着死端口报错。
     */
    public static boolean rediscoverAndConnect(long timeoutMs) {
        if (appContext == null) return false;
        synchronized (REDISCOVER_LOCK) {
            long now = System.currentTimeMillis();
            if (now - lastRediscover < 3000) return false;
            lastRediscover = now;
        }
        final android.net.nsd.NsdManager nsd =
                (android.net.nsd.NsdManager) appContext.getSystemService(Context.NSD_SERVICE);
        if (nsd == null) return false;
        final java.util.concurrent.CountDownLatch latch =
                new java.util.concurrent.CountDownLatch(1);
        final int[] found = {-1};
        final android.net.nsd.NsdManager.DiscoveryListener dl =
                new android.net.nsd.NsdManager.DiscoveryListener() {
                    @Override public void onServiceFound(android.net.nsd.NsdServiceInfo info) {
                        try {
                            nsd.resolveService(info, new android.net.nsd.NsdManager.ResolveListener() {
                                @Override public void onResolveFailed(
                                        android.net.nsd.NsdServiceInfo i, int err) {}
                                @Override public void onServiceResolved(
                                        android.net.nsd.NsdServiceInfo i) {
                                    if (found[0] < 0) {
                                        found[0] = i.getPort();
                                        latch.countDown();
                                    }
                                }
                            });
                        } catch (Throwable ignored) {}
                    }
                    @Override public void onServiceLost(android.net.nsd.NsdServiceInfo info) {}
                    @Override public void onDiscoveryStarted(String t) {}
                    @Override public void onDiscoveryStopped(String t) {}
                    @Override public void onStartDiscoveryFailed(String t, int err) {}
                    @Override public void onStopDiscoveryFailed(String t, int err) {}
                };
        try {
            nsd.discoverServices("_adb-tls-connect._tcp",
                    android.net.nsd.NsdManager.PROTOCOL_DNS_SD, dl);
            latch.await(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (Throwable ignored) {
        } finally {
            try { nsd.stopServiceDiscovery(dl); } catch (Throwable ignored) {}
        }
        if (found[0] <= 0) return false;
        try {
            return connect(appContext, "127.0.0.1", found[0]);
        } catch (Throwable t) {
            return false;
        }
    }

    public static String exec(String[] argv, String[] env, String dir) {
        if (!connected || key == null) return "__ERR__wireless adb not connected\n";
        String r = execOnce(argv, env, dir);
        if (r != null && r.contains("__ERR__")) {
            /* 连接断了/端口变了：mDNS 找一次新端口，重连后重试一次。 */
            boolean linkGone = r.contains("ConnectException")
                    || r.contains("EOFException")
                    || r.contains("SocketTimeoutException")
                    || r.contains("SocketException")
                    || r.contains("Connection reset")
                    || r.contains("Broken pipe")
                    || r.contains("Connection refused")
                    || r.contains("not connected");
            if (linkGone && rediscoverAndConnect(5000)) {
                return execOnce(argv, env, dir);
            }
        }
        return r;
    }

    private static String execOnce(String[] argv, String[] env, String dir) {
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