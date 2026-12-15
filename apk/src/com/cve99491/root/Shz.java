package com.cve99491.root;

import android.content.pm.PackageManager;
import android.os.ParcelFileDescriptor;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import moe.shizuku.server.IRemoteProcess;
import moe.shizuku.server.IShizukuService;
import rikka.shizuku.Shizuku;

public final class Shz {

    public static boolean pingOK() {
        try { return Shizuku.pingBinder(); } catch (Throwable t) { return false; }
    }

    public static boolean permGranted() {
        try {
            return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) { return false; }
    }

    public static boolean ready() { return pingOK() && permGranted(); }

    public static void requestPermission(int code) {
        try { Shizuku.requestPermission(code); } catch (Throwable ignored) {}
    }

    public static String status() {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("pingBinder = ").append(Shizuku.pingBinder()).append("\n");
            if (Shizuku.pingBinder()) {
                sb.append("version    = ").append(Shizuku.getVersion()).append("\n");
                boolean g = Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
                sb.append("permission = ").append(g ? "GRANTED" : "DENIED").append("\n");
                try {
                    IShizukuService s = IShizukuService.Stub.asInterface(Shizuku.getBinder());
                    sb.append("server uid = ").append(s.getUid()).append("\n");
                    sb.append("server ctx = ").append(s.getSELinuxContext()).append("\n");
                } catch (Throwable t) {
                    sb.append("svc err    = ").append(t).append("\n");
                }
            }
        } catch (Throwable t) {
            sb.append("err = ").append(t).append("\n");
        }
        return sb.toString();
    }

    public static String exec(String cmd) {
        StringBuilder sb = new StringBuilder();
        try {
            IShizukuService svc = IShizukuService.Stub.asInterface(Shizuku.getBinder());
            String[] argv = {"/system/bin/sh", "-c", cmd};
            String[] env = {"PATH=/sbin:/system/sbin:/system/bin:/system/xbin"};
            IRemoteProcess rp = svc.newProcess(argv, env, null);
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    new ParcelFileDescriptor.AutoCloseInputStream(rp.getInputStream())));
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append("\n");
            BufferedReader er = new BufferedReader(new InputStreamReader(
                    new ParcelFileDescriptor.AutoCloseInputStream(rp.getErrorStream())));
            while ((line = er.readLine()) != null) sb.append(line).append("\n");
            sb.append("__EXIT__").append(rp.waitFor()).append("\n");
        } catch (Throwable t) {
            sb.append("__ERR__").append(t).append("\n");
        }
        return sb.toString();
    }
}