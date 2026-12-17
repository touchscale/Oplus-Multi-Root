package com.littlecodesauce.oplusroot;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Wireless debugging pairing service, modelled on Shizuku's starter:
 * discovers the ADB pairing/connect ports over mDNS, posts a notification with
 * a RemoteInput for the 6-digit code, then pairs and connects automatically.
 */
public class WirelessDebugService extends Service {
    public static final String ACTION_START = "com.littlecodesauce.oplusroot.WADB_START";
    public static final String ACTION_PAIR = "com.littlecodesauce.oplusroot.WADB_PAIR";
    public static final String KEY_CODE = "code";
    public static final String ACTION_STATE = "com.littlecodesauce.oplusroot.WADB_STATE";
    private static final String TAG = "WadbService";
    private static final String CHANNEL = "wadb_pairing";
    private static final int NID = 0x5741;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Object lock = new Object();
    private String pairHost = "127.0.0.1";
    private int pairPort = -1;
    private String connHost = "127.0.0.1";
    private int connPort = -1;
    private String pendingCode;
    private boolean pairing;
    private boolean paired;
    private boolean connected;
    private boolean running;
    private NsdManager nsd;
    private NsdManager.DiscoveryListener pairListener;
    private NsdManager.DiscoveryListener connListener;

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        NotificationChannel ch = new NotificationChannel(CHANNEL, "无线调试配对",
                NotificationManager.IMPORTANCE_DEFAULT);
        if (nm != null) nm.createNotificationChannel(ch);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_PAIR.equals(action)) {
            if (!running) {
                running = true;
                startDiscovery();
            }
            String code = intent.getStringExtra(KEY_CODE);
            if (code != null && !code.trim().isEmpty()) onPairReply(code.trim());
            return START_STICKY;
        }
        NotificationManager nm0 = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm0 != null) nm0.notify(NID, buildNotification("等待配对码",
                "请在系统通知里输入无线调试的 6 位配对码"));
        if (running) stopDiscovery();
        running = true;
        startDiscovery();
        return START_STICKY;
    }

    @Override public void onDestroy() {
        running = false;
        stopDiscovery();
        io.shutdownNow();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    private void dlog(String msg) {
        Log.i(TAG, msg);
        try {
            java.io.File f = new java.io.File(getFilesDir(), "wadb.log");
            java.io.FileOutputStream fos = new java.io.FileOutputStream(f, true);
            fos.write((new java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US)
                    .format(new java.util.Date()) + " " + msg + "\n").getBytes("UTF-8"));
            fos.close();
        } catch (Throwable ignored) {}
    }

    // ---- mDNS discovery ----------------------------------------------------

    private void startDiscovery() {
        if (nsd == null) nsd = (NsdManager) getSystemService(Context.NSD_SERVICE);
        if (nsd == null) return;
        discover("_adb-tls-pairing._tcp", true);
        discover("_adb-tls-connect._tcp", false);
    }

    private void stopDiscovery() {
        try { if (nsd != null && pairListener != null) nsd.stopServiceDiscovery(pairListener); } catch (Throwable ignored) {}
        try { if (nsd != null && connListener != null) nsd.stopServiceDiscovery(connListener); } catch (Throwable ignored) {}
    }

    private void discover(String type, final boolean forPair) {
        if (nsd == null) return;
        NsdManager.DiscoveryListener l = new NsdManager.DiscoveryListener() {
            @Override public void onServiceFound(NsdServiceInfo info) {
                dlog("service found " + info.getServiceName());
                try {
                    nsd.resolveService(info, new NsdManager.ResolveListener() {
                        @Override public void onResolveFailed(NsdServiceInfo i, int err) {
                            dlog("resolve fail " + err + " " + i.getServiceName());
                        }
                        @Override public void onServiceResolved(NsdServiceInfo i) {
                            final int p = i.getPort();
                            /* adb wireless always listens on loopback as well; using
                             * 127.0.0.1 avoids link-local IPv6 scope surprises. */
                            String h = "127.0.0.1";
                            dlog("resolved " + (forPair ? "pair" : "conn") + " port=" + p
                                    + " host=" + (i.getHost() == null ? "?" : i.getHost().getHostAddress()));
                            synchronized (lock) {
                                if (forPair) { pairHost = h; pairPort = p; }
                                else { connHost = h; connPort = p; }
                            }
                            Log.i(TAG, "resolved " + (forPair ? "pair" : "conn") + " "
                                    + h + ":" + p);
                            main.post(new Runnable() {
                                @Override public void run() {
                                    maybePair();
                                    maybeConnect();
                                }
                            });
                        }
                    });
                } catch (Throwable t) {
                    Log.w(TAG, "resolve throw", t);
                }
            }
            @Override public void onServiceLost(NsdServiceInfo i) { dlog("service lost " + i.getServiceName()); }
            @Override public void onDiscoveryStarted(String t) { dlog("discovery started " + t); }
            @Override public void onDiscoveryStopped(String t) { dlog("discovery stopped " + t); }
            @Override public void onStartDiscoveryFailed(String t, int err) {
                dlog("discovery start fail " + err + " " + t);
                final boolean fp = forPair;
                main.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (running) discover(fp ? "_adb-tls-pairing._tcp"
                                : "_adb-tls-connect._tcp", fp);
                    }
                }, 2000);
            }
            @Override public void onStopDiscoveryFailed(String t, int err) {}
        };
        if (forPair) pairListener = l; else connListener = l;
        try {
            nsd.discoverServices(type, NsdManager.PROTOCOL_DNS_SD, l);
        } catch (Throwable t) {
            Log.w(TAG, "discover throw", t);
        }
    }

    private boolean isLocalAddress(String host) {
        try {
            java.util.Enumeration<java.net.NetworkInterface> ifs =
                    java.net.NetworkInterface.getNetworkInterfaces();
            while (ifs != null && ifs.hasMoreElements()) {
                java.util.Enumeration<java.net.InetAddress> addrs =
                        ifs.nextElement().getInetAddresses();
                while (addrs.hasMoreElements()) {
                    if (addrs.nextElement().getHostAddress().equals(host)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    // ---- pairing / connecting ---------------------------------------------

    private void onPairReply(String code) {
        synchronized (lock) {
            pendingCode = code;
        }
        updateNotification("收到配对码", "正在配对…");
        maybePair();
    }

    private void maybePair() {
        final String code;
        final String host;
        final int port;
        synchronized (lock) {
            if (pairing || paired || pendingCode == null) return;
            if (pairPort <= 0) {
                updateNotification("等待配对端口",
                        "请打开“使用配对码配对设备”弹窗，App 正在通过 mDNS 查找端口");
                return;
            }
            pairing = true;
            code = pendingCode;
            host = pairHost;
            port = pairPort;
        }
        dlog("pair start host=" + host + " port=" + port + " codeLen=" + code.length());
        io.execute(new Runnable() {
            @Override public void run() {
                boolean ok = false;
                Throwable err = null;
                try {
                    ok = WirelessAdb.pair(WirelessDebugService.this, host, port, code);
                } catch (Throwable t) {
                    err = t;
                }
                final boolean okFinal = ok;
                final Throwable errFinal = err;
                synchronized (lock) {
                    pairing = false;
                    if (okFinal) {
                        paired = true;
                        pendingCode = null;
                        /* Wireless debugging restarts its connect service after
                         * pairing; the pre-pairing port is often stale. */
                        connPort = -1;
                    } else {
                        pendingCode = null;
                    }
                }
                dlog("pair result ok=" + okFinal
                        + (errFinal != null ? " err=" + errFinal : ""));
                Log.i(TAG, "pair host=" + host + ":" + port + " ok=" + okFinal,
                        errFinal);
                main.post(new Runnable() {
                    @Override public void run() {
                        if (okFinal) {
                            updateNotification("配对成功", "正在连接无线 ADB…");
                            try {
                                if (nsd != null && connListener != null)
                                    nsd.stopServiceDiscovery(connListener);
                            } catch (Throwable ignored) {}
                            discover("_adb-tls-connect._tcp", false);
                            maybeConnect();
                        } else {
                            /* Pairing port changes every time the dialog is opened;
                             * refresh discovery so a stale port does not stick. */
                            stopDiscovery();
                            startDiscovery();
                            updateNotification("配对失败",
                                    "请保持“使用配对码配对设备”弹窗打开后重新输入配对码"
                                            + (errFinal != null ? "（" + errFinal + "）" : ""));
                        }
                    }
                });
            }
        });
    }

    private void maybeConnect() {
        final String host;
        final int port;
        synchronized (lock) {
            if (!paired || connected || connPort <= 0) return;
            connected = true; // mark in progress
            host = connHost;
            port = connPort;
        }
        dlog("connect start host=" + host + " port=" + port);
        io.execute(new Runnable() {
            @Override public void run() {
                boolean ok = false;
                Throwable err = null;
                try {
                    ok = WirelessAdb.connect(WirelessDebugService.this, host, port);
                } catch (Throwable t) {
                    err = t;
                }
                dlog("connect result ok=" + ok + (err != null ? " err=" + err : ""));
                final boolean okFinal = ok;
                final Throwable errFinal = err;
                if (!okFinal) {
                    synchronized (lock) { connected = false; }
                }
                Log.i(TAG, "connect host=" + host + ":" + port + " ok=" + okFinal,
                        errFinal);
                main.post(new Runnable() {
                    @Override public void run() {
                        if (okFinal) {
                            try {
                                sendBroadcast(new Intent(ACTION_STATE)
                                        .setPackage(getPackageName()));
                            } catch (Throwable ignored) {}
                            NotificationManager nm = (NotificationManager)
                                    getSystemService(NOTIFICATION_SERVICE);
                            if (nm != null) nm.cancel(NID);
                            stopSelf();
                        } else {
                            synchronized (lock) { connPort = -1; }
                            try {
                                if (nsd != null && connListener != null)
                                    nsd.stopServiceDiscovery(connListener);
                            } catch (Throwable ignored) {}
                            discover("_adb-tls-connect._tcp", false);
                            updateNotification("连接失败",
                                    "配对已成功但连接失败，正在重新发现连接端口"
                                            + (errFinal != null ? "（" + errFinal + "）" : ""));
                        }
                    }
                });
            }
        });
    }

    private void appendBusy(String addr) {
        /* Activity logs the connection lazily; nothing else to do here. */
    }

    private void updateNotification(String title, String text) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(NID, buildNotification(title, text));
    }

    private Notification buildNotification(String title, String text) {
        int icon = getApplicationInfo().icon;
        Intent reply = new Intent(this, WirelessPairReceiver.class)
                .setAction(WirelessPairReceiver.ACTION_REPLY);
        PendingIntent pi = PendingIntent.getBroadcast(this, 1, reply,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
        RemoteInput ri = new RemoteInput.Builder("code")
                .setLabel("输入 6 位配对码")
                .build();
        Notification.Action action = new Notification.Action.Builder(
                Icon.createWithResource(this, icon), "输入配对码", pi)
                .addRemoteInput(ri)
                .build();

        Intent stop = new Intent(this, WirelessDebugService.class)
                .setAction(ACTION_START); // placeholder; cancel removes service
        PendingIntent stopPi = PendingIntent.getService(this, 2, stop,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(true)
                .addAction(action);
        return b.build();
    }
}