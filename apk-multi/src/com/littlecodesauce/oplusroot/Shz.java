package com.littlecodesauce.oplusroot;

import android.content.pm.PackageManager;
import android.os.ParcelFileDescriptor;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import moe.shizuku.server.IRemoteProcess;
import moe.shizuku.server.IShizukuService;
import rikka.shizuku.Shizuku;

/** Minimal Shizuku shell bridge used by the multi-model runner. */
public final class Shz {
    public static boolean pingOK() {
        try { return Shizuku.pingBinder(); } catch (Throwable t) { return false; }
    }

    public static boolean permGranted() {
        try {
            if (!Shizuku.pingBinder()) return false;
            IShizukuService s = IShizukuService.Stub.asInterface(Shizuku.getBinder());
            if (s != null) return s.checkSelfPermission();
        } catch (Throwable ignored) {}
        try { return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED; }
        catch (Throwable t) { return false; }
    }


    /** Shizuku API 的权限结果回调不会更新自身的 permissionGranted 缓存。 */
    public static void setPermissionGranted(boolean granted) {
        try {
            java.lang.reflect.Field f = Shizuku.class.getDeclaredField("permissionGranted");
            f.setAccessible(true);
            f.setBoolean(null, granted);
        } catch (Throwable ignored) {}
    }
    public static boolean ready() { return (pingOK() && permGranted()) || WirelessAdb.isConnected(); }

    public static void requestPermission(int code) {
        try { Shizuku.requestPermission(code); } catch (Throwable ignored) {}
    }

    public static String status() {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("pingBinder = ").append(Shizuku.pingBinder()).append('\n');
            if (Shizuku.pingBinder()) {
                sb.append("version    = ").append(Shizuku.getVersion()).append('\n');
                sb.append("permission = ")
                  .append(permGranted() ? "GRANTED" : "DENIED").append('\n');
                IShizukuService s = IShizukuService.Stub.asInterface(Shizuku.getBinder());
                sb.append("server uid = ").append(s.getUid()).append('\n');
                sb.append("server ctx = ").append(s.getSELinuxContext()).append('\n');
            }
        } catch (Throwable t) {
            sb.append("err = ").append(t).append('\n');
        }
        return sb.toString();
    }

    public static String exec(String[] argv, String[] env, String dir) {
        if (WirelessAdb.isConnected()) return WirelessAdb.exec(argv, env, dir);
        final StringBuilder sb = new StringBuilder();
        try {
            IShizukuService svc = IShizukuService.Stub.asInterface(Shizuku.getBinder());
            final IRemoteProcess rp = svc.newProcess(argv, env, dir);
            Thread out = drain(new ParcelFileDescriptor.AutoCloseInputStream(rp.getInputStream()), sb);
            Thread err = drain(new ParcelFileDescriptor.AutoCloseInputStream(rp.getErrorStream()), sb);
            int rc = rp.waitFor();
            out.join(2000);
            err.join(2000);
            sb.append("__EXIT__").append(rc).append('\n');
            return sb.toString();
        } catch (Throwable t) {
            return sb.append("__ERR__").append(t).append('\n').toString();
        }
    }

    private static Thread drain(final java.io.InputStream in, final StringBuilder sb) {
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    BufferedReader r = new BufferedReader(new InputStreamReader(in));
                    String line;
                    while ((line = r.readLine()) != null) {
                        synchronized (sb) { sb.append(line).append('\n'); }
                    }
                } catch (Throwable ignored) {}
            }
        });
        t.setDaemon(true);
        t.start();
        return t;
    }
}
