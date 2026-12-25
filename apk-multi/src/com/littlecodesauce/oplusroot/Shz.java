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
    /** 当前活着的 binder：Shizuku 优先，其次 MonetSU 原生通道。 */
    private static android.os.IBinder liveBinder() {
        try {
            android.os.IBinder b = com.monetcarlos.monetsu.MonetSU.getBinder();
            if (b != null && b.pingBinder()) return b;
        } catch (Throwable ignored) {}
        try {
            android.os.IBinder b = Shizuku.getBinder();
            if (b != null && b.pingBinder()) return b;
        } catch (Throwable ignored) {}
        return null;
    }

    /** 走的是哪条通道：MonetSU 原生 / Shizuku。 */
    public static String channelName() {
        try { if (com.monetcarlos.monetsu.MonetSU.pingBinder()) return "MonetSU"; }
        catch (Throwable ignored) {}
        try { if (Shizuku.pingBinder()) return "Shizuku"; } catch (Throwable ignored) {}
        return "Shizuku";
    }

    public static boolean monetPing() {
        try { return com.monetcarlos.monetsu.MonetSU.pingBinder(); } catch (Throwable t) { return false; }
    }

    public static boolean pingOK() {
        try { return liveBinder() != null; } catch (Throwable t) { return false; }
    }

    public static boolean permGranted() {
        try {
            android.os.IBinder b = liveBinder();
            if (b == null) return false;
            IShizukuService s = IShizukuService.Stub.asInterface(b);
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
        try {
            java.lang.reflect.Field f = com.monetcarlos.monetsu.MonetSU.class.getDeclaredField("permissionGranted");
            f.setAccessible(true);
            f.setBoolean(null, granted);
        } catch (Throwable ignored) {}
    }
    public static boolean ready() { return (pingOK() && permGranted()) || WirelessAdb.isConnected(); }

    public static void requestPermission(int code) {
        try {
            if (com.monetcarlos.monetsu.MonetSU.pingBinder()) {
                com.monetcarlos.monetsu.MonetSU.requestPermission(code);
                return;
            }
        } catch (Throwable ignored) {}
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
        try {
            if (com.monetcarlos.monetsu.MonetSU.pingBinder()) {
                sb.append("monetsu ping = true\n");
                sb.append("monetsu ver  = ")
                  .append(com.monetcarlos.monetsu.MonetSU.getVersion()).append('\n');
                sb.append("monetsu perm = ")
                  .append(com.monetcarlos.monetsu.MonetSU.checkSelfPermission()
                          == PackageManager.PERMISSION_GRANTED ? "GRANTED" : "DENIED")
                  .append('\n');
            }
        } catch (Throwable t) {
            sb.append("monetsu err = ").append(t).append('\n');
        }
        return sb.toString();
    }

    /**
     * AndroidRuntime 需要的环境变量。提权链（ksud late-load → supervisor →
     * Sui 等 app_process 消费者）会继承我们传下去的 env；漏了这些变量 ART
     * 起不来，表现为“冷启动重新提权后 Sui 等模块失效”。
     * 见 https://github.com/XiaoTong6666/Sui/issues/168
     */
    private static final String[] ANDROID_ENV_KEYS = {
            "BOOTCLASSPATH", "DEX2OATBOOTCLASSPATH", "SYSTEMSERVERCLASSPATH",
            "STANDALONE_SYSTEMSERVER_JARS", "ANDROID_ART_ROOT",
            "ANDROID_I18N_ROOT", "ANDROID_TZDATA_ROOT", "ANDROID_ROOT",
            "ANDROID_DATA", "ANDROID_STORAGE", "ASEC_MOUNTPOINT",
            "EXTERNAL_STORAGE"
    };
    private static String[] androidEnvCache;

    private static synchronized String[] androidEnv() {
        if (androidEnvCache != null) return androidEnvCache;
        /* 直接读本进程（zygote fork 出来）自己的环境，不再起 shell 去
         * /proc 探测——那条路在个别机型/通道上会把 exec 卡死（3.54 之后
         * 有用户反馈点“一键提权”后整个 App 卡住、无输出）。 */
        java.util.List<String> list = new java.util.ArrayList<String>();
        for (String k : ANDROID_ENV_KEYS) {
            try {
                String v = System.getenv(k);
                if (v != null && v.length() > 0) list.add(k + "=" + v);
            } catch (Throwable ignored) {}
        }
        androidEnvCache = list.toArray(new String[0]);
        return androidEnvCache;
    }

    /** 把 AndroidRuntime 变量并进调用方给的 env（不覆盖调用方已有的键）。 */
    private static String[] withAndroidEnv(String[] env) {
        String[] extra = androidEnv();
        if (extra == null || extra.length == 0) return env;
        java.util.List<String> out = new java.util.ArrayList<String>();
        if (env != null) {
            for (String e : env) out.add(e);
        }
        for (String x : extra) {
            int eq = x.indexOf('=');
            if (eq <= 0) continue;
            String key = x.substring(0, eq + 1);
            boolean has = false;
            for (String e : out) {
                if (e.startsWith(key)) { has = true; break; }
            }
            if (!has) out.add(x);
        }
        return out.toArray(new String[0]);
    }

    /**
     * 普通 shell 命令的看门狗。无线 ADB 的连接断了以后 AdbClient 的 socket
     * 没有超时，一次 exec 会永久挂死；引擎类长任务早就改成后台启动 + 轮询，
     * 这里 30 秒足够任何一条普通命令结束。
     */
    private static final long EXEC_TIMEOUT_MS = 30000;

    public static String exec(final String[] argv, final String[] env, final String dir) {
        return execWithTimeout(argv, env, dir, EXEC_TIMEOUT_MS);
    }

    public static String execWithTimeout(final String[] argv, final String[] env,
                                         final String dir, final long timeoutMs) {
        final String[] holder = new String[1];
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    /* 两条通道都走“继承 shell 环境”：
                     * - 无线 ADB：adb shell 继承 adbd 的 env（本来就有 BOOTCLASSPATH 等）；
                     * - Shizuku/MonetSU：newProcess(env=null) 继承 Shizuku server（shell
                     *   身份）的 env。
                     * 我们自己要的变量只走命令行前缀，不再整体替换 env。
                     * 参考 Sui #168：不能用自建 envp 覆盖 AndroidRuntime 变量。 */
                    holder[0] = execRaw(argv, env, dir);
                } catch (Throwable th) {
                    holder[0] = "__ERR__" + th + "\n";
                }
            }
        }, "shz-exec");
        t.setDaemon(true);
        t.start();
        try { t.join(timeoutMs); } catch (InterruptedException ignored) {}
        if (t.isAlive())
            return "__ERR__timeout after " + (timeoutMs / 1000) + "s\n__EXIT__-1\n";
        return holder[0] == null ? "" : holder[0];
    }

    private static String shQuote(String s) {
        return "'" + s.replace("'", "'\\''") + "'";
    }

    /** 把我们的 env 变量拼成 K=V 前缀 + 命令（无线 ADB 与 Shizuku 通道共用同一套写法）。 */
    private static String envPrefixedCommand(String[] argv, String[] env, String dir) {
        StringBuilder sb = new StringBuilder();
        if (dir != null && !dir.isEmpty()) sb.append("cd ").append(shQuote(dir)).append(" && ");
        if (env != null) {
            for (String e : env) {
                int eq = e.indexOf('=');
                if (eq <= 0) continue;
                sb.append(e, 0, eq).append('=').append(shQuote(e.substring(eq + 1))).append(' ');
            }
        }
        for (int i = 0; i < argv.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(shQuote(argv[i]));
        }
        return sb.toString();
    }

    private static String execRaw(String[] argv, String[] env, String dir) {
        if (WirelessAdb.isConnected()) return WirelessAdb.exec(argv, env, dir);
        final StringBuilder sb = new StringBuilder();
        try {
            IShizukuService svc = IShizukuService.Stub.asInterface(liveBinder());
            String[] realArgv = argv;
            if (env != null && env.length > 0) {
                realArgv = new String[]{"/system/bin/sh", "-c",
                        envPrefixedCommand(argv, env, dir)};
            }
            /* env 传 null：子进程继承 Shizuku server 的 shell 环境，里面本就有
             * BOOTCLASSPATH / DEX2OATBOOTCLASSPATH / ANDROID_ROOT 等 12 个变量。 */
            final IRemoteProcess rp = svc.newProcess(realArgv, null, dir);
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
