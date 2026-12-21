package com.littlecodesauce.oplusroot;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ContentValues;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Polished multi-model Shizuku front-end.  The actual exploit engines are the
 * unmodified Shark-en runners matched by exact uname -r.
 */
public class MainActivity extends Activity {
    private static final int REQ = 1001;
    private static final String[] UPDATE_URLS = {
            /* Ordered by measured reachability, not by preference:
             * raw/ghfast/ghproxy routinely time out here, the two proxies below
             * answer within a few seconds. */
            "https://gh.dpik.top/https://raw.githubusercontent.com/touchscale/Oplus-Multi-Root/main/update.json",
            "https://gh-proxy.com/https://raw.githubusercontent.com/touchscale/Oplus-Multi-Root/main/update.json",
            "https://raw.githubusercontent.com/touchscale/Oplus-Multi-Root/main/update.json",
            "https://ghproxy.net/https://raw.githubusercontent.com/touchscale/Oplus-Multi-Root/main/update.json",
            "https://ghfast.top/https://raw.githubusercontent.com/touchscale/Oplus-Multi-Root/main/update.json"
    };

    /* Lanzou folder share used as the primary APK download source. The file
     * matching update.json's versionName is resolved on demand; the existing
     * GitHub/jsDelivr mirrors stay as fallback. */
    private static final String LANZOU_FOLDER_DEFAULT =
            "https://wwavo.lanzouq.com/b00g4qq8eb";
    private static final String LANZOU_UA =
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 "
            + "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

    /* name passed to Shark, package name, display label */
    private static final String[][] MANAGERS = {
            {"kernelsu", "me.weishu.kernelsu", "KernelSU"},
            {"next", "com.rifsxd.ksunext", "KernelSU Next"},
            {"bakasu", "com.resukisu.resukisu", "BakaSU"},
            {"sukisu", "com.sukisu.ultra", "SukiSU Ultra"},
            {"yukisu", "org.rouyashiki.yukisu", "YukiSU"},
            {"nova", "com.sukisu.nova", "SukiSU Nova"},
            {"finasu", "me.yuki.fina", "FinaSU"},
            {"milksu", "io.milksu.manager", "MilkSU"}
    };

    /* Colors */
    private static final int BG0 = 0xFF06111C;
    private static final int BG1 = 0xFF0B1C2D;
    private static final int CARD = 0xEE0F2031;
    private static final int CARD_STROKE = 0xFF1E3A52;
    private static final String REPO_URL = "https://github.com/touchscale/Oplus-Multi-Root";
    private static final String AUTHOR_URL = "https://www.coolapk.com/u/17782616";
    private static final String QQ_GROUP_URL = "https://qun.qq.com/universal-share/share?ac=1&authKey=5zqzvzMIhafGRZCdtEY0BrIq33Cf%2BlLeY%2F6BmEGjITuFpRCdB3niWi2jT9K32QbD&busi_data=eyJncm91cENvZGUiOiI3MTMxMDQwMjYiLCJ0b2tlbiI6InNtd0o0RVQ0MDZBSHhoSldWNjkrVWhYL3dpVkN5Y1dpaVNqOS9qc3k4bDgycllVeEtUZmJrN0M2VEJ4aDZSQ0kiLCJ1aW4iOiI4NjM1MTY5NTgifQ%3D%3D&data=qt1QIrcvr7dyw3wLJ5X0qxQuV_t0LQtFM1WIekHhmM6LIDxucYRoBVAZdKQ44Huj2Lp3Zorh_vYZ4sv62rAJGw&svctype=4&tempid=h5_group_info";
    private static final int TEXT = 0xFFEAF4FF;
    private static final int MUTED = 0xFF8FA9BF;
    private static final int ACCENT = 0xFF5EEAD4;
    private static final int BLUE = 0xFF60A5FA;
    private static final int ACTIVE_MUTED = 0xFF8FA9BF;

    /* release, runner library, runner argument, payload command (optional) */
    private static final String[][] MAP = {
            // OPPO Reno PCAM00 Android 11 (4.9.227-perf+) experimental GhostLock
            {"4.9.227-perf+", "libghostlock49.so", "--load-prebuilt-profile", ""},
            // 6.1.157 - OnePlus 12 / Ace5 / 13R family
            {"6.1.157-android14-11-o-g3d5d51510424", "libk61157.so", "ksu", "yes"},
            {"6.1.157-android14-11-o-ge6e1b4945763", "libk61157.so", "ksu", "yes"},
            {"6.1.157-android14-11-o-g7cdd565ce1ed", "libkace5.so", "ksu", "yes"},
            {"6.1.157-android14-11-o-gaf313efe1149", "libkace5.so", "ksu", "yes"},
            // OnePlus Ace 3 Pro / Ace 3V ColorOS 17.0.1.200 (98260 Timer only)
            {"6.1.157-android14-11-o-gfa18a61ca1b1", "libtimer98260.so", "timer", ""},
            // OnePlus Ace 5 (PKG110) ColorOS 17.0.1.200
            {"6.1.157-android14-11-o-gdc612721d560", "libtimer98260.so", "timer", ""},
            // OnePlus Ace 5 竞速版 16.0.5.701
            {"6.1.134-android14-11-o-ge00e8c16c614", "libtimer98260.so", "timer", ""},
            {"6.1.57-android14-11-o-gc85bab029513", "libtimer98260.so", "timer", ""},
            // realme GT5 Pro ColorOS 17.0.0.120 (98260 Timer only)
            {"6.1.157-android14-11-o-gdb34703cc893", "libtimer98260.so", "timer", ""},
            // OnePlus Ace5 Race 17.0.x.101 (6.1.157 ga05da223fb30)
            {"6.1.157-android14-11-o-ga05da223fb30", "libtimer98260.so", "timer", ""},
            // vivo Y500 6.1.145 (g02f12e7bde97)
            {"6.1.145-android14-11-g02f12e7bde97", "libtimer98260.so", "timer", ""},
            {"6.1.157-android14-11-o-gb97151f644be", "libtimer98260.so", "timer", ""},
            // OPPO Find X8s+ PLB110 15.0.1.605 / OnePlus 13 15.0.0.851 (6.6.66 g4dc61d72e02f)
            {"6.6.66-android15-8-g4dc61d72e02f-abogki415959920-4k", "libtimer98260.so", "timer", ""},
            // 6.6.118 - OnePlus 13 / Ace6 / Find X8 Ultra / Realme GT8 / K13 ...
            {"6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k", "libk66118.so", "run", ""},
            {"6.6.118-android15-8-gb1422e39c313-abogki552867473-4k", "libk66118.so", "run", ""},
            {"6.6.118-android15-8-g9bc34d5b0c79-abogki537459655-4k", "libk66118.so", "run", ""},
            // OnePlus 13T ColorOS 17.0.2.300
            {"6.6.118-android15-8-ge10635625ae9-abogki577807702-4k", "libk66118_13t.so", "run", ""},
            // OnePlus 13 / OnePlus Ace 6 16.0.10.500–501 (6.6.118 g93e223c276e7)
            {"6.6.118-android15-8-g93e223c276e7-abogki500782043-4k", "libk66118.so", "run", ""},
            // realme GT7 Pro 15.0.0.510 (6.6.30 g013ec21bba94)
            {"6.6.30-android15-8-g013ec21bba94-abogki383916444-4k", "libk66118.so", "run", ""},
            {"6.6.118-android15-8-gec30016c2cfd-abogki573470180-4k", "libk66118.so", "run", ""},
            // 6.12.38 - Ace6T / Realme Neo8
            {"6.12.38-android16-5-g844001fb8721-ab14552068-4k", "libk61238.so", "run", ""},
            // 6.12.58 - OnePlus 15 / Pad3 Pro / Find X9 JP / Pad Mini / Ace6 Ultimate 16.0.10.500
            {"6.12.58-android16-6-g925a103d123c-ab15898589-4k", "libk61258.so", "run", ""},
            {"6.12.58-android16-6-g7704a1ae279b-ab15213644-4k", "libk61258.so", "run", ""},
            // 6.12.69 - OnePlus 15/15T/Ace6T/Ace6 Ultra/Ace7, Find X9 series, RMX5200 ...
            {"6.6.118-android15-8-gcfe96e1b603c-ab16683816-4k", "libk66118.so", "run", ""},
            {"6.12.69-android16-6-g242e1a07f878-ab15865446-4k", "libk61269.so", "run", ""},
            {"6.12.69-android16-6-g5fd39602326e-ab16372235-4k", "libk61269.so", "run", ""},
            // OPPO K13 Turbo 16.0.3.501 (6.6.89 ge6068c2aa11d)
            {"6.6.89-android15-8-ge6068c2aa11d-abogki454747580-4k", "libk66118.so", "run", ""},
            // OnePlus 13T 16.0.3.501 (6.6.89 gf4dc45704e54)
            {"6.6.89-android15-8-gf4dc45704e54-abogki446052083-4k", "libk66118.so", "run", ""},
            // OnePlus 13T 16.0.5.701 / 7.200 / 8.300 (6.6.89 g7e1f3c083cc6)
            {"6.6.89-android15-8-g7e1f3c083cc6-abogki467167594-4k", "libk66118.so", "run", ""},
            // OPPO Find X8 / X8 Pro 17.0.2.300/301 (6.6.118 g443a198f58bf)
            {"6.6.118-android15-8-g443a198f58bf-ab16467009-4k", "libk66118.so", "run", ""},
            // OPPO Find X6 Pro / OnePlus 11 17.0.1.200 (5.15.197 g5db9a745ae6b)
            {"5.15.197-android13-8-o-01222-g5db9a745ae6b", "libk66118.so", "run", ""},
            // OPPO Find X6 17.0.1.200 (5.15.197 ge6333e77a9d9)
            {"5.15.197-android13-8-o-ge6333e77a9d9", "libk66118.so", "run", ""},
            {"5.15.197-android13-8-o-01215-gebb3f44fc108", "libtimer98260.so", "timer", ""},
            // realme GT5 150W 16.0.5.1300
            {"5.15.197-android13-8-o-01214-gbee5b6ef6244", "libtimer98260.so", "timer", ""},
            {"6.12.69-android16-6-gb1d12d482d76-ab16966461-4k", "libcph2841.so", "run", ""},
            // realme GT8 Pro 16.0.10.501 (6.12.23 gb2a876903b49)
            {"6.12.23-android16-5-gb2a876903b49-ab14541642-4k", "libk61238.so", "run", ""},
            // OnePlus 15 16.0.5.701 (6.12.23 g188c695beb6d)
            {"6.12.23-android16-5-g188c695beb6d-ab14367805-4k", "libk61238.so", "run", ""},
            // 6.18.21 - OnePlus 16 / Find X10 Pro Max
            {"6.18.21-android17-5-gf957accaf563-ab15926176-4k", "libk61821.so", "run", ""},
            {"6.18.21-android17-5-g7fcbffcad3e1-ab16353812-4k", "libk61821.so", "run", ""},
            {"6.18.21-android17-5-g5489049a8442-ab16881216-4k", "libk61821r.so", "--mode=real_cred", ""},
            {"6.18.21-android17-5-o-g2e4dc058def9-4k", "libk99491real.so", "--mode=real_cred", ""},
            {"6.18.21-android17-5-o-g22682f37bda8-4k", "libk99491real.so", "--mode=real_cred", ""},
            // realme V70 17.0.1.100
            {"6.18.21-android17-5-o-gc3fe2bc1b709-4k", "libtimer98260.so", "timer", ""},
    };

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final StringBuilder log = new StringBuilder();

    private TextView logView, kernelText, engineText;
    private ScrollView logScroll;
    private View homePage, aboutPage, disclaimerPage, usagePage;
    private FrameLayout pageHost;
    private LinearLayout tabHome, tabAbout, tabBar;
    private ProgressBar busy;
    private TextView statusChip, shizukuChip, managerChip;
    private Button runBtn, checkBtn, permBtn;
    private boolean running;

    private String release = "?";
    private String[] match;
    private List<Option> options = new ArrayList<Option>();
    private int selectedOption = 0;
    private LinearLayout exploitRow;
    private TextView exploitHint;
    private TextView deviceText;
    private CheckBox sameBoot;
    private TextView updateBtn;
    private TextView managerSelector;
    private boolean updating;
    private boolean updateChecking;
    private boolean permissionPolling;
    private boolean logAutoScroll = true;
    private SharedPreferences prefs;
    private boolean managerManual;
    private int managerIndex;
    private String managerName = "kernelsu";
    private String managerPkg = "me.weishu.kernelsu";
    private String managerLabel = "KernelSU";

    private final rikka.shizuku.Shizuku.OnRequestPermissionResultListener permListener =
            new rikka.shizuku.Shizuku.OnRequestPermissionResultListener() {
                @Override public void onRequestPermissionResult(int requestCode, int grantResult) {
                    append("授权结果: " + requestCode + " -> " + grantResult);
                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        Shz.setPermissionGranted(true);
                        append("[+] Shizuku 授权已通过，正在刷新状态。");
                    }
                    refreshShizuku(false);
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        styleWindow();
        release = readRelease();
        match = findRelease(release);
        options = buildOptions(match);
        prefs = getSharedPreferences("oplus_root", MODE_PRIVATE);
        WirelessAdb.init(this);
        cleanupOldUpdateApks(this, false);
        scheduleUpdateCleanup(this);
        try {
            registerReceiver(wadbStateReceiver, new IntentFilter(
                    WirelessDebugService.ACTION_STATE), Context.RECEIVER_NOT_EXPORTED);
        } catch (Throwable ignored) {}
        managerManual = prefs.getBoolean("manager_manual", false);
        managerIndex = prefs.getInt("manager_index", 0);
        if (managerIndex < 0 || managerIndex >= MANAGERS.length) managerIndex = 0;
        applyManager(managerIndex);

        selectedOption = 0;
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).available) { selectedOption = i; break; }
        }

        boolean switched = false;
        String lastBoot = prefs.getString("last_boot", "");
        String lastResult = prefs.getString("last_result", "");
        String lastId = prefs.getString("last_exploit", "");
        String nowBoot = readBootId();
        boolean keepCphOnPmb110 = lastId.equals("cve99491-gb1d")
                && (Build.MODEL.contains("PMB110") || Build.MODEL.contains("OP64D7L1"));
        if (!nowBoot.isEmpty() && !nowBoot.equals(lastBoot)
                && ("fail".equals(lastResult) || "started".equals(lastResult))
                && options.size() > 1 && !keepCphOnPmb110) {
            for (int i = 0; i < options.size(); i++) {
                if (options.get(i).available && !options.get(i).id.equals(lastId)) {
                    selectedOption = i;
                    switched = true;
                    break;
                }
            }
        }
        homePage = buildUi();
        setContentView(buildRoot());

        try {
            rikka.shizuku.Shizuku.addRequestPermissionResultListener(permListener);
        } catch (Throwable ignored) {}

        restoreLog();
        try {
            PackageInfo startupPi = getPackageManager()
                    .getPackageInfo(getPackageName(), 0);
            append("[app] " + startupPi.versionName + " (" + startupPi.versionCode + ")");
        } catch (Throwable ignored) {}
        append("[os] Android " + Build.VERSION.RELEASE + " (sdk " + Build.VERSION.SDK_INT
                + ") / " + sysProp("ro.build.version.oplusrom", "unknown")
                + " / " + Build.DISPLAY + " / " + deviceName());
        append("等待操作。请先检查 Shizuku 并授权。");
        if (switched) {
            append("上次漏洞 " + lastId + " 未成功或导致重启；检测到新开机，已默认切换到 "
                    + options.get(selectedOption).title + "。");
        } else if (!nowBoot.isEmpty() && nowBoot.equals(lastBoot)
                && ("fail".equals(lastResult) || "started".equals(lastResult))) {
            append("[!] 本次开机已经尝试过提权。请先重启手机；同一开机重复执行会显著增加黄屏/panic 风险。");
        }
        refreshShizuku(false);
        checkForUpdates(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cleanupOldUpdateApks(this, false);
        if (shizukuChip != null && !running) refreshShizuku(false);
    }

    @Override
    protected void onDestroy() {
        try {
            rikka.shizuku.Shizuku.removeRequestPermissionResultListener(permListener);
        } catch (Throwable ignored) {}
        try { unregisterReceiver(wadbStateReceiver); } catch (Throwable ignored) {}
        super.onDestroy();
    }

    private final BroadcastReceiver wadbStateReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            append("[+] 无线 ADB 已连接，状态已更新。");
            refreshShizuku(false);
        }
    };

    private void styleWindow() {
        Window w = getWindow();
        w.setStatusBarColor(BG0);
        w.setNavigationBarColor(BG0);
        if (Build.VERSION.SDK_INT >= 29) {
            w.setStatusBarContrastEnforced(false);
            w.setNavigationBarContrastEnforced(false);
        }
        w.getDecorView().setSystemUiVisibility(0);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int sp(float v) {
        return (int) (v * getResources().getDisplayMetrics().scaledDensity + 0.5f);
    }

    private GradientDrawable rounded(int fill, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp((int) radiusDp));
        return d;
    }

    private GradientDrawable roundedStroke(int fill, float radiusDp, int stroke) {
        GradientDrawable d = rounded(fill, radiusDp);
        d.setStroke(dp(1), stroke);
        return d;
    }

    private GradientDrawable gradient(float radiusDp, int c1, int c2) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        d.setCornerRadius(dp((int) radiusDp));
        return d;
    }

    private Drawable ripple(Drawable content, int color) {
        return new RippleDrawable(ColorStateList.valueOf(color), content, null);
    }

    /** Status bar / navigation bar heights, so content never sits under them. */
    private int[] systemBars() {
        int[] out = new int[2];
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsets ins = getWindow().getDecorView().getRootWindowInsets();
                if (ins != null) {
                    android.graphics.Insets bars = ins.getInsets(
                            android.view.WindowInsets.Type.systemBars());
                    out[0] = bars.top;
                    out[1] = bars.bottom;
                }
            }
        } catch (Throwable ignored) {}
        if (out[0] == 0) {
            int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (id > 0) out[0] = getResources().getDimensionPixelSize(id);
        }
        if (out[1] == 0) {
            int id = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (id > 0) out[1] = getResources().getDimensionPixelSize(id);
        }
        if (out[0] == 0) out[0] = (int) (24 * dm.density);
        return out;
    }

    private TextView label(String text, float sizeSp, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sizeSp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        return t;
    }

    private View buildUi() {
        ScrollView root = new ScrollView(this);
        root.setFillViewport(true);
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{BG0, BG1, 0xFF081521}));
        root.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(20) + systemBars()[0], dp(18),
                dp(104) + systemBars()[1]);
        root.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        /* ---------- header ---------- */
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        BadgeView badge = new BadgeView(this);
        header.addView(badge, new LinearLayout.LayoutParams(dp(54), dp(54)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(14);
        titleBox.setLayoutParams(tlp);
        TextView title = label("Oplus Root", 24f, TEXT);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        titleBox.addView(title);
        TextView sub = label("CVE-2026-98260 / 99491  ·  KernelSU / 分支管理器", 11.5f, MUTED);
        sub.setLetterSpacing(0.04f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        titleBox.addView(sub, slp);
        header.addView(titleBox);

        updateBtn = label("检查更新", 10.5f, ACCENT);
        updateBtn.setGravity(Gravity.CENTER);
        updateBtn.setPadding(dp(10), dp(7), dp(10), dp(7));
        updateBtn.setBackground(roundedStroke(0xFF123347, 100, 0xFF1E5A6B));
        updateBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { checkForUpdates(false); }
        });
        LinearLayout.LayoutParams ublp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ublp.leftMargin = dp(8);
        header.addView(updateBtn, ublp);
        content.addView(header);

        /* ---------- status card ---------- */
        LinearLayout statusCard = card();
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        scLp.topMargin = dp(18);
        content.addView(statusCard, scLp);

        LinearLayout statusTop = new LinearLayout(this);
        statusTop.setOrientation(LinearLayout.HORIZONTAL);
        statusTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView section = label("运行状态", 11f, MUTED);
        section.setLetterSpacing(0.12f);
        statusTop.addView(section, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        statusChip = chip();
        setChip(statusChip, "待检查", CHIP_BLUE);
        statusTop.addView(statusChip);
        statusCard.addView(statusTop);

        TextView kernelLabel = label("当前内核", 10.5f, 0xFF6F8AA3);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        klp.topMargin = dp(14);
        statusCard.addView(kernelLabel, klp);

        kernelText = label(release, 11.5f, 0xFFD7E8F7);
        kernelText.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
        kernelText.setLineSpacing(dp(2), 1f);
        kernelText.setTextIsSelectable(true);
        LinearLayout.LayoutParams ktlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ktlp.topMargin = dp(4);
        statusCard.addView(kernelText, ktlp);

        engineText = label("", 11.5f, MUTED);
        LinearLayout.LayoutParams etlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        etlp.topMargin = dp(8);
        statusCard.addView(engineText, etlp);
        refreshEngineText();

        deviceText = label(Build.MANUFACTURER + " " + Build.MODEL + "  ·  "
                + Build.DEVICE + "  ·  " + Build.PRODUCT, 10.5f, 0xFF6F8AA3);
        LinearLayout.LayoutParams dtlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dtlp.topMargin = dp(5);
        statusCard.addView(deviceText, dtlp);

        View divider = new View(this);
        divider.setBackgroundColor(0x1AFFFFFF);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dlp.topMargin = dp(14);
        dlp.bottomMargin = dp(12);
        statusCard.addView(divider, dlp);

        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        shizukuChip = chip();
        shizukuChip.setText("Shizuku 待检查");
        setChip(shizukuChip, "Shizuku 待检查", CHIP_GRAY);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        chips.addView(shizukuChip, clp);
        managerChip = chip();
        setChip(managerChip, "管理器待检查", CHIP_GRAY);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        mlp.leftMargin = dp(8);
        chips.addView(managerChip, mlp);
        statusCard.addView(chips);

        managerSelector = label("", 10.5f, BLUE);
        managerSelector.setGravity(Gravity.CENTER_VERTICAL);
        managerSelector.setPadding(dp(12), dp(8), dp(12), dp(8));
        managerSelector.setBackground(roundedStroke(0xFF123347, 100, 0xFF1E5A6B));
        managerSelector.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showManagerDialog(); }
        });
        LinearLayout.LayoutParams mslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mslp.topMargin = dp(10);
        statusCard.addView(managerSelector, mslp);
        updateManagerUi();

        /* ---------- actions ---------- */
        LinearLayout actionCard = card();
        LinearLayout.LayoutParams aclp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        aclp.topMargin = dp(14);
        content.addView(actionCard, aclp);

        TextView actionTitle = label("提权操作", 11f, MUTED);
        actionTitle.setLetterSpacing(0.12f);
        actionCard.addView(actionTitle);

        TextView exploitLabel = label("内核漏洞", 11f, MUTED);
        exploitLabel.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams ellp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ellp.topMargin = dp(14);
        actionCard.addView(exploitLabel, ellp);

        exploitRow = new LinearLayout(this);
        exploitRow.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams erlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        erlp.topMargin = dp(8);
        actionCard.addView(exploitRow, erlp);

        exploitHint = label("", 10.5f, 0xFF7F9CB4);
        LinearLayout.LayoutParams ehlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ehlp.topMargin = dp(8);
        actionCard.addView(exploitHint, ehlp);
        refreshExploitUi();

        LinearLayout secondaryRow = new LinearLayout(this);
        secondaryRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        srlp.topMargin = dp(12);
        actionCard.addView(secondaryRow, srlp);

        checkBtn = pillButton("检查状态", false);
        checkBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { refreshShizuku(true); }
        });
        LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        cblp.rightMargin = dp(6);
        secondaryRow.addView(checkBtn, cblp);

        permBtn = pillButton("请求授权", false);
        permBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { requestPermission(); }
        });
        LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        pblp.leftMargin = dp(6);
        secondaryRow.addView(permBtn, pblp);

        Button wadbBtn = pillButton("无线调试", false);
        wadbBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startWirelessDebugFlow(); }
        });
        wadbBtn.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View v) {
                showWirelessDialog();
                return true;
            }
        });
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
        wlp.topMargin = dp(8);
        actionCard.addView(wadbBtn, wlp);

        runBtn = pillButton("一键提权", true);
        runBtn.setTextSize(16f);
        runBtn.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        runBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startRun(); }
        });
        LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54));
        rblp.topMargin = dp(12);
        actionCard.addView(runBtn, rblp);

        TextView hint = label("需要 Root 管理器与 Shizuku / 无线 ADB 授权；建议冷启动后只执行一次。", 10.5f, 0xFF6F8AA3);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(10);
        actionCard.addView(hint, hlp);

        sameBoot = new CheckBox(this);
        sameBoot.setText("允许同一开机重复执行（高风险）");
        sameBoot.setTextSize(10.5f);
        sameBoot.setTextColor(MUTED);
        sameBoot.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{ACCENT, 0xFF5F7C95}));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sblp.topMargin = dp(8);
        actionCard.addView(sameBoot, sblp);

        /* ---------- log ---------- */
        LinearLayout logCard = card();
        LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lclp.topMargin = dp(14);
        content.addView(logCard, lclp);

        LinearLayout logHead = new LinearLayout(this);
        logHead.setOrientation(LinearLayout.HORIZONTAL);
        logHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView logTitle = label("运行日志", 11f, MUTED);
        logTitle.setLetterSpacing(0.12f);
        logHead.addView(logTitle, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        busy = new ProgressBar(this, null, android.R.attr.progressBarStyleSmall);
        busy.setIndeterminateTintList(ColorStateList.valueOf(ACCENT));
        busy.setVisibility(View.GONE);
        logHead.addView(busy, new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView export = label("导出日志", 11f, 0xFF93C5FD);
        export.setPadding(dp(10), dp(4), dp(8), dp(4));
        export.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { exportRunLogs(); }
        });
        logHead.addView(export);
        TextView clear = label("清空", 11f, ACCENT);
        clear.setPadding(dp(10), dp(4), 0, dp(4));
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                log.setLength(0);
                try { new File(getFilesDir(), "last-run.log").delete(); } catch (Throwable ignored) {}
                append("日志已清空。");
            }
        });
        logHead.addView(clear);
        logCard.addView(logHead);

        logScroll = new ScrollView(this);
        logScroll.setBackground(roundedStroke(0xFF08131F, 12, 0xFF172C3F));
        logScroll.setPadding(dp(12), dp(10), dp(12), dp(10));
        logScroll.setVerticalScrollBarEnabled(true);
        logScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        /* The console lives inside the page ScrollView; without this the outer
         * container steals the gesture and the log can never be scrolled. */
        logScroll.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        /* Reading history: stop yanking the view back to the end. */
                        logAutoScroll = false;
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                        View child = ((ScrollView) v).getChildAt(0);
                        int max = child == null ? 0 : Math.max(0, child.getHeight() - v.getHeight());
                        if (v.getScrollY() >= max - dp(16)) logAutoScroll = true;
                        break;
                }
                return false;
            }
        });
        logView = new TextView(this);
        logView.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
        logView.setTextSize(10.5f);
        logView.setTextColor(0xFFB9D5E8);
        logView.setLineSpacing(dp(2), 1f);
        logView.setText("等待操作…");
        logScroll.addView(logView);
        LinearLayout.LayoutParams lglp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(230));
        lglp.topMargin = dp(10);
        logCard.addView(logScroll, lglp);

        TextView footer = label("仅用于自有设备 · 临时 root，重启后失效", 10f, 0xFF5F7C95);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        content.addView(footer, flp);

        return root;
    }

    /* ---------------- bottom tab bar + about page ---------------- */

    /* 底部导航：按 COUI 17 FloatingNavigationBar 规范（56dp 悬浮胶囊、
     * 24dp 图标 + 10dp 标签、项目 48dp 高 / 最大 70dp 宽 / 间距 8dp、
     * 胶囊内边距 12dp、胶囊外最小边距 16dp），配色沿用本 App 主题。 */
    private View buildRoot() {
        FrameLayout root = new FrameLayout(this);
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{BG0, BG1, 0xFF081521}));
        pageHost = new FrameLayout(this);
        root.addView(pageHost, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        View scrim = new View(this);
        scrim.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0xF2081521, 0x00081521}));
        FrameLayout.LayoutParams scLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(118), Gravity.BOTTOM);
        root.addView(scrim, scLp);

        tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setGravity(Gravity.CENTER_VERTICAL);
        tabBar.setBackground(roundedStroke(0xF20C1F30, 28, 0xFF1E3A52));
        tabBar.setPadding(dp(12), 0, dp(12), 0);
        tabHome = buildTabItem("提权", 0);
        tabAbout = buildTabItem("关于", 1);
        tabBar.addView(tabHome, new LinearLayout.LayoutParams(dp(70), dp(48)));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(dp(70), dp(48));
        alp.leftMargin = dp(8);
        tabBar.addView(tabAbout, alp);

        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, dp(56),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        blp.bottomMargin = dp(16) + systemBars()[1];
        root.addView(tabBar, blp);
        selectTab(0);
        return root;
    }

    private LinearLayout buildTabItem(final String text, final int kind) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
        TabIconView icon = new TabIconView(this, kind);
        item.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView lbl = label(text, 10f, MUTED);
        lbl.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, dp(10));
        lbl.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        item.addView(lbl, lp);
        item.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { selectTab(kind); }
        });
        return item;
    }

    private void styleTab(LinearLayout item, boolean on) {
        if (item == null) return;
        /* 选中态只变颜色（参考图），不再画胶囊底。 */
        for (int i = 0; i < item.getChildCount(); i++) {
            View c = item.getChildAt(i);
            if (c instanceof TabIconView) ((TabIconView) c).setTint(on ? ACCENT : MUTED);
            else if (c instanceof TextView) ((TextView) c).setTextColor(on ? ACCENT : MUTED);
        }
    }

    private void selectTab(int idx) {
        if (pageHost == null) return;
        if (idx == 1 && aboutPage == null) aboutPage = buildAbout();
        pageHost.removeAllViews();
        View v = idx == 0 ? homePage : aboutPage;
        pageHost.addView(v, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        styleTab(tabHome, idx == 0);
        styleTab(tabAbout, idx == 1);
    }

    private void openDisclaimer() {
        if (pageHost == null) return;
        if (disclaimerPage == null) disclaimerPage = buildDisclaimer();
        pageHost.removeAllViews();
        pageHost.addView(disclaimerPage, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    private View buildDisclaimer() {
        ScrollView root = new ScrollView(this);
        root.setFillViewport(true);
        root.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{BG0, BG1, 0xFF081521}));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(22) + systemBars()[0], dp(18), dp(104));
        root.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = label("\u2190", 21f, TEXT);
        back.setPadding(dp(2), dp(2), dp(10), dp(2));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { selectTab(1); }
        });
        head.addView(back);
        TextView dtitle = label("免责声明", 20f, TEXT);
        dtitle.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        head.addView(dtitle);
        content.addView(head);

        LinearLayout c1 = new LinearLayout(this);
        c1.setOrientation(LinearLayout.VERTICAL);
        c1.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        c1.setPadding(dp(16), dp(16), dp(16), dp(16));
        c1.setElevation(dp(1));
        LinearLayout.LayoutParams c1lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        c1lp.topMargin = dp(16);
        content.addView(c1, c1lp);

        TextView p1 = label("仅限自有设备的安全研究，禁止用于他人设备或任何商业用途", 13f, TEXT);
        p1.setLineSpacing(dp(3), 1f);
        c1.addView(p1);
        TextView p2 = label("该流程直接读写内核内存，可能触发 kernel panic、丢失未保存数据、重启后无法开机。请先备份，并确认你能承担设备被重启或变砖的后果。因使用本工具造成的一切后果由使用者自行承担", 13f, TEXT);
        p2.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams p2lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p2lp.topMargin = dp(14);
        c1.addView(p2, p2lp);

        LinearLayout c2 = new LinearLayout(this);
        c2.setOrientation(LinearLayout.VERTICAL);
        c2.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        c2.setPadding(dp(16), dp(16), dp(16), dp(16));
        c2.setElevation(dp(1));
        LinearLayout.LayoutParams c2lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        c2lp.topMargin = dp(16);
        content.addView(c2, c2lp);

        TextView sh = label("软件声明", 15f, TEXT);
        sh.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        c2.addView(sh);
        TextView free = label("本软件完全免费", 13f, TEXT);
        free.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams frlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        frlp.topMargin = dp(12);
        c2.addView(free, frlp);
        TextView p3 = label("禁止用于任何违法违规用途 —— 包括但不限于：未经同意操作他人设备、绕过他人设备的访问控制、破解或篡改第三方服务、批量控制设备刷量、欺诈或其他不当获利。所操作的设备必须归你所有，或已得到所有者明确授权", 13f, TEXT);
        p3.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams p3lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p3lp.topMargin = dp(12);
        c2.addView(p3, p3lp);

        return root;
    }

    private void openUsage() {
        if (pageHost == null) return;
        if (usagePage == null) usagePage = buildUsage();
        pageHost.removeAllViews();
        pageHost.addView(usagePage, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    private View buildUsage() {
        ScrollView root = new ScrollView(this);
        root.setFillViewport(true);
        root.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{BG0, BG1, 0xFF081521}));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(22) + systemBars()[0], dp(18), dp(104));
        root.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = label("\u2190", 21f, TEXT);
        back.setPadding(dp(2), dp(2), dp(10), dp(2));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { selectTab(1); }
        });
        head.addView(back);
        TextView utitle = label("使用方法", 20f, TEXT);
        utitle.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        head.addView(utitle);
        content.addView(head);

        /* 卡片 1：内置无线调试 */
        LinearLayout c1 = new LinearLayout(this);
        c1.setOrientation(LinearLayout.VERTICAL);
        c1.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        c1.setPadding(dp(16), dp(16), dp(16), dp(16));
        c1.setElevation(dp(1));
        LinearLayout.LayoutParams c1lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        c1lp.topMargin = dp(16);
        content.addView(c1, c1lp);

        c1.addView(label("内置无线调试", 15f, TEXT));

        String[] steps = new String[]{
                "① 打开「无线调试」：点应用里的「无线调试」按钮（首次会申请通知 / 附近设备权限），随后自动跳到开发者选项，并在通知栏挂一条「等待配对码」的通知",
                "② 配对：在开发者选项里打开「无线调试」，点「使用配对码配对设备」；在下拉通知里直接回复弹窗显示的 6 位配对码（点通知上的「输入配对码」）。端口由应用通过 mDNS 自己找，不用手填",
                "③ 连接：通知变成「配对成功 / 正在连接」，状态芯片显示「无线 ADB 已连接」后，回主界面点「一键提权」",
                "不想用无线调试就用 Shizuku：点「请求授权」，状态显示「Shizuku 已授权」后同样点「一键提权」，两条通道二选一即可",
                "想手动填端口：长按「无线调试」按钮，弹出「无线调试（ADB）」对话框，填配对端口、配对码、连接端口后点「配对并连接」（只连已配对过的设备可以点「仅连接」）",
                "手机重启后无线调试开关会自己关掉，重新打开再连一次就行（多数情况不用重新配对）",
                "这个流程直接动内核内存。失败后建议先重启手机，也可以直接再次尝试；残留状态可能让连续重试更容易失败或触发内核异常"
        };
        for (int i = 0; i < steps.length; i++) {
            TextView t = label(steps[i], 13f, TEXT);
            t.setLineSpacing(dp(3), 1f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = i == 0 ? dp(12) : dp(14);
            c1.addView(t, lp);
        }

        /* 卡片 2：其他说明 */
        LinearLayout c2 = new LinearLayout(this);
        c2.setOrientation(LinearLayout.VERTICAL);
        c2.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        c2.setPadding(dp(16), dp(16), dp(16), dp(16));
        c2.setElevation(dp(1));
        LinearLayout.LayoutParams c2lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        c2lp.topMargin = dp(16);
        content.addView(c2, c2lp);

        TextView ch = label("其他", 15f, TEXT);
        ch.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        c2.addView(ch);
        String[] extra = new String[]{
                "临时 root 不需要解锁 BL，重启后失效，需要重新执行。",
                "「运行状态」里能看到当前内核和自动匹配的引擎；「内核漏洞」列表可手动换一条，下方显示「当前选择：…」；「管理器」那一栏可选 KernelSU / APatch 等，默认自动识别。",
                "点「检查状态」刷新 Shizuku / 无线 ADB 与管理器状态；点「导出日志」保存完整日志；右上角「检查更新」检查新版本。",
                "「允许同一开机重复执行（高风险）」默认关闭，勾选后可在同一次开机内再次执行，不建议随意开启。"
        };
        for (int i = 0; i < extra.length; i++) {
            TextView t = label(extra[i], 13f, TEXT);
            t.setLineSpacing(dp(3), 1f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(12);
            c2.addView(t, lp);
        }

        return root;
    }

    private void openInBrowser(String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Throwable t) {
            toastOnUi("无法打开浏览器");
        }
    }

    private View buildAbout() {
        ScrollView root = new ScrollView(this);
        root.setFillViewport(true);
        root.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{BG0, BG1, 0xFF081521}));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(18), dp(36) + systemBars()[0], dp(18), dp(104));
        root.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        BadgeView badge = new BadgeView(this);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(96), dp(96));
        blp.topMargin = dp(30);
        content.addView(badge, blp);

        TextView name = label("Oplus Root", 25f, TEXT);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(16);
        content.addView(name, nlp);

        String ver = "v?";
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            ver = "v" + pi.versionName;
        } catch (Throwable ignored) {}
        TextView verView = label(ver, 12.5f, MUTED);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        vlp.topMargin = dp(6);
        content.addView(verView, vlp);

        /* ---- 作者与致谢 ---- */
        TextView authorHead = label("作者与致谢", 11f, MUTED);
        authorHead.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams ahlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        ahlp.topMargin = dp(26);
        content.addView(authorHead, ahlp);

        LinearLayout authorCard = new LinearLayout(this);
        authorCard.setOrientation(LinearLayout.HORIZONTAL);
        authorCard.setGravity(Gravity.CENTER_VERTICAL);
        authorCard.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        authorCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        authorCard.setElevation(dp(1));
        LinearLayout.LayoutParams aclp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        aclp.topMargin = dp(10);
        content.addView(authorCard, aclp);

        android.graphics.Bitmap avatarBmp = loadAssetBitmap("author_avatar.jpg");
        if (avatarBmp != null) {
            authorCard.addView(new AvatarView(this, avatarBmp),
                    new LinearLayout.LayoutParams(dp(44), dp(44)));
        } else {
            TextView avatar = new TextView(this);
            avatar.setText("纸");
            avatar.setTextSize(15f);
            avatar.setTextColor(0xFFFFFFFF);
            avatar.setGravity(Gravity.CENTER);
            avatar.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            avatar.setBackground(gradient(22, 0xFF0EA5E9, 0xFF14B8A6));
            authorCard.addView(avatar, new LinearLayout.LayoutParams(dp(44), dp(44)));
        }

        LinearLayout authorText = new LinearLayout(this);
        authorText.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams atlp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        atlp.leftMargin = dp(12);
        authorCard.addView(authorText, atlp);
        authorText.addView(label("纸伞舞枫叶", 15f, TEXT));
        TextView authorSub = label("开发维护与版本迭代", 11.5f, MUTED);
        LinearLayout.LayoutParams aslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        aslp.topMargin = dp(3);
        authorText.addView(authorSub, aslp);
        authorCard.addView(label("\u203A", 22f, MUTED), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        authorCard.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openInBrowser(AUTHOR_URL); }
        });

        /* ---- 加入交流群（QQ 群） ---- */
        LinearLayout qqCard = new LinearLayout(this);
        qqCard.setOrientation(LinearLayout.HORIZONTAL);
        qqCard.setGravity(Gravity.CENTER_VERTICAL);
        qqCard.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        qqCard.setPadding(dp(16), dp(14), dp(14), dp(14));
        qqCard.setElevation(dp(1));
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        qlp.topMargin = dp(12);
        content.addView(qqCard, qlp);
        LinearLayout qqText = new LinearLayout(this);
        qqText.setOrientation(LinearLayout.VERTICAL);
        qqCard.addView(qqText, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        qqText.addView(label("加入交流群", 15f, TEXT));
        TextView qqSub = label("Oplus Root 交流群 · 点击加入 QQ 群聊", 11.5f, MUTED);
        LinearLayout.LayoutParams qslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        qslp.topMargin = dp(3);
        qqText.addView(qqSub, qslp);
        qqCard.addView(label("\u203A", 22f, MUTED), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        qqCard.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openInBrowser(QQ_GROUP_URL); }
        });

        /* ---- 免责声明 ---- */
        LinearLayout dscCard = new LinearLayout(this);
        dscCard.setOrientation(LinearLayout.HORIZONTAL);
        dscCard.setGravity(Gravity.CENTER_VERTICAL);
        dscCard.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        dscCard.setPadding(dp(16), dp(14), dp(14), dp(14));
        dscCard.setElevation(dp(1));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(12);
        content.addView(dscCard, dlp);
        LinearLayout dscText = new LinearLayout(this);
        dscText.setOrientation(LinearLayout.VERTICAL);
        dscCard.addView(dscText, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        dscText.addView(label("免责声明", 15f, TEXT));
        TextView dscSub = label("使用前请阅读 · 仅限自有设备", 11.5f, MUTED);
        LinearLayout.LayoutParams dslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        dslp.topMargin = dp(3);
        dscText.addView(dscSub, dslp);
        dscCard.addView(label("\u203A", 22f, MUTED), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        dscCard.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openDisclaimer(); }
        });

        /* ---- 使用方法 ---- */
        LinearLayout useCard = new LinearLayout(this);
        useCard.setOrientation(LinearLayout.HORIZONTAL);
        useCard.setGravity(Gravity.CENTER_VERTICAL);
        useCard.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        useCard.setPadding(dp(16), dp(14), dp(14), dp(14));
        useCard.setElevation(dp(1));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        ulp.topMargin = dp(12);
        content.addView(useCard, ulp);
        LinearLayout useText = new LinearLayout(this);
        useText.setOrientation(LinearLayout.VERTICAL);
        useCard.addView(useText, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        useText.addView(label("使用方法", 15f, TEXT));
        TextView useSub = label("怎么用 · 提权步骤与注意事项", 11.5f, MUTED);
        LinearLayout.LayoutParams uslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        uslp.topMargin = dp(3);
        useText.addView(useSub, uslp);
        useCard.addView(label("\u203A", 22f, MUTED), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        useCard.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openUsage(); }
        });

        LinearLayout gh = new LinearLayout(this);
        gh.setOrientation(LinearLayout.HORIZONTAL);
        gh.setGravity(Gravity.CENTER_VERTICAL);
        gh.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        gh.setPadding(dp(16), dp(14), dp(14), dp(14));
        gh.setElevation(dp(1));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp(14);
        content.addView(gh, glp);

        LinearLayout ghText = new LinearLayout(this);
        ghText.setOrientation(LinearLayout.VERTICAL);
        gh.addView(ghText, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        ghText.addView(label("在 GitHub 查看源码", 15f, TEXT));
        TextView ghRepo = label("touchscale/Oplus-Multi-Root", 11.5f, MUTED);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(3);
        ghText.addView(ghRepo, rlp);
        gh.addView(label("\u203A", 22f, MUTED), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        gh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openInBrowser(REPO_URL); }
        });

        TextView footer = label("仅用于自有设备 · 临时 root，重启后失效", 10f, 0xFF5F7C95);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(24);
        content.addView(footer, flp);

        return root;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(16), dp(16), dp(16));
        c.setBackground(roundedStroke(CARD, 18, CARD_STROKE));
        c.setElevation(dp(1));
        return c;
    }

    private TextView chip() {
        TextView t = new TextView(this);
        t.setTextSize(10.5f);
        t.setIncludeFontPadding(false);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(10), dp(5), dp(10), dp(5));
        t.setSingleLine(true);
        return t;
    }

    private Button pillButton(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(13.5f);
        b.setAllCaps(false);
        b.setIncludeFontPadding(false);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(14), 0, dp(14), 0);
        b.setGravity(Gravity.CENTER);
        b.setStateListAnimator(null);
        if (primary) {
            b.setTextColor(Color.WHITE);
            b.setBackground(ripple(gradient(15, 0xFF22D3EE, 0xFF3B82F6), 0x55FFFFFF));
        } else {
            b.setTextColor(0xFFCFE6F7);
            b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            b.setBackground(ripple(roundedStroke(0xFF15293B, 13, 0xFF27465E),
                    0x33FFFFFF));
        }
        return b;
    }

    private static final int CHIP_GRAY = 0;
    private static final int CHIP_GREEN = 1;
    private static final int CHIP_AMBER = 2;
    private static final int CHIP_RED = 3;
    private static final int CHIP_BLUE = 4;

    private void setChip(TextView v, String text, int style) {
        int fill, fg;
        switch (style) {
            case CHIP_GREEN: fill = 0xFF173B34; fg = 0xFF6EE7B7; break;
            case CHIP_AMBER: fill = 0xFF3B3120; fg = 0xFFFBBF24; break;
            case CHIP_RED:   fill = 0xFF3C2228; fg = 0xFFFCA5A5; break;
            case CHIP_BLUE:  fill = 0xFF1B3148; fg = 0xFF93C5FD; break;
            default:         fill = 0xFF172A3A; fg = 0xFF9FB6C9; break;
        }
        v.setText(text);
        v.setTextColor(fg);
        v.setBackground(rounded(fill, 100));
    }

    private void refreshEngineText() {
        if (match == null) {
            String id = (Build.MANUFACTURER + " " + Build.MODEL + " " + Build.DEVICE).toUpperCase();
            if (id.contains("PKX110") || id.contains("13T")) {
                engineText.setText("未匹配 · 一加13T / 一加 Ace6 / OPPO Reno14 Pro 17.0.1.200 已知构建为 6.6.118 g9bc / gb1422；当前内核请查看上方并导出日志");
            } else {
                engineText.setText("未匹配到受支持的内核 · 不会执行提权");
            }
            engineText.setTextColor(0xFFFCA5A5);
        } else {
            engineText.setText("匹配引擎  " + match[1] + "  ·  " + match[2]);
            engineText.setTextColor(0xFF7DD3FC);
        }
    }

    private String readRelease() {
        try {
            return android.system.Os.uname().release;
        } catch (Throwable t) {
            return System.getProperty("os.version", "?");
        }
    }

    private static String[] findRelease(String rel) {
        for (String[] row : MAP) {
            if (row[0].equals(rel)) return row;
        }
        // OTA builds occasionally add/remove a suffix while keeping the same
        // common-kernel hash.  Timer matches by hash substring, so keep those
        // OnePlus 13T / g242 revisions reachable (the Shark runner itself
        // still enforces its own exact release).
        if (rel.startsWith("6.6.118-android15-8-")) {
            if (rel.contains("g9bc34d5b0c79")) return rowFor("6.6.118-android15-8-g9bc34d5b0c79-abogki537459655-4k");
            if (rel.contains("gb1422e39c313")) return rowFor("6.6.118-android15-8-gb1422e39c313-abogki552867473-4k");
        }
        if (rel.startsWith("6.12.69-android16-6-") && rel.contains("g242e1a07f878")) {
            return rowFor("6.12.69-android16-6-g242e1a07f878-ab15865446-4k");
        }
        if (rel.startsWith("6.6.118-android15-8-") && rel.contains("gcfe96e1b603c")) {
            return rowFor("6.6.118-android15-8-gcfe96e1b603c-ab16683816-4k");
        }
        if (rel.startsWith("6.6.118-android15-8-") && rel.contains("ge10635625ae9")) {
            return rowFor("6.6.118-android15-8-ge10635625ae9-abogki577807702-4k");
        }
        if (rel.startsWith("6.6.118-android15-8-") && rel.contains("gec30016c2cfd")) {
            return rowFor("6.6.118-android15-8-gec30016c2cfd-abogki573470180-4k");
        }
        return null;
    }

    private static String[] rowFor(String release) {
        for (String[] row : MAP) {
            if (row[0].equals(release)) return row;
        }
        return null;
    }

    /** Marketing name for this device, e.g. "一加 Ace 6". */
    private String deviceName() {
        String[] keys = {
                "ro.product.marketname", "ro.product.oplus.marketname",
                "ro.product.vendor.marketname", "ro.vendor.product.marketname",
                "ro.product.model.marketname", "ro.product.odm.marketname"
        };
        for (String k : keys) {
            String v = sysProp(k, "");
            if (!v.isEmpty() && !v.equalsIgnoreCase(Build.MODEL)) return v;
        }
        String m = Build.MODEL;
        if (m.contains("PLQ110")) return "一加 Ace 6";
        if (m.contains("PJX110")) return "一加 Ace 3 Pro";
        if (m.contains("PLK110")) return "一加 15";
        if (m.contains("PKX110")) return "一加 13T";
        if (m.contains("PKJ110")) return "OPPO Find X8 Ultra";
        if (m.contains("CPH2649") || m.contains("CPH2653")) return "一加 13";
        return m;
    }

    /** Read a system property through getprop; empty when the ROM lacks it. */
    private String sysProp(String key, String fallback) {
        try {
            Process p = new ProcessBuilder("/system/bin/getprop", key)
                    .redirectErrorStream(true).start();
            java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(p.getInputStream(), "UTF-8"));
            String line = br.readLine();
            br.close();
            p.waitFor();
            if (line != null) {
                line = line.trim();
                if (!line.isEmpty()) return line;
            }
        } catch (Throwable ignored) {}
        return fallback;
    }

    private void persistLog(String line) {
        try {
            File f = new File(getFilesDir(), "last-run.log");
            FileOutputStream fos = new FileOutputStream(f, true);
            fos.write((line + "\n").getBytes("UTF-8"));
            fos.close();
            if (f.length() > 512 * 1024) {
                /* keep the tail only */
                FileInputStream fis = new FileInputStream(f);
                byte[] all = new byte[(int) f.length()];
                int n = fis.read(all);
                fis.close();
                int start = Math.max(0, n - 256 * 1024);
                FileOutputStream cut = new FileOutputStream(f);
                cut.write(all, start, n - start);
                cut.close();
            }
        } catch (Throwable ignored) {}
    }

    private void restoreLog() {
        try {
            File f = new File(getFilesDir(), "last-run.log");
            if (!f.exists() || f.length() == 0) return;
            FileInputStream fis = new FileInputStream(f);
            byte[] all = new byte[(int) f.length()];
            int n = fis.read(all);
            fis.close();
            if (n <= 0) return;
            String prev = new String(all, 0, n, "UTF-8");
            log.append("===== 上次运行日志 =====\n").append(prev)
                    .append("===== 本次运行 =====\n");
            logView.setText(log.toString());
        } catch (Throwable ignored) {}
    }

    private void append(final String s) {
        ui.post(new Runnable() {
            @Override public void run() {
                if (log.length() > 160000) {
                    log.delete(0, log.length() - 120000);
                }
                log.append(s).append('\n');
                logView.setText(log.toString());
                persistLog(s);
                if (logAutoScroll) {
                    logScroll.post(new Runnable() {
                        @Override public void run() {
                            logScroll.fullScroll(View.FOCUS_DOWN);
                        }
                    });
                }
            }
        });
    }

    private void setStatus(final int style, final String text) {
        ui.post(new Runnable() {
            @Override public void run() { setChip(statusChip, text, style); }
        });
    }

    private void refreshShizuku(final boolean verbose) {
        new Thread(new Runnable() {
            @Override public void run() {
                final String st = Shz.status();
                if (verbose) append("\n--- Shizuku ---\n" + st);
                final boolean ping = Shz.pingOK();
                final boolean granted = Shz.permGranted();
                final boolean wadb = WirelessAdb.isConnected();
                if (verbose && wadb) append("\n--- 无线 ADB ---\n" + WirelessAdb.status());
                ui.post(new Runnable() {
                    @Override public void run() {
                        if (wadb) {
                            setChip(shizukuChip, "无线 ADB 已连接", CHIP_GREEN);
                            if (!running) {
                                String st = statusChip.getText().toString();
                                if (st.equals("待检查") || st.equals("未就绪")
                                        || st.equals("就绪") || st.equals("请先授权"))
                                    setChip(statusChip, "就绪", CHIP_BLUE);
                            }
                        } else if (!ping) {
                            setChip(shizukuChip, "Shizuku 未运行（可用无线调试）", CHIP_RED);
                            setChip(managerChip, "管理器待检查", CHIP_GRAY);
                            if (statusChip.getText().toString().equals("待检查"))
                                setChip(statusChip, "未就绪", CHIP_RED);
                        } else if (!granted) {
                            setChip(shizukuChip, "Shizuku 待授权", CHIP_AMBER);
                            setChip(managerChip, "管理器待检查", CHIP_GRAY);
                        } else {
                            setChip(shizukuChip, "Shizuku 已授权", CHIP_GREEN);
                            if (!running) {
                                String st = statusChip.getText().toString();
                                if (st.equals("待检查") || st.equals("未就绪") || st.equals("就绪"))
                                    setChip(statusChip, "就绪", CHIP_BLUE);
                            }
                        }
                    }
                });
                if (wadb || (ping && granted)) checkManager(verbose);
            }
        }).start();
    }

    private void checkManager(final boolean verbose) {
        final String[] env = {"PATH=/system/bin:/system/xbin:/data/adb/ksu/bin", "HOME=/"};
        StringBuilder alts = new StringBuilder();
        for (int i = 0; i < MANAGERS.length; i++) {
            if (i > 0) alts.append('|');
            alts.append(MANAGERS[i][1]);
        }
        String out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                "pm list packages | grep -E '^package:(" + alts + ")$'"}, env, "/");
        if (verbose) append("[manager] " + out.trim());
        boolean selected = false;
        for (int i = 0; i < MANAGERS.length; i++) {
            if (out.contains("package:" + managerPkg)) { selected = true; break; }
        }
        if (!managerManual && !selected) {
            for (int i = 0; i < MANAGERS.length; i++) {
                if (out.contains("package:" + MANAGERS[i][1])) {
                    applyManager(i);
                    selected = true;
                    break;
                }
            }
        }
        final boolean ok = selected;
        final String label = managerLabel;
        ui.post(new Runnable() {
            @Override public void run() {
                if (ok) setChip(managerChip, label + " 已安装", CHIP_GREEN);
                else setChip(managerChip, label + " 未安装", CHIP_RED);
                updateManagerUi();
            }
        });
    }

    private void applyManager(int index) {
        managerIndex = index;
        managerName = MANAGERS[index][0];
        managerPkg = MANAGERS[index][1];
        managerLabel = MANAGERS[index][2];
    }

    private void updateManagerUi() {
        if (managerSelector != null) {
            managerSelector.setText("管理器：" + managerLabel
                    + (managerManual ? "" : "（自动）") + "  ▼");
        }
    }

    private void showManagerDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(14));
        root.setBackground(roundedStroke(0xFF0B1C2D, 20, CARD_STROKE));

        TextView title = label("选择 Root 管理器", 17f, TEXT);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        root.addView(title);
        TextView subtitle = label("用于 Shark、99491 与 Timer 提权链", 10.5f, MUTED);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(5);
        root.addView(subtitle, slp);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int rowCount = MANAGERS.length + 1;
        for (int i = 0; i < rowCount; i++) {
            final int which = i;
            boolean selected = (i == 0) ? !managerManual : (managerManual && managerIndex == i - 1);
            String name = (i == 0) ? "自动检测已安装的管理器" : MANAGERS[i - 1][2];
            String pkg = (i == 0) ? "自动选择已安装的管理器" : MANAGERS[i - 1][1];

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(7), dp(10), dp(7));
            row.setBackground(selected
                    ? roundedStroke(0xFF123347, 12, ACCENT)
                    : roundedStroke(0x0015293B, 12, 0x0015293B));

            TextView radio = label(selected ? "●" : "○", 17f, selected ? ACCENT : 0xFF6F8AA3);
            radio.setGravity(Gravity.CENTER);
            row.addView(radio, new LinearLayout.LayoutParams(dp(28),
                    LinearLayout.LayoutParams.WRAP_CONTENT));

            LinearLayout textBox = new LinearLayout(this);
            textBox.setOrientation(LinearLayout.VERTICAL);
            TextView nameView = label(name, 12.5f, selected ? TEXT : 0xFFD7E8F7);
            nameView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            textBox.addView(nameView);
            TextView pkgView = label(pkg, 9.5f, selected ? 0xFF9BC7DE : ACTIVE_MUTED);
            pkgView.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
            pkgView.setSingleLine(true);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            plp.topMargin = dp(3);
            textBox.addView(pkgView, plp);
            row.addView(textBox, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            row.setClickable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (which == 0) {
                        managerManual = false;
                    } else {
                        managerManual = true;
                        applyManager(which - 1);
                    }
                    prefs.edit()
                            .putBoolean("manager_manual", managerManual)
                            .putInt("manager_index", managerIndex)
                            .apply();
                    updateManagerUi();
                    dialog.dismiss();
                    refreshShizuku(false);
                }
            });
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = dp(5);
            list.addView(row, rlp);
        }
        scroll.addView(list, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        int listHeight = (int) (getResources().getDisplayMetrics().heightPixels * 0.56f);
        LinearLayout.LayoutParams scp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, listHeight);
        scp.topMargin = dp(10);
        root.addView(scroll, scp);

        TextView cancel = label("取消", 12.5f, ACCENT);
        cancel.setGravity(Gravity.CENTER);
        cancel.setPadding(dp(14), dp(10), dp(14), dp(4));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.gravity = Gravity.END;
        clp.topMargin = dp(4);
        root.addView(cancel, clp);

        dialog.setContentView(root);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0x00000000));
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9f);
            w.setAttributes(lp);
        }
    }

    /** Shizuku-style flow: open wireless debugging, post a pairing notification. */
    private void startWirelessDebugFlow() {
        java.util.List<String> perms = new java.util.ArrayList<String>();
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                    != PackageManager.PERMISSION_GRANTED) {
                perms.add("android.permission.POST_NOTIFICATIONS");
            }
            if (checkSelfPermission("android.permission.NEARBY_WIFI_DEVICES")
                    != PackageManager.PERMISSION_GRANTED) {
                perms.add("android.permission.NEARBY_WIFI_DEVICES");
            }
        }
        if (Build.VERSION.SDK_INT >= 36 && checkSelfPermission(
                "android.permission.ACCESS_LOCAL_NETWORK")
                != PackageManager.PERMISSION_GRANTED) {
            perms.add("android.permission.ACCESS_LOCAL_NETWORK");
        }
        if (!perms.isEmpty()) {
            requestPermissions(perms.toArray(new String[0]), 42);
            return;
        }
        launchWirelessPairing();
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                                     int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 42) launchWirelessPairing();
    }

    private void launchWirelessPairing() {
        try {
            Intent dev = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
            dev.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(dev);
        } catch (Throwable t) {
            append("[!] 打开开发者选项失败: " + t);
        }
        try {
            Intent svc = new Intent(this, WirelessDebugService.class)
                    .setAction(WirelessDebugService.ACTION_START);
            startService(svc);
            append("[*] 已打开开发者选项并发布配对通知。");
            append("[*] 打开“无线调试”和“使用配对码配对设备”，在通知里输入 6 位配对码即可。");
            append("[*] 长按“无线调试”按钮可改用手动填写端口。");
        } catch (Throwable t) {
            append("[-] 无线调试服务启动失败: " + t);
        }
    }

    private void showWirelessDialog() {
        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        box.setPadding(pad, dp(8), pad, 0);
        final android.widget.EditText pairPort = new android.widget.EditText(this);
        pairPort.setHint("配对端口（配对码弹窗里的端口）");
        pairPort.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        pairPort.setText(prefs.getString("wadb_pair_port", ""));
        final android.widget.EditText code = new android.widget.EditText(this);
        code.setHint("配对码（6 位数字）");
        code.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        final android.widget.EditText connPort = new android.widget.EditText(this);
        connPort.setHint("连接端口（无线调试主界面的端口）");
        connPort.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        connPort.setText(prefs.getString("wadb_conn_port", ""));
        box.addView(pairPort);
        box.addView(code);
        box.addView(connPort);

        final AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("无线调试（ADB）")
                .setMessage("先在系统的开发者选项里打开“无线调试”。\n"
                        + "1. 点“使用配对码配对设备”，把弹窗里的端口和配对码填到前两栏。\n"
                        + "2. 无线调试主界面“IP 地址和端口”的端口填到第三栏。\n"
                        + "3. 点“配对并连接”。")
                .setView(box)
                .setPositiveButton("配对并连接", null)
                .setNeutralButton("仅连接", null)
                .setNegativeButton("取消", null)
                .create();
        dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String pp = pairPort.getText().toString().trim();
                final String cd = code.getText().toString().trim();
                final String cp = connPort.getText().toString().trim();
                if (pp.isEmpty() || cd.isEmpty() || cp.isEmpty()) {
                    Toast.makeText(MainActivity.this, "请填齐配对端口、配对码、连接端口",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                prefs.edit().putString("wadb_pair_port", pp)
                        .putString("wadb_conn_port", cp).apply();
                dlg.dismiss();
                new Thread(new Runnable() {
                    @Override public void run() {
                        try {
                            append("[*] 无线调试配对 127.0.0.1:" + pp);
                            boolean paired = WirelessAdb.pair(MainActivity.this, "127.0.0.1",
                                    Integer.parseInt(pp), cd);
                            append(paired ? "[+] 配对成功，正在连接 127.0.0.1:" + cp
                                    : "[-] 配对失败（核对配对码与端口，保持无线调试界面）");
                            if (paired) {
                                connectWireless(Integer.parseInt(cp));
                            }
                        } catch (Throwable t) {
                            append("[-] 无线调试异常: " + t);
                        }
                    }
                }).start();
            }
        });
        dlg.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String cp = connPort.getText().toString().trim();
                if (cp.isEmpty()) {
                    Toast.makeText(MainActivity.this, "请填写连接端口", Toast.LENGTH_SHORT).show();
                    return;
                }
                prefs.edit().putString("wadb_conn_port", cp).apply();
                dlg.dismiss();
                new Thread(new Runnable() {
                    @Override public void run() {
                        try {
                            connectWireless(Integer.parseInt(cp));
                        } catch (Throwable t) {
                            append("[-] 无线连接异常: " + t);
                        }
                    }
                }).start();
            }
        });
    }

    private void connectWireless(int port) {
        try {
            append("[*] 连接无线 ADB 127.0.0.1:" + port);
            boolean ok = WirelessAdb.connect(MainActivity.this, "127.0.0.1", port);
            append(ok ? "[+] 无线 ADB 已连接，返回 App 后可直接提权"
                    : "[-] 无线 ADB 连接失败");
            if (ok) {
                ui.post(new Runnable() {
                    @Override public void run() {
                        setChip(shizukuChip, "无线 ADB 已连接", CHIP_GREEN);
                    }
                });
            }
        } catch (Throwable t) {
            append("[-] 无线 ADB 连接异常: " + t);
        }
    }

    private void requestPermission() {
        if (WirelessAdb.isConnected()) {
            setStatus(CHIP_GREEN, "无线 ADB 已连接");
            append("[*] 当前使用无线 ADB 通道，无需 Shizuku 授权。");
            return;
        }
        if (!Shz.pingOK()) {
            setStatus(CHIP_RED, "需要授权通道");
            append("[-] Shizuku 未运行，请启动 Shizuku 或点“无线调试”连接 ADB。");
            return;
        }
        if (Shz.permGranted()) {
            setStatus(CHIP_GREEN, "已授权");
            return;
        }
        setChip(shizukuChip, "等待授权…", CHIP_AMBER);
        append("[*] 已发送授权请求，请在 Shizuku 弹窗中允许。");
        Shz.requestPermission(REQ);
        if (permissionPolling) return;
        permissionPolling = true;
        new Thread(new Runnable() {
            @Override public void run() {
                for (int i = 0; i < 60; i++) {
                    try { Thread.sleep(500); } catch (InterruptedException e) { break; }
                    if (Shz.permGranted()) {
                        permissionPolling = false;
                        ui.post(new Runnable() {
                            @Override public void run() { append("[+] Shizuku 授权成功。"); }
                        });
                        refreshShizuku(false);
                        return;
                    }
                }
                permissionPolling = false;
                ui.post(new Runnable() {
                    @Override public void run() {
                        if (!Shz.permGranted()) append("[!] 仍未检测到 Shizuku 授权，请确认弹窗中选择的是“始终允许”。");
                    }
                });
            }
        }).start();
    }

    private static final class Option {
        final String id, title, desc, kind, lib, arg, payload;
        final boolean available;

        Option(String id, String title, String desc, String kind,
               String lib, String arg, String payload) {
            this(id, title, desc, kind, lib, arg, payload, true);
        }

        Option(String id, String title, String desc, String kind,
               String lib, String arg, String payload, boolean available) {
            this.id = id; this.title = title; this.desc = desc; this.kind = kind;
            this.lib = lib; this.arg = arg; this.payload = payload;
            this.available = available;
        }
    }

    private Option shark(String id, String desc, String[] row) {
        return new Option(id, "CVE-2026-98260 · Shark", desc,
                "shark", row[1], row[2], row.length > 3 ? row[3] : "");
    }

    private Option timer(String id, String desc) {
        return new Option(id, "CVE-2026-98260 · Timer", desc,
                "timer", "", "", "");
    }

    private Option unavailable99491() {
        return new Option("cve99491-unavailable", "CVE-2026-99491",
                "当前内核暂未收录 CVE-2026-99491 profile",
                "unavailable", "", "", "", false);
    }

    private Option unavailable98260() {
        return new Option("cve98260-unavailable", "CVE-2026-98260",
                "当前内核暂未收录 CVE-2026-98260 profile",
                "unavailable", "", "", "", false);
    }

    /**
     * Every supported device exposes both CVE-2026-99491 and CVE-2026-98260
     * entries.  Entries without a matching profile stay visible but marked
     * unavailable, so the UI never suggests a chain that would use wrong
     * kernel offsets.
     */
    private List<Option> buildOptions(String[] row) {
        List<Option> out = new ArrayList<Option>();
        if (row == null) return out;
        String rel = row[0];

        if (rel.equals("4.9.227-perf+")) {
            out.add(new Option("ghostlock49-pcam00", "CVE-2026-43499 · GhostLock 4.9 (实验)",
                    "OPPO Reno PCAM00 4.9.227 profile · 未真机验证", "ghostlock",
                    "libghostlock49.so", "", ""));
            return out;
        }

        /* ---- CVE-2026-99491 ---- */
        if (rel.equals("6.12.69-android16-6-g5fd39602326e-ab16372235-4k")) {
            out.add(new Option("cve99491-g5fd", "CVE-2026-99491",
                    "Find X9 Pro 301 / OnePlus Turbo 7 306 g5fd 标定 profile", "uhidroot",
                    "profile_g5fd_stock.json", "", ""));
            if (Build.DISPLAY.contains("17.0.2.301")) {
                out.add(new Option("cve143204-op15-171", "CVE-2026-143204 (实验)",
                        "一加 15 17.0.2.301 · TCP OOO UAF 测试链", "uar",
                        "uar_op15", "profile_op15_171_cve143204.json", ""));
            }
        } else if (rel.equals("6.6.89-android15-8-ge6068c2aa11d-abogki454747580-4k")) {
            out.add(new Option("cve99491-k13turbo-501", "CVE-2026-99491",
                    "OPPO K13 Turbo 16.0.3.501 标定 profile", "uhidroot",
                    "profile_k13turbo_ge6068c2aa11d.json", "", ""));
        } else if (rel.equals("6.6.89-android15-8-gf4dc45704e54-abogki446052083-4k")) {
            out.add(new Option("cve99491-op13t-501", "CVE-2026-99491",
                    "一加 13T 16.0.3.501/502 标定 profile", "uhidroot",
                    "profile_op13t_gf4dc45704e54.json", "", ""));
        } else if (rel.equals("6.6.89-android15-8-g7e1f3c083cc6-abogki467167594-4k")) {
            out.add(new Option("cve99491-op13t-701", "CVE-2026-99491",
                    "一加 13T 16.0.5.701/7.200/8.300 标定 profile", "uhidroot",
                    "profile_op13t_g7e1f3c083cc6.json", "", ""));
        } else if (rel.equals("6.6.118-android15-8-g443a198f58bf-ab16467009-4k")) {
            out.add(new Option("cve99491-findx8-300", "CVE-2026-99491",
                    "OPPO Find X8 / X8 Pro / Pro 卫星通信版 17.0.2.300/301 标定 profile", "uhidroot",
                    "profile_opfindx8_g443a198f58bf.json", "", ""));
        } else if (rel.equals("6.12.23-android16-5-gb2a876903b49-ab14541642-4k")) {
            out.add(new Option("cve99491-gt8pro-501", "CVE-2026-99491",
                    "realme GT8 Pro 501 / 一加 15 16.0.10.502 标定 profile", "uhidroot",
                    "profile_gt8pro_gb2a876903b49.json", "", ""));
            out.add(new Option("cve143204-op15-502", "CVE-2026-143204 (实验)",
                    "一加 15 16.0.10.502 · TCP OOO UAF 测试链", "uar",
                    "uar_op15", "profile_op15_502_cve143204.json", ""));
        } else if (rel.equals("6.12.23-android16-5-g188c695beb6d-ab14367805-4k")) {
            out.add(new Option("cve99491-op15-701", "CVE-2026-99491",
                    "一加 15 16.0.5.701 标定 profile", "uhidroot",
                    "profile_op15_g188c695beb6d.json", "", ""));
            out.add(new Option("cve143204-op15-701", "CVE-2026-143204 (实验)",
                    "一加 15 16.0.5.701 · TCP OOO UAF 测试链", "uar",
                    "uar_op15", "profile_op15_701_cve143204.json", ""));
        } else if (rel.equals("6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k")) {
            out.add(new Option("cve99491-pad2pro", "CVE-2026-99491",
                    "一加平板2 Pro 16.0.10.600 / OPPO PKB110 标定 profile", "uhidroot",
                    "profile_pad2pro_gc4127a25dcf3.json", "", ""));
        } else if (rel.equals("6.12.58-android16-6-g7704a1ae279b-ab15213644-4k")) {
            out.add(new Option("cve99491-ace6ult", "CVE-2026-99491",
                    "一加 Ace6 至尊版 16.0.10.500 标定 profile", "uhidroot",
                    "profile_ace6ult_g7704a1ae279b.json", "", ""));
        } else if (rel.equals("6.12.69-android16-6-gb1d12d482d76-ab16966461-4k")) {
            out.add(new Option("cve99491-gb1d", "CVE-2026-99491",
                    "CPH2841 WACOM 链", "shark", row[1], row[2], ""));
        } else if (rel.equals("6.6.118-android15-8-ge10635625ae9-abogki577807702-4k")) {
            out.add(new Option("cve99491-ace6", "CVE-2026-99491",
                    "一加 Ace 6 / GT7 Pro 系列 / Find X8 Ultra 系列 6.6.118 标定 profile", "uhidroot",
                    "profile_ace6_ge10635625ae9.json", "", ""));
        } else if (rel.equals("6.6.66-android15-8-g4dc61d72e02f-abogki415959920-4k")) {
            out.add(new Option("cve99491-findx8s-605", "CVE-2026-99491",
                    "OPPO Find X8s+ 15.0.1.605 / 一加 13 15.0.0.851 标定 profile", "uhidroot",
                    "profile_plb110_g4dc61d72e02f.json", "", ""));
        } else if (rel.equals("6.6.118-android15-8-g9bc34d5b0c79-abogki537459655-4k")) {
            out.add(new Option("cve99491-13t-ace6", "CVE-2026-99491",
                    "一加 13T / 一加 Ace6 / 一加 Turbo 6 / OPPO Reno14 Pro 17.0.1.200 标定 profile", "uhidroot",
                    "profile_op13t_g9bc34d5b0c79.json", "", ""));
        } else if (rel.equals("6.6.118-android15-8-gb1422e39c313-abogki552867473-4k")) {
            out.add(new Option("cve99491-ace6-200", "CVE-2026-99491",
                    "一加 Ace6 / 13T / OPPO Reno14 Pro 17.0.1.200 标定 profile", "uhidroot",
                    "profile_op13t_gb1422e39c313.json", "", ""));
        } else if (rel.equals("6.6.118-android15-8-g93e223c276e7-abogki500782043-4k")) {
            out.add(new Option("cve99491-op13-501", "CVE-2026-99491",
                    "一加 13 / 13T / Ace 6 16.0.9.400~10.500 / Find X8 Ultra 16.0.9.401 标定 profile", "uhidroot",
                    "profile_op13_g93e223c276e7.json", "", ""));
        } else if (rel.equals("6.6.30-android15-8-g013ec21bba94-abogki383916444-4k")) {
            out.add(new Option("cve99491-gt7pro-510", "CVE-2026-99491",
                    "realme GT7 Pro 15.0.0.510 标定 profile", "uhidroot",
                    "profile_gt7pro_g013ec21bba94.json", "", ""));
        } else if (rel.equals("6.1.157-android14-11-o-gb97151f644be")) {
            out.add(new Option("cve99491-gtneo6-1310", "CVE-2026-99491",
                    "真我 GT Neo6 16.0.5.1310 标定 profile", "uhidroot",
                    "profile_gtneo6_gb97151f644be.json", "", ""));
        } else if (rel.equals("6.1.134-android14-11-o-ge00e8c16c614")) {
            out.add(new Option("cve99491-ace5-speed", "CVE-2026-99491",
                    "一加 Ace 5 竞速版 16.0.5.701 标定 profile", "uhidroot",
                    "profile_ace5_speed_ge00e8c16c614.json", "", ""));
        } else if (rel.equals("6.1.57-android14-11-o-gc85bab029513")) {
            out.add(new Option("cve99491-gt6-110", "CVE-2026-99491",
                    "真我 GT6 14.1.0.110 标定 profile", "uhidroot",
                    "profile_gt6_gc85bab029513.json", "", ""));
        } else if (rel.equals("6.1.157-android14-11-o-gdc612721d560")) {
            out.add(new Option("cve99491-ace5-pkg110", "CVE-2026-99491",
                    "一加 Ace 5（PKG110）17.0.1.200 标定 profile", "uhidroot",
                    "profile_ace5_gdc612721d560.json", "", ""));
        } else if (rel.equals("5.15.197-android13-8-o-01214-gbee5b6ef6244")) {
            out.add(new Option("cve99491-gt5-150w", "CVE-2026-99491",
                    "realme GT5 150W 16.0.5.1300 标定 profile", "uhidroot",
                    "profile_gt5_150w_gbee5b6ef6244.json", "", ""));
        } else if (rel.equals("6.1.157-android14-11-o-gfa18a61ca1b1")) {
            out.add(new Option("cve99491-ace3pro", "CVE-2026-99491",
                    "一加 Ace 3 Pro / Ace 3V / GT Neo6 系列 6.1 标定 profile", "uhidroot",
                    "profile_ace3pro_gfa18a61ca1b1.json", "", ""));
        } else if (rel.equals("6.1.157-android14-11-o-gdb34703cc893")) {
            out.add(new Option("cve99491-gt5pro", "CVE-2026-99491",
                    "realme GT5 Pro 6.1 标定 profile", "uhidroot",
                    "profile_gt5pro_gdb34703cc893.json", "", ""));
        } else if (rel.equals("6.1.157-android14-11-o-ga05da223fb30")) {
            out.add(new Option("cve99491-ace5race", "CVE-2026-99491",
                    "一加 Ace5 竞速版 17.0.x.101 标定 profile", "uhidroot",
                    "profile_ace5race_ga05da223fb30.json", "", ""));
        } else if (rel.equals("6.12.69-android16-6-g242e1a07f878-ab15865446-4k")) {
            out.add(new Option("cve99491-gt8pro", "CVE-2026-99491",
                    "GT8 Pro 6.12.69 标定 profile", "uhidroot",
                    "profile_gt8pro_g242e1a07f878.json", "", ""));
        } else if (rel.equals("6.6.118-android15-8-gec30016c2cfd-abogki573470180-4k")) {
            out.add(new Option("cve99491-ec300", "CVE-2026-99491",
                    "Find X10 E / Reno17 Pro / Find X8s 系列 / 真我 GT7 / OPPO Reno16 6.6.118 标定 profile", "uhidroot",
                    "profile_ec300_gec30016c2cfd.json", "", ""));
        } else if (rel.equals("6.6.118-android15-8-gcfe96e1b603c-ab16683816-4k")) {
            out.add(new Option("cve99491-findn5", "CVE-2026-99491",
                    "Find N5 6.6.118 标定 profile", "uhidroot",
                    "profile_findn5_gcfe96.json", "", ""));
        } else if (rel.equals("6.18.21-android17-5-o-gc3fe2bc1b709-4k")) {
            out.add(new Option("cve99491-realme-v70", "CVE-2026-99491",
                    "realme V70 17.0.1.100 标定 profile", "shark",
                    "libk99491real.so", "--mode=real_cred", ""));
            out.add(new Option("cve143204-v70", "CVE-2026-143204 (实验)",
                    "realme V70 17.0.1.100 · UMH 测试链", "uar61821",
                    "uar61821", "profile_v70_gc3fe2bc1b709_cve143204.json", ""));
        } else if (rel.equals("6.18.21-android17-5-g7fcbffcad3e1-ab16353812-4k")
                || rel.equals("6.18.21-android17-5-g5489049a8442-ab16881216-4k")
                || rel.equals("6.18.21-android17-5-gf957accaf563-ab15926176-4k")) {
            out.add(new Option("cve99491-61821", "CVE-2026-99491",
                    "6.18 WACOM real_cred 链", "shark",
                    "libk61821r.so", "--mode=real_cred", ""));
            out.add(new Option("cve143204-pyb110", "CVE-2026-143204 (实验)",
                    "OnePlus 16 PYB110 · UMH 测试链", "uar61821",
                    "uar61821",
                    rel.contains("gf957accaf563")
                            ? "profile_pyb110_gf957_cve143204.json"
                            : (rel.contains("g7fcbffcad3e1")
                               ? "profile_pyb110_g7fcbff_cve143204.json"
                               : "profile_pyb110_g5489049_cve143204.json"), ""));
        } else if (rel.equals("6.18.21-android17-5-o-g2e4dc058def9-4k")) {
            out.add(new Option("cve99491-a6x-102", "CVE-2026-99491",
                    "OPPO A6x 5G 17.0.0.102 标定 profile（oracle-only 诊断）", "shark",
                    "libk99491real.so", "--mode=real_cred", ""));
            out.add(new Option("cve143204-a6x", "CVE-2026-143204 (实验)",
                    "OPPO A6x 5G 17.0.0.102 · UMH 测试链", "uar61821",
                    "uar61821", "profile_plt140_g2e4dc058def9_cve143204.json", ""));
        } else if (rel.equals("6.18.21-android17-5-o-g22682f37bda8-4k")) {
            out.add(new Option("cve99491-pls120-100", "CVE-2026-99491",
                    "OPPO A6 5G (PLS120) 17.0.0.100 标定 profile", "shark",
                    "libk99491real.so", "--mode=real_cred", ""));
            out.add(new Option("cve143204-pls120", "CVE-2026-143204 (实验)",
                    "OPPO A6 5G (PLS120) 17.0.0.100 · UMH 测试链", "uar61821",
                    "uar61821", "profile_pls120_g22682f37bda8_cve143204.json", ""));
        } else {
            out.add(unavailable99491());
        }

        /* ---- CVE-2026-98260 ---- */
        if (rel.equals("6.6.118-android15-8-g9bc34d5b0c79-abogki537459655-4k")
                || rel.equals("6.6.118-android15-8-gb1422e39c313-abogki552867473-4k")) {
            out.add(timer("timer98260-13t", "Timer 独立实现 · 一加13T / 一加 Ace6 / 一加 Turbo 6 / OPPO Reno14 Pro 17.0.1.200 profile"));
            out.add(shark("shark98260-13t", "Shark-en 6.6.118 原生链", row));
        } else if (rel.equals("6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k")) {
            out.add(shark("shark98260-pad2pro", "Shark-en 6.6.118 原生链", row));
            out.add(timer("timer98260-pad2pro", "Timer 独立实现 · 一加平板2 Pro 16.0.10.600 profile"));
        } else if (rel.equals("6.12.58-android16-6-g7704a1ae279b-ab15213644-4k")) {
            out.add(shark("shark98260-ace6ult", "Shark-en 6.12.58 原生链", row));
            out.add(timer("timer98260-ace6ult", "Timer 独立实现 · 一加 Ace6 至尊版 16.0.10.500 profile"));
        } else if (rel.equals("6.1.134-android14-11-o-ge00e8c16c614")) {
            out.add(timer("timer98260-ace5-speed", "Timer 独立实现 · 一加 Ace 5 竞速版 16.0.5.701 profile"));
        } else if (rel.equals("6.1.57-android14-11-o-gc85bab029513")) {
            out.add(timer("timer98260-gt6", "Timer 独立实现 · 真我 GT6 14.1.0.110 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gdc612721d560")) {
            out.add(timer("timer98260-ace5-pkg110", "Timer 独立实现 · 一加 Ace 5（PKG110）17.0.1.200 profile"));
        } else if (rel.equals("5.15.197-android13-8-o-01214-gbee5b6ef6244")) {
            out.add(timer("timer98260-gt5-150w", "Timer 独立实现 · realme GT5 150W 16.0.5.1300 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gfa18a61ca1b1")) {
            out.add(timer("timer98260-ace3pro", "Timer 独立实现 · Ace 3 Pro / Ace 3V / GT Neo6 系列 6.1 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gdb34703cc893")) {
            out.add(timer("timer98260-gt5pro", "Timer 独立实现 · realme GT5 Pro 6.1 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-ga05da223fb30")) {
            out.add(timer("timer98260-ace5race", "Timer 独立实现 · 一加 Ace5 竞速版 17.0.x.101 profile"));
        } else if (rel.equals("6.1.145-android14-11-g02f12e7bde97")) {
            out.add(timer("timer98260-vivoy500", "Timer 独立实现 · vivo Y500 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gb97151f644be")) {
            /* Timer is hidden for this build: its first fake_cred plant hits a
             * WARN and panics when the vendor kernel has panic_on_warn=1.
             * The 99491 option above is the supported chain. */
        } else if (rel.equals("6.6.66-android15-8-g4dc61d72e02f-abogki415959920-4k")) {
            out.add(timer("timer98260-findx8s-605", "Timer 独立实现 · OPPO Find X8s+ 15.0.1.605 / 一加 13 15.0.0.851 profile"));
        } else if (rel.equals("6.12.69-android16-6-g242e1a07f878-ab15865446-4k")) {
            out.add(shark("shark98260-g242", "Shark-en 6.12.69 原生链", row));
            out.add(timer("timer98260-g242", "Timer 独立实现 · GT8 Pro profile"));
        } else if (rel.equals("6.6.118-android15-8-ge10635625ae9-abogki577807702-4k")) {
            out.add(timer("timer98260-ace6", "Timer 独立实现 · Ace 6 / GT7 Pro 系列 / Find X8 Ultra 系列 profile"));
        } else if (rel.equals("6.6.118-android15-8-g93e223c276e7-abogki500782043-4k")) {
            out.add(timer("timer98260-op13-501", "Timer 独立实现 · 一加 13 / 13T / Ace 6 16.0.9.400~10.500 / Find X8 Ultra 16.0.9.401 profile"));
        } else if (rel.equals("6.6.89-android15-8-ge6068c2aa11d-abogki454747580-4k")) {
            out.add(timer("timer98260-k13turbo-501", "Timer 独立实现 · OPPO K13 Turbo 16.0.3.501 profile"));
        } else if (rel.equals("6.6.89-android15-8-gf4dc45704e54-abogki446052083-4k")) {
            out.add(timer("timer98260-op13t-501", "Timer 独立实现 · 一加 13T 16.0.3.501/502 profile"));
        } else if (rel.equals("6.6.89-android15-8-g7e1f3c083cc6-abogki467167594-4k")) {
            out.add(timer("timer98260-op13t-701", "Timer 独立实现 · 一加 13T 16.0.5.701/7.200/8.300 profile"));
        } else if (rel.equals("6.6.118-android15-8-g443a198f58bf-ab16467009-4k")) {
            out.add(timer("timer98260-findx8-300", "Timer 独立实现 · OPPO Find X8 / X8 Pro 17.0.2.300/301 profile"));
        } else if (rel.equals("5.15.197-android13-8-o-01222-g5db9a745ae6b")) {
            out.add(timer("timer98260-findx6pro-701", "Timer 独立实现 · OPPO Find X6 Pro / OnePlus 11 17.0.1.200/201 profile"));
        } else if (rel.equals("5.15.197-android13-8-o-ge6333e77a9d9")) {
            out.add(timer("timer98260-findx6-701", "Timer 独立实现 · OPPO Find X6 17.0.1.200 profile"));
        } else if (rel.equals("5.15.197-android13-8-o-01215-gebb3f44fc108")) {
            out.add(timer("timer98260-findx6pro-1301", "Timer 独立实现 · OPPO Find X6 Pro 16.0.5.1301 profile"));
        } else if (rel.equals("6.6.30-android15-8-g013ec21bba94-abogki383916444-4k")) {
            out.add(timer("timer98260-gt7pro-510", "Timer 独立实现 · realme GT7 Pro 15.0.0.510 profile"));
            out.add(shark("shark98260-ace6", "Shark-en 6.6.118 原生链（Ace 6 / GT7 Pro 系列 / Find X8 Ultra 系列）", row));
        } else if (rel.equals("6.6.118-android15-8-gcfe96e1b603c-ab16683816-4k")) {
            out.add(timer("timer98260-findn5", "Timer 独立实现 · Find N5 profile"));
        } else if (rel.equals("6.6.118-android15-8-gec30016c2cfd-abogki573470180-4k")) {
            out.add(timer("timer98260-ec300", "Timer 独立实现 · Find X10 E / Reno17 Pro / Find X8s 系列 / 真我 GT7 / OPPO Reno16 profile"));
        } else if (rel.equals("6.12.69-android16-6-g5fd39602326e-ab16372235-4k")) {
            out.add(timer("timer98260-g5fd",
                    "Timer 独立实现 · Find X9 Pro 301 / OnePlus Turbo 7 306 g5fd profile"));
        } else if (rel.equals("6.12.69-android16-6-gb1d12d482d76-ab16966461-4k")) {
            boolean pmb110 = Build.MODEL.contains("PMB110") || Build.MODEL.contains("OP64D7L1");
            if (!pmb110) {
                // Shark K61269 is verified on CPH2841/PMA110 but its fake-cred
                // stage is unstable on PMB110 post-OTA builds; keep it for
                // the original devices only.
                out.add(new Option("shark98260-gb1d", "CVE-2026-98260 · Shark",
                        "Shark-en 6.12.69 原生链", "shark",
                        "libk61269.so", "run", ""));
            }
            out.add(timer("timer98260-gb1d",
                    "Timer 独立实现 · CPH2841 gb1d profile"));
        } else if (rel.equals("6.18.21-android17-5-o-gc3fe2bc1b709-4k")) {
            out.add(timer("timer98260-realme-v70", "Timer 独立实现 · realme V70 17.0.1.100 profile"));
        } else if (rel.equals("6.18.21-android17-5-g5489049a8442-ab16881216-4k")) {
            out.add(timer("timer98260-g548", "Timer 独立实现 · OnePlus 16 / Find X10 Pro Max 17.0.2.301/302 profile"));
        } else if (rel.equals("6.18.21-android17-5-gf957accaf563-ab15926176-4k")) {
            out.add(timer("timer98260-gf957", "Timer 独立实现 · OnePlus 16 PYB110 17.0.0.157 profile"));
            out.add(shark("shark98260-pyb110-gf957", "Shark-en 6.18.21 原生链", row));
        } else if (rel.equals("6.18.21-android17-5-g7fcbffcad3e1-ab16353812-4k")) {
            out.add(timer("timer98260-g7fcbff", "Timer 独立实现 · OnePlus 16 PYB110 17.0.1.201 profile"));
            out.add(shark("shark98260-pyb110-g7fcbff", "Shark-en 6.18.21 原生链", row));
        } else if (rel.equals("6.18.21-android17-5-o-g2e4dc058def9-4k")) {
            /* Timer is hidden for A6x: its first fake_cred plant hits a WARN
             * and reboots on this vendor kernel. Only 99491 is offered. */
        } else if (rel.equals("6.18.21-android17-5-o-g22682f37bda8-4k")) {
            out.add(timer("timer98260-pls120-100", "Timer 独立实现 · OPPO A6 5G (PLS120) 17.0.0.100 profile"));
        } else if (rel.equals("6.12.23-android16-5-gb2a876903b49-ab14541642-4k")) {
            out.add(timer("timer98260-gt8pro-501", "Timer 独立实现 · realme GT8 Pro 501 / 一加 15 16.0.10.502 profile"));
        } else if (rel.equals("6.12.23-android16-5-g188c695beb6d-ab14367805-4k")) {
            out.add(timer("timer98260-op15-701", "Timer 独立实现 · 一加 15 16.0.5.701 profile"));
        } else {
            out.add(shark("shark98260-" + row[1], "Shark-en 原生引擎", row));
        }
        return out;
    }

    private boolean launchManagerByShell(String pkg, String[] env) {
        try {
            String comp = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cmd package resolve-activity --brief -a android.intent.action.MAIN "
                    + "-c android.intent.category.LAUNCHER -p " + pkg + " | tail -n 1"},
                    env, "/").replace("\r", "").trim();
            String out;
            if (comp.contains("/")) {
                out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                        "am start --user 0 -n " + comp + " 2>&1"}, env, "/");
                append("[*] Shell 启动管理器: " + out.trim());
                return !out.contains("Error") && !out.contains("Exception");
            }
            out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "monkey -p " + pkg + " -c android.intent.category.LAUNCHER 1 2>&1"},
                    env, "/");
            append("[*] Monkey 启动管理器: " + out.trim());
            return out.contains("Events injected: 1");
        } catch (Throwable t) {
            append("[!] Shell 启动管理器失败: " + t);
            return false;
        }
    }

    private void refreshExploitUi() {
        if (exploitRow == null) return;
        exploitRow.removeAllViews();
        if (options.isEmpty()) {
            exploitHint.setText("当前内核没有可用漏洞");
            return;
        }
        if (selectedOption >= options.size()) selectedOption = 0;
        for (int i = 0; i < options.size(); i++) {
            final int idx = i;
            final Option opt = options.get(i);
            boolean sel = (i == selectedOption);
            TextView chip = new TextView(this);
            chip.setText(opt.title + "\n" + opt.desc
                    + (opt.available ? "" : "  · 当前内核未收录"));
            chip.setTextSize(10.5f);
            chip.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            chip.setIncludeFontPadding(false);
            chip.setLineSpacing(dp(2), 1f);
            chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            chip.setPadding(dp(12), dp(10), dp(12), dp(10));
            chip.setTextColor(!opt.available ? 0xFF6F8AA3
                    : (sel ? ACCENT : 0xFFC9DDEB));
            chip.setBackground(sel
                    ? roundedStroke(0xFF123347, 12, ACCENT)
                    : roundedStroke(0xFF15293B, 12, 0xFF27465E));
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (running) return;
                    selectedOption = idx;
                    refreshExploitUi();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.topMargin = dp(8);
            exploitRow.addView(chip, lp);
        }
        Option opt = options.get(selectedOption);
        exploitHint.setText(opt.available
                ? "当前选择：" + opt.title + " · " + opt.desc
                : "当前选择：" + opt.title + " 暂无当前内核 profile，请切换另一项");
    }

    private String readBootId() {
        FileInputStream in = null;
        try {
            in = new FileInputStream("/proc/sys/kernel/random/boot_id");
            byte[] b = new byte[80];
            int n = in.read(b);
            if (n <= 0) return "";
            return new String(b, 0, n).trim();
        } catch (Throwable t) {
            return "";
        } finally {
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
        }
    }

    private File copyAsset(String name, File dst) throws Exception {
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        InputStream in = getAssets().open(name);
        OutputStream out = new FileOutputStream(dst);
        try {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } finally {
            out.close();
            in.close();
        }
        return dst;
    }

    private String runUhidroot(String[] baseEnv, String profileAsset) throws Exception {
        File dir = new File(getExternalFilesDir(null), "uhidroot");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        copyAsset("uhidroot_tool", new File(dir, "tool"));
        copyAsset("late-load.sh", new File(dir, "late-load.sh"));
        copyAsset(profileAsset, new File(dir, "profile.json"));
        String work = "/data/local/tmp/cve99491_findn5";
        String logPath = "/data/local/tmp/cve99491_run.log";
        File runSh = new File(dir, "run.sh");
        String runText = "#!/system/bin/sh\n"
                + "cd " + work + " || exit 1\n"
                + "OUT=" + work + "/late-load.txt\n"
                + "export MGR_PKG='" + managerPkg + "'\n"
                + "export CVE99491_KSU_MANAGER='" + managerPkg + "'\n"
                + "export CVE99491_SPRAY_UDP=1\n"
                + "export CVE99491_KEEP_PERMISSIVE=1\n"
                + "export CVE99491_SHELL_CMD=\"OUT=" + work
                + "/late-load.txt sh " + work + "/late-load.sh\"\n"
                + "./tool --mode=real_cred --force-fire --spray 4096"
                + " --spread 4096 300 --profile ./profile.json --workdir "
                + work + "\n"
                + "echo TOOL_RC=$?\n";
        java.io.FileOutputStream fos = new java.io.FileOutputStream(runSh);
        try { fos.write(runText.getBytes("UTF-8")); } finally { fos.close(); }
        String src = dir.getAbsolutePath();
        /* Keep each Shizuku newProcess command short.  The old one-shot
         * deploy command was being cancelled with "Command cancelled by
         * user" before the tool ever started. */
        String[] preps = {
                "mkdir -p " + work,
                "cp '" + src + "/tool' " + work + "/tool",
                "cp '" + src + "/profile.json' " + work + "/profile.json",
                "cp '" + src + "/late-load.sh' " + work + "/late-load.sh",
                "cp '" + src + "/run.sh' " + work + "/run.sh",
                "chmod 755 " + work + "/tool " + work + "/late-load.sh "
                        + work + "/run.sh"
        };
        for (String pc : preps) {
            String out = "";
            for (int attempt = 0; attempt < 3; attempt++) {
                if (attempt > 0) Thread.sleep(500);
                out = Shz.exec(new String[]{"/system/bin/sh", "-c", pc},
                        baseEnv, "/");
                if (!out.contains("Command cancelled by user")) break;
            }
            if (out.contains("__ERR__") || !out.contains("__EXIT__0"))
                throw new Exception("99491 部署失败: " + out.trim());
        }
        String launch = "";
        String bg = "setsid sh " + work + "/run.sh </dev/null > " + logPath
                + " 2>&1 & sleep 1; echo UHIDROOT_STARTED";
        for (int attempt = 0; attempt < 3; attempt++) {
            if (attempt > 0) Thread.sleep(500);
            launch = Shz.exec(new String[]{"/system/bin/sh", "-c", bg},
                    baseEnv, "/");
            if (!launch.contains("Command cancelled by user")) break;
        }
        append("[*] 启动 99491: " + launch.trim());
        if (!launch.contains("UHIDROOT_STARTED"))
            throw new Exception("99491 启动失败: " + launch.trim());
        String last = "";
        for (int i = 0; i < 180; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 200 " + logPath + " 2>/dev/null"}, baseEnv, "/");
            if (!tail.contains("__ERR__") && !tail.trim().isEmpty())
                last = tail;
            if (tail.contains("TOOL_RC="))
                break;
        }
        return last;
    }

    private String runUar(String[] baseEnv, String profileAsset) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        File dir = new File(getExternalFilesDir(null), "cve143204");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        File exe = copyAsset("uar_op15", new File(dir, "uar"));
        File prof = copyAsset(profileAsset, new File(dir, "profile.json"));
        String work = "/data/local/tmp/cve143204";
        String logPath = "/data/local/tmp/cve143204.log";
        java.util.List<String> preps = new java.util.ArrayList<String>();
        preps.add("mkdir -p " + work);
        preps.add("cp '" + exe.getAbsolutePath() + "' " + work + "/uar");
        preps.add("cp '" + prof.getAbsolutePath() + "' " + work + "/profile.json");
        preps.add("chmod 755 " + work + "/uar");
        /* 143204 late-load needs /data/local/tmp/ksyms_raw.txt (link-time
         * symbols, one "addr name" per line; the exploit adds the KASLR
         * slide).  Only the 17.0.2.301 build ships one so far. */
        if ("profile_op15_171_cve143204.json".equals(profileAsset)) {
            File ksyms = copyAsset("ksyms_raw_op15_171.txt",
                    new File(dir, "ksyms_raw.txt"));
            preps.add("cp '" + ksyms.getAbsolutePath()
                    + "' /data/local/tmp/ksyms_raw.txt");
            preps.add("chmod 644 /data/local/tmp/ksyms_raw.txt");
        }
        for (String pc : preps) {
            String out = Shz.exec(new String[]{"/system/bin/sh", "-c", pc}, baseEnv, "/");
            if (out.contains("__ERR__") || !out.contains("__EXIT__0"))
                throw new Exception("143204 部署失败: " + out.trim());
        }
        String env = "UAR_MANAGER='" + managerPkg + "' CVE143204_PROFILE='" + work + "/profile.json'";
        String bg = "( " + env + " setsid '" + work + "/uar' --profile '" + work + "/profile.json'"
                + " </dev/null > " + logPath + " 2>&1;"
                + " echo UAR_RC=$? >> " + logPath + " ) & sleep 1; echo UAR_STARTED";
        String launch = Shz.exec(new String[]{"/system/bin/sh", "-c", bg}, baseEnv, "/");
        append("[*] 启动 143204: " + launch.trim());
        if (!launch.contains("UAR_STARTED"))
            throw new Exception("143204 启动失败: " + launch.trim());
        String last = "";
        for (int i = 0; i < 180; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 240 " + logPath + " 2>/dev/null"}, baseEnv, "/");
            if (!tail.contains("__ERR__") && !tail.trim().isEmpty()) last = tail;
            if (tail.contains("UAR_RC=") || tail.contains("GATE_FAIL")
                    || tail.contains("LEAK_FAIL")
                    || tail.contains("LATE_LOAD_END")) break;
        }
        return last;
    }

    /** CVE-2026-143204, 6.18.21 UMH chain (profile driven). */
    private String runUar61821(String[] baseEnv, String profileAsset) throws Exception {
        File dir = new File(getExternalFilesDir(null), "cve143204_61821");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        File exe = copyAsset("uar61821", new File(dir, "uar61821"));
        File helper = copyAsset("umh_ksu_helper", new File(dir, "umh_ksu_helper"));
        File prof = copyAsset(profileAsset, new File(dir, "profile.json"));
        String work = "/data/local/tmp/cve143204_61821";
        String logPath = "/data/local/tmp/cve143204_61821.log";
        String[] preps = {
                "mkdir -p " + work,
                "cp '" + exe.getAbsolutePath() + "' " + work + "/uar61821",
                "cp '" + helper.getAbsolutePath() + "' " + work + "/umh_ksu_helper",
                "cp '" + prof.getAbsolutePath() + "' " + work + "/profile.json",
                "chmod 755 " + work + "/uar61821 " + work + "/umh_ksu_helper"
        };
        for (String pc : preps) {
            String out = Shz.exec(new String[]{"/system/bin/sh", "-c", pc}, baseEnv, "/");
            if (out.contains("__ERR__") || !out.contains("__EXIT__0"))
                throw new Exception("143204-61821 部署失败: " + out.trim());
        }
        String env = "UAR_MANAGER='" + managerPkg + "' UAR_KSU_PKG='" + managerPkg + "'"
                + " GATE_ATTEMPTS=8"
                + " CVE143204_PROFILE='" + work + "/profile.json'";
        String bg = "( " + env + " setsid '" + work + "/uar61821'"
                + " --profile '" + work + "/profile.json'"
                + " --helper '" + work + "/umh_ksu_helper'"
                + " --marker '" + work + "/ksu_marker.txt'"
                + " </dev/null > " + logPath + " 2>&1;"
                + " echo UAR_RC=$? >> " + logPath + " ) & sleep 1; echo UAR_STARTED";
        String launch = Shz.exec(new String[]{"/system/bin/sh", "-c", bg}, baseEnv, "/");
        append("[*] 启动 143204-61821: " + launch.trim());
        if (!launch.contains("UAR_STARTED"))
            throw new Exception("143204-61821 启动失败: " + launch.trim());
        String last = "";
        for (int i = 0; i < 420; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 240 " + logPath + " 2>/dev/null"}, baseEnv, "/");
            if (!tail.contains("__ERR__") && !tail.trim().isEmpty()) last = tail;
            if (tail.contains("UAR_RC=") || tail.contains("PAUSE_RETAIN")
                    || tail.contains("KEEPER_UNAVAILABLE")
                    || tail.contains("PROFILE_LOAD_FAILED")
                    || tail.contains("PROFILE_RUNTIME_FAILED")
                    || tail.contains("UMH_HELPER_DONE")
                    || tail.contains("UAR_DONE_EXIT")) break;
        }
        return last;
    }

    private String runGhostlock(String[] baseEnv) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        File dir = new File(getExternalFilesDir(null), "ghostlock49");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        File profile = copyAsset("profile_pcam00_4.9.227.priv1",
                new File(dir, "profile.priv1"));
        String work = "/data/local/tmp/ghostlock49";
        String logPath = "/data/local/tmp/ghostlock49.log";
        String ksuLog = "/data/local/tmp/ghostlock49_ksu.log";
        String ksud = "";
        try {
            ksud = getPackageManager().getApplicationInfo(managerPkg, 0)
                    .nativeLibraryDir + "/libksud.so";
        } catch (Throwable ignored) {}
        String[] preps = {
                "mkdir -p " + work,
                "cp '" + profile.getAbsolutePath() + "' " + work + "/profile.priv1",
                "chmod 644 " + work + "/profile.priv1"
        };
        for (String pc : preps) {
            String out = Shz.exec(new String[]{"/system/bin/sh", "-c", pc}, baseEnv, "/");
            if (out.contains("__ERR__") || !out.contains("__EXIT__0"))
                throw new Exception("GhostLock 4.9 部署失败: " + out.trim());
        }
        String env = "LSPRIVILEGE_HOME='" + work + "' LSPRIVILEGE_KSU_LOG='" + ksuLog + "'";
        if (!ksud.isEmpty()) env += " LSPRIVILEGE_KSUD='" + ksud + "'";
        String bg = "( " + env + " setsid '" + nativeDir + "/libghostlock49.so'"
                + " --load-prebuilt-profile '" + work + "/profile.priv1'"
                + " </dev/null > " + logPath + " 2>&1;"
                + " echo GHOSTLOCK49_RC=$? >> " + logPath + " ) & sleep 1; echo GHOSTLOCK49_STARTED";
        String launch = Shz.exec(new String[]{"/system/bin/sh", "-c", bg}, baseEnv, "/");
        append("[*] 启动 GhostLock 4.9: " + launch.trim());
        if (!launch.contains("GHOSTLOCK49_STARTED"))
            throw new Exception("GhostLock 4.9 启动失败: " + launch.trim());
        String last = "";
        for (int i = 0; i < 180; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 240 " + logPath + " 2>/dev/null"}, baseEnv, "/");
            if (!tail.contains("__ERR__") && !tail.trim().isEmpty()) last = tail;
            if (tail.contains("GHOSTLOCK49_RC=")) break;
        }
        return last;
    }

    private String runTimer(String[] baseEnv) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        String logPath = "/data/local/tmp/timer98260.log";
        String mgrKsu = "";
        try {
            mgrKsu = getPackageManager()
                    .getApplicationInfo(managerPkg, 0).nativeLibraryDir
                    + "/libksud.so";
        } catch (Throwable ignored) {}
        String[] ksrc = { mgrKsu };
        for (String ks : ksrc) {
            if (ks.isEmpty()) continue;
            String out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cp '" + ks + "' /data/local/tmp/ksud; chmod 755 "
                    + "/data/local/tmp/ksud 2>/dev/null"}, baseEnv, "/");
            if (out.contains("__EXIT__0")) break;
        }
        String cmd = "rm -f " + logPath + "; cd " + nativeDir
                + " && MGR_PKG=" + managerPkg
                + " setsid ./libtimer98260.so fake </dev/null > " + logPath
                + " 2>&1 & sleep 1; echo TIMER_STARTED";
        String out = Shz.exec(new String[]{"/system/bin/sh", "-c", cmd}, baseEnv, "/");
        StringBuilder sb = new StringBuilder(out);
        /* The chain sprays and retries plants; on slower devices it needs more
         * than the old 120s budget, and "plant finished" is not the same as
         * "module loaded". */
        for (int i = 0; i < 180; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 200 " + logPath + " 2>/dev/null"}, baseEnv, "/");
            boolean done = tail.contains("KSU_LOADED")
                    || tail.contains("KSU_MISSING")
                    || tail.contains("ROOT_SHELL_OK")
                    || tail.contains("child report uid=")
                    || tail.contains("su works via")
                    || tail.contains("no working su")
                    || tail.contains("base calibration failed")
                    || tail.contains("cred leak failed")
                    || tail.contains("kernel mismatch")
                    || tail.contains("cred leak failed")
                    || tail.contains("child report missing")
                    || tail.contains("parking without reap")
                    || tail.contains("stage selinux failed")
                    || tail.contains("stage fake_cred failed")
                    || tail.contains("not supported");
            if (done) {
                sb.append(tail);
                return sb.toString();
            }
            if (i > 0 && i % 15 == 0) {
                append("[*] Timer 仍在执行，已等待 " + (i * 2) + " 秒…");
            }
            if (i == 179) sb.append(tail);
        }
        return sb.toString();
    }

    private long currentVersionCode() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.getLongVersionCode();
        } catch (Throwable t) {
            return 0;
        }
    }

    private String fetchText(String url) {
        return fetchText(url, 5000, 8000);
    }

    private String fetchText(String url, int connectMs, int readMs) {
        HttpURLConnection c = null;
        try {
            URL u = new URL(url + (url.contains("?") ? "&" : "?") + "t=" + System.currentTimeMillis());
            c = (HttpURLConnection) u.openConnection();
            c.setConnectTimeout(connectMs);
            c.setReadTimeout(readMs);
            c.setInstanceFollowRedirects(true);
            c.setRequestProperty("User-Agent", "OplusRoot-Update/1.0");
            c.setRequestProperty("Cache-Control", "no-cache");
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) return null;
            BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
            r.close();
            return sb.toString();
        } catch (Throwable t) {
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static String findFirst(String src, String regex) {
        if (src == null) return null;
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex).matcher(src);
            return m.find() ? m.group(1) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String httpGetText(String url, String referer,
                                      int connectMs, int readMs) throws Exception {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(connectMs);
            c.setReadTimeout(readMs);
            c.setInstanceFollowRedirects(true);
            c.setRequestProperty("User-Agent", LANZOU_UA);
            c.setRequestProperty("Accept", "text/html,application/xhtml+xml,*/*");
            if (referer != null) c.setRequestProperty("Referer", referer);
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) throw new java.io.IOException("HTTP " + code);
            java.io.InputStream in = c.getInputStream();
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            return new String(bo.toByteArray(), "UTF-8");
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static String httpPostForm(String url, String body, String referer,
                                       int connectMs, int readMs) throws Exception {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(connectMs);
            c.setReadTimeout(readMs);
            c.setInstanceFollowRedirects(true);
            c.setDoOutput(true);
            c.setRequestMethod("POST");
            c.setRequestProperty("User-Agent", LANZOU_UA);
            c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            if (referer != null) c.setRequestProperty("Referer", referer);
            c.setRequestProperty("X-Requested-With", "XMLHttpRequest");
            byte[] out = body.getBytes("UTF-8");
            c.setFixedLengthStreamingMode(out.length);
            java.io.OutputStream os = c.getOutputStream();
            os.write(out);
            os.close();
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) throw new java.io.IOException("HTTP " + code);
            java.io.InputStream in = c.getInputStream();
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            return new String(bo.toByteArray(), "UTF-8");
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static int[] parseVersionParts(String v) {
        int[] r = new int[]{0, 0, 0};
        if (v == null) return r;
        int dash = v.indexOf('-');
        String s = dash >= 0 ? v.substring(0, dash) : v;
        String[] p = s.split("\\.");
        for (int i = 0; i < 3 && i < p.length; i++) {
            String digits = p[i].replaceAll("[^0-9]", "");
            try { r[i] = Integer.parseInt(digits); } catch (Throwable ignored) {}
        }
        return r;
    }

    private static int compareVersionNames(String a, String b) {
        int[] x = parseVersionParts(a), y = parseVersionParts(b);
        for (int i = 0; i < 3; i++) {
            if (x[i] != y[i]) return x[i] < y[i] ? -1 : 1;
        }
        if (a == null) return b == null ? 0 : -1;
        if (b == null) return 1;
        return a.compareTo(b);
    }

    private static String parseJsVar(String html, String name) {
        return findFirst(html, "var\\s+" + java.util.regex.Pattern.quote(name)
                + "\\s*=\\s*'([^']*)'");
    }

    /* Lanzou randomises the names of the two JS variables that hold the
     * filemoreajax t/k nonce on every page load (e.g. ibfbhx/_hdnjq became
     * ibhgnp/_hfspi). Resolve them through the object literal that uses
     * them, with an inline-literal fallback. */
    private static String resolveLanzouParam(String html, String key) {
        String v = findFirst(html, "'" + key + "'\\s*:\\s*'([^']*)'");
        if (v != null) return v;
        String var = findFirst(html,
                "'" + key + "'\\s*:\\s*([A-Za-z_$][A-Za-z0-9_$]*)");
        if (var != null) return parseJsVar(html, var);
        return null;
    }

    private String fetchLanzouLatestName(String folder) throws Exception {
        folder = folder.trim();
        java.net.URL fu = new java.net.URL(folder);
        String host = fu.getProtocol() + "://" + fu.getHost()
                + (fu.getPort() > 0 ? ":" + fu.getPort() : "");
        String html = httpGetText(folder, null, 6000, 9000);
        String t = resolveLanzouParam(html, "t");
        String k = resolveLanzouParam(html, "k");
        String fid = findFirst(html, "filemoreajax\\.php\\?file=([0-9]+)");
        if (fid == null) fid = findFirst(html, "'fid'\\s*:\\s*([0-9]+)");
        String uid = resolveLanzouParam(html, "uid");
        String puid = resolveLanzouParam(html, "puid");
        if (t == null || k == null || fid == null || uid == null || puid == null) {
            throw new java.io.IOException("蓝奏文件夹页面解析失败");
        }
        String body = "lx=2&fid=" + fid + "&uid=" + java.net.URLEncoder.encode(uid, "UTF-8")
                + "&puid=" + java.net.URLEncoder.encode(puid, "UTF-8")
                + "&pg=1&rep=0&t=" + t + "&k=" + k + "&up=1&vip=1&webfoldersign=";
        String list = httpPostForm(host + "/filemoreajax.php?file=" + fid, body,
                folder, 6000, 9000);
        JSONObject jo = new JSONObject(list);
        JSONArray arr = jo.optJSONArray("text");
        if (arr == null) throw new java.io.IOException("蓝奏文件列表为空");
        String best = null;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String name = o.optString("name_all", "");
            if (!name.startsWith("Oplus Root_") || !name.endsWith(".apk")) continue;
            String v = name.substring("Oplus Root_".length(), name.length() - 4);
            if (best == null || compareVersionNames(v, best) > 0) best = v;
        }
        return best;
    }

    /* Used only after Lanzou reports a newer version: fetch a single
     * matching update.json to borrow its release notes/mirrors. The
     * up-to-date path still never touches update.json. */
    private JSONObject fetchUpdateMetaForVersion(final String versionName) {
        java.util.concurrent.ExecutorService pool =
                java.util.concurrent.Executors.newFixedThreadPool(UPDATE_URLS.length);
        java.util.concurrent.ExecutorCompletionService<String> done =
                new java.util.concurrent.ExecutorCompletionService<String>(pool);
        for (final String url : UPDATE_URLS) {
            done.submit(new java.util.concurrent.Callable<String>() {
                @Override public String call() { return fetchText(url, 1500, 2000); }
            });
        }
        JSONObject match = null;
        long deadline = System.currentTimeMillis() + 2800;
        for (int i = 0; i < UPDATE_URLS.length; i++) {
            long remain = deadline - System.currentTimeMillis();
            if (remain <= 0) break;
            try {
                java.util.concurrent.Future<String> f =
                        done.poll(remain, java.util.concurrent.TimeUnit.MILLISECONDS);
                if (f == null) break;
                String body = f.get();
                if (body == null) continue;
                JSONObject o = new JSONObject(body);
                if (versionName.equals(o.optString("versionName", ""))) {
                    match = o;
                    break;
                }
            } catch (Throwable ignored) {
            }
        }
        pool.shutdownNow();
        return match;
    }

    private static String lanzouFinalFromPage(String html) {
        String u = findFirst(html,
                "window\\.location\\.href\\s*=\\s*\"([^\"]+)\"");
        if (u == null)
            u = findFirst(html,
                    "window\\.location\\.href\\s*=\\s*'([^']+)'");
        if (u == null)
            u = findFirst(html, "id=\"ding\"[^>]*href=\"([^\"]+)\"");
        if (u == null)
            u = findFirst(html, "href=\"([^\"]+\\.apk[^\"]*)\"");
        return u == null ? null : u.replace("&amp;", "&");
    }

    /* 新版蓝奏 /tp/<id>?webtp=... 中间页会动态拼出
     *   vkjxld + hyggid + lanosso
     * 并在返回页里放 window.location.href / a.apk 直链。 */
    private String resolveLanzouTp(String tpUrl, String referer, String host)
            throws Exception {
        String tp = "";
        try {
            tp = httpGetText(tpUrl, referer, 8000, 12000);
        } catch (Throwable t) {
            return null;
        }
        String f = lanzouFinalFromPage(tp);
        if (f != null) return f;
        String hyggid = findFirst(tp, "var\\s+hyggid\\s*=\\s*'([^']*)'");
        if (hyggid == null) return null;
        java.util.ArrayList<String> bases = new java.util.ArrayList<String>();
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("vkjxld\\s*=\\s*'([^']*)'").matcher(tp);
        while (m.find()) {
            String b = m.group(1);
            if (b != null && !b.isEmpty() && !bases.contains(b))
                bases.add(b);
        }
        if (bases.isEmpty()) return null;
        java.util.Collections.reverse(bases);
        String[] sufs = {"&lanosso2", ""};
        String last = null;
        for (String b : bases) {
            for (String sfx : sufs) {
                String cand = b + hyggid + sfx;
                try {
                    String mid = httpGetText(cand, tpUrl, 6000, 10000);
                    String ff = lanzouFinalFromPage(mid);
                    if (ff != null) return ff;
                    last = cand;
                } catch (Throwable ignored) {
                }
            }
        }
        return last;
    }

    private String resolveLanzou(String folder, String versionName) throws Exception {
        folder = folder.trim();
        java.net.URL fu = new java.net.URL(folder);
        String host = fu.getProtocol() + "://" + fu.getHost()
                + (fu.getPort() > 0 ? ":" + fu.getPort() : "");
        String html = httpGetText(folder, null, 8000, 12000);
        String t = resolveLanzouParam(html, "t");
        String k = resolveLanzouParam(html, "k");
        String fid = findFirst(html, "filemoreajax\\.php\\?file=([0-9]+)");
        if (fid == null) fid = findFirst(html, "'fid'\\s*:\\s*([0-9]+)");
        String uid = resolveLanzouParam(html, "uid");
        String puid = resolveLanzouParam(html, "puid");
        if (t == null || k == null || fid == null || uid == null || puid == null) {
            throw new java.io.IOException("蓝奏文件夹页面解析失败");
        }
        String body = "lx=2&fid=" + fid + "&uid=" + java.net.URLEncoder.encode(uid, "UTF-8")
                + "&puid=" + java.net.URLEncoder.encode(puid, "UTF-8")
                + "&pg=1&rep=0&t=" + t + "&k=" + k + "&up=1&vip=1&webfoldersign=";
        String list = httpPostForm(host + "/filemoreajax.php?file=" + fid, body,
                folder, 8000, 12000);
        JSONObject jo = new JSONObject(list);
        JSONArray arr = jo.optJSONArray("text");
        if (arr == null) throw new java.io.IOException("蓝奏文件列表为空");
        String want = "Oplus Root_" + versionName + ".apk";
        String fileId = null;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String name = o.optString("name_all", "");
            if (name.equals(want)) {
                fileId = o.optString("id", "");
                break;
            }
        }
        if (fileId == null || fileId.isEmpty()) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String name = o.optString("name_all", "");
                if (name.contains(versionName) && name.endsWith(".apk")) {
                    fileId = o.optString("id", "");
                    break;
                }
            }
        }
        if (fileId == null || fileId.isEmpty()) {
            throw new java.io.IOException("蓝奏文件夹中找不到 " + want);
        }
        String filePage = host + "/" + fileId;
        String page = httpGetText(filePage, folder, 8000, 12000);
        String finalUrl = null;
        /* 2026-12 新版文件页: <script> link.href = '/tp/<id>?webtp=...' </script> */
        String tpPath = findFirst(page,
                "\\.href\\s*=\\s*['\"](/tp/[^'\"]+)['\"]");
        if (tpPath != null) {
            String tpUrl = tpPath.startsWith("http") ? tpPath : host + tpPath;
            finalUrl = resolveLanzouTp(tpUrl, filePage, host);
        }
        if (finalUrl == null) {
            /* 旧页面: var urlpt + var link */
            String urlpt = findFirst(page, "var urlpt = '([^']+)'");
            String link = findFirst(page, "var link = '([^']+)'");
            if (urlpt != null && link != null) {
                try {
                    String mid = httpGetText(urlpt + link, filePage, 8000, 15000);
                    finalUrl = lanzouFinalFromPage(mid);
                } catch (Throwable ignored) {
                }
            }
        }
        if (finalUrl == null) throw new java.io.IOException("蓝奏文件页解析失败");
        return finalUrl;
    }

    /* Remove downloaded update APKs once they are older than 24h. Runs from
     * the daily alarm receiver and as a 24h-gated check when the app is
     * opened; a freshly downloaded file is never touched immediately. */
    static void cleanupOldUpdateApks(Context context, boolean fromAlarm) {
        try {
            android.content.SharedPreferences sp = context.getSharedPreferences(
                    "oplus_root", Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            long day = 24L * 60L * 60L * 1000L;
            long last = sp.getLong("update_cleanup_at", 0L);
            if (!fromAlarm && now - last < day) return;
            File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            int deleted = 0;
            if (dir != null && dir.isDirectory()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        String n = f.getName().toLowerCase();
                        if (!n.endsWith(".apk")) continue;
                        if (now - f.lastModified() >= day && f.delete()) deleted++;
                    }
                }
            }
            sp.edit().putLong("update_cleanup_at", now).apply();
        } catch (Throwable ignored) {
        }
    }

    static void scheduleUpdateCleanup(Context context) {
        try {
            android.app.AlarmManager am = (android.app.AlarmManager)
                    context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            long day = 24L * 60L * 60L * 1000L;
            Intent i = new Intent(context, UpdateCleanupReceiver.class);
            android.app.PendingIntent pi = android.app.PendingIntent.getBroadcast(
                    context, 9071, i, android.app.PendingIntent.FLAG_UPDATE_CURRENT
                            | android.app.PendingIntent.FLAG_IMMUTABLE);
            am.setInexactRepeating(android.app.AlarmManager.RTC,
                    System.currentTimeMillis() + day, day, pi);
        } catch (Throwable ignored) {
        }
    }

    private void toastOnUi(final String msg) {
        ui.post(new Runnable() {
            @Override public void run() {
                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkForUpdates(final boolean silent) {
        if (updateChecking) {
            if (!silent) toastOnUi("正在检查更新，请稍候…");
            return;
        }
        updateChecking = true;
        if (!silent) {
            updateBtn.setText("检查中…");
            append("[update] 正在检查更新…");
            toastOnUi("正在检查更新…");
        }
        new Thread(new Runnable() {
            @Override public void run() {
                final long current = currentVersionCode();
                String cn = "";
                try {
                    cn = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                } catch (Throwable ignored) {}
                final String curName = cn;

                /* 1) Lanzou folder first: its filenames are authoritative when
                 * reachable, so a successful listing returns immediately
                 * without aggregating any update.json mirrors. */
                String lan = null;
                String lanErr = null;
                try {
                    lan = fetchLanzouLatestName(LANZOU_FOLDER_DEFAULT);
                } catch (Throwable t) {
                    lanErr = t.toString();
                }
                if (lan != null) {
                    final String finalLan = lan;
                    /* 版本名大小并不代表 versionCode：测试版 2.73-test(174)
                     * 比正式版 2.53-multi(175) 的版本名大，却更旧。
                     * 只有蓝奏云版本名更高时才直接弹更新；否则继续走
                     * update.json 的 versionCode 判定。 */
                    boolean lanNewer = compareVersionNames(finalLan, curName) > 0;
                    JSONObject meta = null;
                    if (lanNewer) {
                        meta = fetchUpdateMetaForVersion(finalLan);
                    }
                    final JSONObject finalMeta = meta;
                    if (lanNewer) {
                        ui.post(new Runnable() {
                            @Override public void run() {
                                updateChecking = false;
                                updateBtn.setText("检查更新");
                                if (!silent) append("[update] 蓝奏云最新版本: " + finalLan);
                                try {
                                    JSONObject j = new JSONObject();
                                    j.put("versionName", finalLan);
                                    j.put("lanzou", LANZOU_FOLDER_DEFAULT);
                                    if (finalMeta != null) {
                                        String n = finalMeta.optString("notes", "");
                                        if (n.length() > 0) j.put("notes", n);
                                        String apk = finalMeta.optString("apk", "");
                                        if (apk.length() > 0) j.put("apk", apk);
                                        JSONArray ms = finalMeta.optJSONArray("mirrors");
                                        if (ms != null) j.put("mirrors", ms);
                                    }
                                    showUpdateDialog(j);
                                } catch (Throwable ignored) {}
                            }
                        });
                        return;
                    }
                    if (!silent) append("[update] 蓝奏云最新版本: " + finalLan
                            + "，版本名不高于当前 " + curName + "，改用 versionCode 判定");
                }
                if (lan == null && !silent) {
                    append("[update] 蓝奏云不可用，回退 update.json: "
                            + (lanErr != null ? lanErr : "文件夹中没有 Oplus Root_*.apk"));
                }

                /* 2) Fallback: only now query and aggregate update.json. */
                JSONObject best = null;
                long bestCode = -1;
                java.util.concurrent.ExecutorService pool =
                        java.util.concurrent.Executors.newFixedThreadPool(UPDATE_URLS.length);
                java.util.concurrent.ExecutorCompletionService<String> done =
                        new java.util.concurrent.ExecutorCompletionService<String>(pool);
                for (final String url : UPDATE_URLS) {
                    done.submit(new java.util.concurrent.Callable<String>() {
                        @Override public String call() { return fetchText(url, 2000, 2800); }
                    });
                }
                /* Different mirrors can serve different cached update.json
                 * versions.  Wait for every mirror (up to the deadline) and
                 * pick the highest versionCode. */
                long deadline = System.currentTimeMillis() + 5000;
                int received = 0;
                for (int i = 0; i < UPDATE_URLS.length; i++) {
                    long remain = deadline - System.currentTimeMillis();
                    if (remain <= 0) break;
                    try {
                        java.util.concurrent.Future<String> f =
                                done.poll(remain, java.util.concurrent.TimeUnit.MILLISECONDS);
                        if (f == null) break;
                        received++;
                        String body = f.get();
                        if (body == null) continue;
                        JSONObject o = new JSONObject(body);
                        long code = o.optLong("versionCode", 0);
                        if (code > bestCode) {
                            best = o;
                            bestCode = code;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (received > 0 && best != null && !silent) {
                    append("[update] 已汇总 " + received + " 个更新源，最高版本 "
                            + best.optString("versionName", "") + " (" + bestCode + ")");
                }
                pool.shutdownNow();
                final JSONObject result = best;
                final long resultCode = bestCode;
                ui.post(new Runnable() {
                    @Override public void run() {
                        updateChecking = false;
                        updateBtn.setText("检查更新");
                        if (result == null) {
                            if (!silent) {
                                append("[update] 检查更新失败，GitHub 与中转站均无响应。");
                                toastOnUi("检查更新失败，请检查网络");
                            }
                            return;
                        }
                        if (resultCode <= current) {
                            if (!silent) {
                                append("[update] 当前已是最新版本: "
                                        + result.optString("versionName", "")
                                        + " (" + current + ")");
                                toastOnUi("当前已是最新版本");
                            }
                            return;
                        }
                        if (!silent) {
                            append("[update] 最新版本: " + result.optString("versionName", "")
                                    + "（update.json）");
                        }
                        showUpdateDialog(result);
                    }
                });
            }
        }).start();
    }

    private static String cleanUpdateNotes(String notes) {
        if (notes == null) return "";
        String n = notes.replace("\r\n", "\n").replace('\r', '\n').trim();
        String[] lines = n.split("\n");
        StringBuilder sb = new StringBuilder();
        boolean inAuto = false;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.startsWith("本次自动构建")) { inAuto = true; continue; }
            if (inAuto) continue;
            if (line.startsWith("# ")) continue;
            sb.append(lines[i]).append('\n');
        }
        return sb.toString().trim();
    }

    private TextView dialogButton(String text, int textColor, int fill, boolean primary) {
        TextView b = new TextView(this);
        b.setText(text);
        b.setTextSize(15f);
        b.setTextColor(textColor);
        b.setGravity(android.view.Gravity.CENTER);
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        b.setBackground(rounded(fill, 14));
        b.setClickable(true);
        b.setFocusable(true);
        if (primary) b.setTypeface(null, android.graphics.Typeface.BOLD);
        return b;
    }

    private void showUpdateDialog(final JSONObject info) {
        final String versionName = info.optString("versionName", "新版本");
        final String notes = cleanUpdateNotes(info.optString("notes", ""));
        final List<String> urls = new ArrayList<String>();
        String apk = info.optString("apk", "");
        if (apk.length() > 0) urls.add(apk);
        JSONArray mirrors = info.optJSONArray("mirrors");
        if (mirrors != null) {
            for (int i = 0; i < mirrors.length(); i++) {
                String m = mirrors.optString(i, "");
                if (m.length() > 0 && !urls.contains(m)) urls.add(m);
            }
        }
        String lanzou = info.optString("lanzou", "");
        if (lanzou == null || lanzou.trim().isEmpty()) lanzou = LANZOU_FOLDER_DEFAULT;
        if (!lanzou.trim().isEmpty()) {
            urls.add(0, "lanzou:" + lanzou.trim() + "|" + versionName);
        }
        if (urls.isEmpty()) {
            toastOnUi("更新信息缺少下载地址");
            return;
        }
        String curVer = "";
        try {
            curVer = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Throwable ignored) {}

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(22), dp(22), dp(18));
        box.setBackground(roundedStroke(CARD, 22, CARD_STROKE));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView title = label("发现新版本", 21f, TEXT);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView ver = label(versionName, 12f, ACCENT);
        ver.setTypeface(null, android.graphics.Typeface.BOLD);
        ver.setPadding(dp(10), dp(4), dp(10), dp(4));
        ver.setBackground(rounded(0xFF173B34, 20));
        top.addView(ver);
        box.addView(top);

        TextView cur = label("当前版本 " + curVer, 12f, MUTED);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(8);
        box.addView(cur, clp);

        View div = new View(this);
        div.setBackgroundColor(0xFF1E3A52);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dlp.topMargin = dp(16);
        dlp.bottomMargin = dp(14);
        box.addView(div, dlp);

        TextView sec = label("更新内容", 12f, MUTED);
        box.addView(sec);

        TextView nt = new TextView(this);
        nt.setText(notes.isEmpty() ? "检测到新版本，是否下载更新？" : notes);
        nt.setTextSize(14f);
        nt.setTextColor(0xFFD6E6F5);
        nt.setLineSpacing(dp(4), 1.05f);
        /* Measure the rendered height: short changelogs expand in full with
         * no scroll container; only very long ones get a capped ScrollView. */
        int contentWidth = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f) - dp(44);
        if (contentWidth < dp(160)) contentWidth = dp(160);
        nt.measure(View.MeasureSpec.makeMeasureSpec(contentWidth, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int measured = nt.getMeasuredHeight();
        int maxNoteHeight = dp(320);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(8);
        if (measured > maxNoteHeight) {
            ScrollView sv = new ScrollView(this);
            sv.setFillViewport(false);
            sv.setVerticalScrollBarEnabled(true);
            sv.addView(nt, new android.view.ViewGroup.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            slp.height = maxNoteHeight;
            box.addView(sv, slp);
        } else {
            box.addView(nt, slp);
        }

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(18);
        final AlertDialog[] holder = new AlertDialog[1];
        TextView later = dialogButton("稍后", MUTED, 0xFF163047, false);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        blp.rightMargin = dp(10);
        row.addView(later, blp);
        TextView go = dialogButton("下载更新", 0xFF04201C, ACCENT, true);
        row.addView(go, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1.4f));
        box.addView(row, rlp);

        final AlertDialog dlg = new AlertDialog.Builder(this).setView(box).create();
        holder[0] = dlg;
        later.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                downloadUpdate(urls, versionName);
            }
        });
        dlg.show();
        try {
            Window w = dlg.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(
                        android.graphics.Color.TRANSPARENT));
                WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
                lp.copyFrom(w.getAttributes());
                lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
                lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private void downloadUpdate(final List<String> urls, final String versionName) {
        if (updating) return;
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(this, "请允许安装未知应用后重试", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        updating = true;
        updateBtn.setText("下载中…");
        append("[update] 开始下载 " + versionName + "，优先使用蓝奏云…");
        toastOnUi("开始下载更新");
        startDownload(urls, 0, versionName);
    }

    private void startDownload(final List<String> urls, final int index,
                               final String versionName) {
        if (index >= urls.size()) {
            updating = false;
            updateBtn.post(new Runnable() {
                @Override public void run() { updateBtn.setText("检查更新"); }
            });
            append("[update] 所有下载源均失败。");
            toastOnUi("更新下载失败，请检查网络或稍后重试");
            return;
        }
        final String url = urls.get(index);
        if (url.startsWith("lanzou:")) {
            append("[update] 正在解析蓝奏云文件夹…");
            new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        String spec = url.substring("lanzou:".length());
                        String folder = spec;
                        String ver = versionName;
                        int p = spec.lastIndexOf('|');
                        if (p > 0) {
                            folder = spec.substring(0, p);
                            ver = spec.substring(p + 1);
                        }
                        final String direct = resolveLanzou(folder, ver);
                        append("[update] 蓝奏云解析成功，开始下载");
                        ui.post(new Runnable() {
                            @Override public void run() {
                                enqueueDownload(direct, urls, index, versionName);
                            }
                        });
                    } catch (Throwable t) {
                        append("[update] 蓝奏云解析失败，尝试下一个源: " + t);
                        ui.post(new Runnable() {
                            @Override public void run() {
                                startDownload(urls, index + 1, versionName);
                            }
                        });
                    }
                }
            }).start();
            return;
        }
        enqueueDownload(url, urls, index, versionName);
    }

    private void enqueueDownload(final String url, final List<String> urls,
                                 final int index, final String versionName) {
        final DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        if (dm == null) {
            updating = false;
            toastOnUi("系统下载服务不可用");
            return;
        }
        long id;
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setTitle("Oplus Multi Root " + versionName);
            req.setDescription("正在下载 APK 更新");
            req.setMimeType("application/vnd.android.package-archive");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setAllowedOverMetered(true);
            req.setAllowedOverRoaming(false);
            req.addRequestHeader("User-Agent", LANZOU_UA);
            req.setDestinationInExternalFilesDir(MainActivity.this,
                    Environment.DIRECTORY_DOWNLOADS, "Oplus-Multi-Root-update.apk");
            id = dm.enqueue(req);
        } catch (Throwable t) {
            append("[update] 下载源失败，尝试下一个: " + t);
            startDownload(urls, index + 1, versionName);
            return;
        }
        final long downloadId = id;
        new Thread(new Runnable() {
            @Override public void run() {
                int lastPct = -1;
                for (int i = 0; i < 90; i++) {
                    try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
                    Cursor c = null;
                    try {
                        c = dm.query(new DownloadManager.Query().setFilterById(downloadId));
                        if (c != null && c.moveToFirst()) {
                            int status = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS));
                            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                                c.close();
                                updating = false;
                                append("[update] 下载完成，打开安装器。");
                                ui.post(new Runnable() {
                                    @Override public void run() {
                                        updateBtn.setText("检查更新");
                                        installDownloaded(dm, downloadId);
                                    }
                                });
                                return;
                            }
                            if (status == DownloadManager.STATUS_FAILED) {
                                c.close();
                                append("[update] 下载源失败，尝试下一个源。");
                                startDownload(urls, index + 1, versionName);
                                return;
                            }
                            int done = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                            int total = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                            if (total > 0) {
                                final int pct = Math.min(100, (int) (done * 100L / total));
                                if (pct != lastPct) {
                                    lastPct = pct;
                                    ui.post(new Runnable() {
                                        @Override public void run() {
                                            updateBtn.setText("下载 " + pct + "%");
                                        }
                                    });
                                }
                            }
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        if (c != null) c.close();
                    }
                }
                updating = false;
                updateBtn.post(new Runnable() {
                    @Override public void run() { updateBtn.setText("检查更新"); }
                });
                append("[update] 下载超时，尝试下一个源。");
                startDownload(urls, index + 1, versionName);
            }
        }).start();
    }

    private void installDownloaded(DownloadManager dm, long id) {
        Uri uri = dm.getUriForDownloadedFile(id);
        if (uri == null) {
            toastOnUi("找不到已下载的 APK");
            return;
        }
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(i);
        } catch (Throwable t) {
            toastOnUi("打开安装器失败，请到下载目录手动安装");
        }
    }

    /**
     * Dumps every chain log to a user-visible file.  The on-screen console only
     * keeps the tail, so this is the way to hand over a complete run.
     */
    private void exportRunLogs() {
        append("[log] 正在收集完整日志…");
        new Thread(new Runnable() {
            @Override public void run() {
                StringBuilder sb = new StringBuilder();
                sb.append("# Oplus Multi Root run log\n");
                sb.append("app=").append(getPackageName());
                try {
                    PackageInfo pi = getPackageManager()
                            .getPackageInfo(getPackageName(), 0);
                    sb.append(" version=").append(pi.versionName)
                      .append(" (").append(pi.versionCode).append(")");
                } catch (Throwable t) {
                    sb.append(" version=unknown");
                }
                sb.append('\n');
                sb.append("kernel=").append(release).append('\n');
                sb.append("manager=").append(managerLabel).append(" (").append(managerPkg).append(")\n");
                sb.append("device=").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                        .append(" / ").append(Build.DEVICE).append('\n');
                sb.append("name=").append(deviceName()).append('\n');
                sb.append("android=").append(Build.VERSION.RELEASE)
                        .append(" sdk=").append(Build.VERSION.SDK_INT).append('\n');
                sb.append("rom=").append(sysProp("ro.build.version.oplusrom", "unknown"))
                        .append('\n');
                sb.append("display=").append(Build.DISPLAY).append('\n');
                sb.append("incremental=").append(Build.VERSION.INCREMENTAL).append('\n');
                sb.append("fingerprint=").append(Build.FINGERPRINT).append("\n\n");
                String[] files = {
                        "/data/local/tmp/timer98260.log",
                        "/data/local/tmp/cve99491_findn5/tool.log",
                        "/data/local/tmp/cve99491_findn5/late-load.txt",
                        "/data/local/tmp/cve99491/tool.log",
                        "/data/local/tmp/cve99491/exp.log",
                        "/data/local/tmp/cve99491/exp2.log",
                        "/data/local/tmp/shark_ic.log",
                        "/data/local/tmp/shark_last.log",
                        "/data/local/tmp/ghostlock49.log",
                        "/data/local/tmp/ghostlock49_ksu.log",
                        "/data/local/tmp/cve143204.log",
                        "/data/local/tmp/cve99491_run.log",
                        "/data/local/tmp/cve143204_61821.log",
                };
                for (String f : files) {
                    sb.append("===== ").append(f).append(" =====\n");
                    String out;
                    try {
                        if (!Shz.ready()) {
                            out = "(Shizuku 未运行，跳过 /data/local/tmp 日志读取)";
                        } else {
                            out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                                    "cat " + f + " 2>&1 || echo '(missing)'"},
                                    new String[]{"PATH=/system/bin:/system/xbin", "HOME=/"}, "/");
                        }
                    } catch (Throwable t) {
                        out = "(error) " + t;
                    }
                    sb.append(out).append('\n');
                }
                try {
                    java.io.File wl = new java.io.File(getFilesDir(), "wadb.log");
                    if (wl.exists()) {
                        sb.append("===== app files/wadb.log =====\n");
                        java.io.FileInputStream fis = new java.io.FileInputStream(wl);
                        byte[] all = new byte[(int) wl.length()];
                        int n = fis.read(all);
                        fis.close();
                        if (n > 0) sb.append(new String(all, 0, n, "UTF-8")).append('\n');
                    }
                } catch (Throwable ignored) {}
                sb.append("===== app console =====\n").append(log);
                String path = null;
                String name = "oplus-root-" + new java.text.SimpleDateFormat(
                        "yyyyMMdd-HHmmss", java.util.Locale.US).format(new java.util.Date()) + ".txt";
                byte[] payload = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                /* Prefer the shared Download folder so the file shows up in any
                 * file manager; MediaStore is the only way to write there on
                 * Android 11+ without MANAGE_EXTERNAL_STORAGE. */
                try {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                    cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                            Environment.DIRECTORY_DOWNLOADS + "/OplusRootLogs");
                    Uri uri = getContentResolver().insert(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (uri != null) {
                        OutputStream os = getContentResolver().openOutputStream(uri);
                        if (os != null) {
                            os.write(payload);
                            os.close();
                            path = "Download/OplusRootLogs/" + name;
                        }
                    }
                } catch (Throwable t) {
                    append("[log] MediaStore 写入失败: " + t);
                }
                if (path == null) {
                    try {
                        File dir = new File(getExternalFilesDir(null), "logs");
                        if (!dir.exists()) dir.mkdirs();
                        File out = new File(dir, name);
                        FileOutputStream fos = new FileOutputStream(out);
                        fos.write(payload);
                        fos.close();
                        path = out.getAbsolutePath();
                    } catch (Throwable t) {
                        append("[log] 写入失败: " + t);
                    }
                }
                final String p = path;
                ui.post(new Runnable() {
                    @Override public void run() {
                        if (p == null) {
                            toastOnUi("导出失败");
                        } else {
                            append("[log] 已导出: " + p);
                            toastOnUi("日志已导出到 " + p);
                        }
                    }
                });
            }
        }).start();
    }

    private void startRun() {
        if (running) return;
        if (!Shz.ready()) {
            setStatus(CHIP_AMBER, "请先授权");
            append("[-] Shizuku 尚未授权，也未连接无线 ADB。");
            return;
        }
        if (match == null || options.isEmpty()) {
            setStatus(CHIP_RED, "内核未匹配");
            append("[-] 当前内核不在支持列表中: " + release);
            return;
        }
        String bootId = readBootId();
        String lastBoot = prefs.getString("last_boot", "");
        boolean same = !bootId.isEmpty() && bootId.equals(lastBoot);
        if (same && !sameBoot.isChecked()) {
            setStatus(CHIP_RED, "需重启后重试");
            append("[!] 本次开机已经执行过内核漏洞。请先重启手机，避免在已 armed 的内核上重复触发导致黄屏/panic。");
            append("    如已确认风险，可勾选“允许同一开机重复执行”后再试。");
            return;
        }
        final Option opt = options.get(selectedOption);
        if (!opt.available) {
            setStatus(CHIP_RED, "该漏洞未适配当前内核");
            append("[-] " + opt.title + " 在当前内核没有 profile，已阻止执行；请选择另一项可用漏洞。");
            return;
        }
        final String bid = bootId;
        String msg = "即将使用 " + opt.title + "（" + opt.desc + "）。\n\n"
                + "请确认：刚重启不久、本开机未执行过其他内核漏洞、已安装 KernelSU 管理器并通过 Shizuku 授权。\n\n"
                + "失败可能导致黄屏、重启或内核 panic。若某个漏洞曾黄屏/重启，重启后请改选另一个可用漏洞。";
        new AlertDialog.Builder(this)
                .setTitle("开始前确认")
                .setMessage(msg)
                .setNegativeButton("取消", null)
                .setPositiveButton("继续提权", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        beginRun(opt, bid);
                    }
                })
                .show();
    }

    private void beginRun(final Option opt, final String bootId) {
        if (running) return;
        running = true;
        runBtn.setEnabled(false);
        checkBtn.setEnabled(false);
        permBtn.setEnabled(false);
        runBtn.setAlpha(0.55f);
        busy.setVisibility(View.VISIBLE);
        setStatus(CHIP_AMBER, "正在提权…");
        new Thread(new Runnable() {
            @Override public void run() {
                boolean ok = false;
                boolean marked = false;
                try {
                    String nativeDir = getApplicationInfo().nativeLibraryDir;
                    String filesDir = getFilesDir().getAbsolutePath();
                    String[] baseEnv = {
                            "PATH=/system/bin:/system/xbin:/data/adb/ksu/bin",
                            "HOME=/"
                    };
                    String pm = Shz.exec(new String[]{"/system/bin/sh", "-c",
                            "pm path " + managerPkg}, baseEnv, "/");
                    if (!pm.contains("package:")) {
                        append("[-] 未安装所选管理器: " + managerLabel + " (" + managerPkg + ")");
                        return;
                    }

                    prefs.edit()
                            .putString("last_boot", bootId)
                            .putString("last_exploit", opt.id)
                            .putString("last_result", "started")
                            .apply();
                    marked = true;

                    String chainOut = "";
                    if ("uhidroot".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + " · " + opt.desc);
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 99491 标定链…");
                        chainOut = runUhidroot(baseEnv, opt.lib);
                        append(chainOut);
                    } else if ("timer".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + " · " + opt.desc);
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 Timer 引擎，最长等待 360 秒…");
                        chainOut = runTimer(baseEnv);
                        append(chainOut);
                    } else if ("ghostlock".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + " · " + opt.desc);
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 GhostLock 4.9 引擎，最长等待 360 秒…");
                        chainOut = runGhostlock(baseEnv);
                        append(chainOut);
                    } else if ("uar".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + " · " + opt.desc);
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 CVE-2026-143204 实验链，最长等待 360 秒…");
                        chainOut = runUar(baseEnv, opt.arg);
                        append(chainOut);
                    } else if ("uar61821".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + " · " + opt.desc);
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 CVE-2026-143204 (6.18 UMH) 实验链，最长等待 360 秒…");
                        chainOut = runUar61821(baseEnv, opt.arg);
                        append(chainOut);
                    } else {
                        List<String> env = new ArrayList<String>();
                        env.add("PATH=/system/bin:/system/xbin:/data/adb/ksu/bin");
                        env.add("HOME=/");
                        env.add("PYB110_DIR=" + nativeDir);
                        env.add("PYB110_MANAGER=" + managerName);
                        env.add("PYB110_MANAGER_PKG=" + managerPkg);
                        env.add("PYB110_LATE_LOAD=1");
                        env.add("PYB110_UNLOAD_GUARD=1");
                        env.add("PYB110_GATE=0");
                        env.add("PYB110_SOFT_REBOOT=0");
                        env.add("PYB110_DISABLE_ANTIROOT=1");
                        env.add("PYB110_SUSFS=0");
                        env.add("PYB110_VFS=0");
                        env.add("PYB110_UNIVERSAL=0");
                        env.add("PYB110_UNIVERSAL_KSUD=" + nativeDir + "/libksud_universal.so");
                        env.add("PYB110_FILES_DIR=" + filesDir);
                        env.add("PYB110_SUSFS_KO=" + nativeDir + "/libsusfs_guard_lkm_612.so");
                        env.add("PYB110_VFS_KO=" + nativeDir + "/libhybridmount.so");
                        env.add("IC_LOG_PATH=/data/local/tmp/shark_ic.log");
                        if ("yes".equals(opt.payload)) {
                            env.add("PAYLOAD_CMD=sh /data/local/tmp/ksu_stage.sh " + managerPkg);
                        }
                        boolean gf957 = release.contains("gf957accaf563")
                                && opt.id.equals("cve99491-61821");
                        if (opt.id.equals("cve99491-a6x-102")
                                || opt.id.equals("cve99491-pls120-100")
                                || opt.id.equals("cve99491-realme-v70")
                                || gf957) {
                            try {
                                boolean isA6x = opt.id.equals("cve99491-a6x-102");
                                String asset = isA6x
                                        ? "profile_a6x_g2e4dc_99491.json"
                                        : (opt.id.equals("cve99491-realme-v70")
                                           ? "profile_realme_v70_gc3fe2bc1b709.json"
                                           : (gf957
                                              ? "profile_pyb110_gf957_cve99491.json"
                                              : "profile_pls120_g22682f37bda8.json"));
                                String tag = isA6x ? "A6x"
                                        : (opt.id.equals("cve99491-realme-v70")
                                           ? "realme V70"
                                           : (gf957 ? "OnePlus 16 gf957" : "OPPO A6 5G (PLS120)"));
                                File prof = new File(getExternalFilesDir(null), asset);
                                copyAsset(asset, prof);
                                Shz.exec(new String[]{"/system/bin/sh", "-c",
                                        "mkdir -p /data/local/tmp/cve99491 && cp '"
                                        + prof.getAbsolutePath()
                                        + "' /data/local/tmp/cve99491/profile.json && "
                                        + "chmod 644 /data/local/tmp/cve99491/profile.json"},
                                        baseEnv, "/");
                                env.add("CVE99491_PROFILE=/data/local/tmp/cve99491/profile.json");
                                if (isA6x) env.add("CVE99491_ORACLE_ONLY=1");
                                append("[*] 已部署 " + tag + " 99491 profile"
                                        + (isA6x ? "（oracle-only 诊断模式）" : ""));
                            } catch (Throwable t) {
                                append("[!] 部署 99491 profile 失败: " + t);
                            }
                        }
                        List<String> cmd = new ArrayList<String>();
                        cmd.add(nativeDir + "/" + opt.lib);
                        if (opt.arg != null && opt.arg.length() > 0) cmd.add(opt.arg);
                        append("[*] 漏洞: " + opt.title + " · " + opt.desc);
                        append("[*] 内核: " + release);
                        append("[*] 引擎: " + opt.lib + " " + opt.arg);
                        append("[*] 开始执行，请保持 App 在前台…");
                        {
                            StringBuilder sh = new StringBuilder();
                            for (String c : cmd) {
                                if (sh.length() > 0) sh.append(' ');
                                sh.append('\'').append(c.replace("'", "'\\''")).append('\'');
                            }
                            sh.append(" 2>&1 | tee /data/local/tmp/shark_last.log");
                            chainOut = Shz.exec(new String[]{"/system/bin/sh", "-c", sh.toString()},
                                    env.toArray(new String[0]), nativeDir);
                            append(chainOut);
                        }
                    }

                    String suCmd = "for su in /system/bin/su /debug_ramdisk/su "
                            + "/data/adb/ksu/bin/su /data/adb/ksud; do "
                            + "if [ -x \"$su\" ]; then echo \"using $su\"; "
                            + "\"$su\" -c id 2>&1 || \"$su\" -c id; exit 0; fi; done; "
                            + "echo NO_SU_BINARY; command -v su || true";
                    String id = Shz.exec(new String[]{"/system/bin/sh", "-c", suCmd},
                            baseEnv, "/");
                    /*
                     * The module can be live while userspace su is still
                     * missing (late-load does not install it).  The late-load
                     * script leaves a note saying the App should bring up the
                     * manager and wait for su, so do that here instead of
                     * reporting failure right away.
                     */
                    boolean moduleLive = chainOut.contains("KSU_LOADED")
                            || chainOut.contains("loaded rc=0")
                            || chainOut.contains("[+] ksu ready")
                            || chainOut.contains("modules=1")
                            || chainOut.contains("ladder ok=1");
                    boolean managerOpened = false;
                    if (!id.contains("uid=0") && moduleLive) {
                        append("[*] 模块已加载，正在拉起管理器以生成 su…");
                        try {
                            final Intent mi = getPackageManager()
                                    .getLaunchIntentForPackage(managerPkg);
                            if (mi != null) {
                                mi.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                ui.post(new Runnable() {
                                    @Override public void run() { startActivity(mi); }
                                });
                                managerOpened = true;
                            } else {
                                append("[!] Java 侧看不到管理器启动入口，尝试 Shizuku shell 启动");
                                managerOpened = launchManagerByShell(managerPkg, baseEnv);
                                if (!managerOpened)
                                    append("[!] 无法找到管理器启动入口");
                            }
                        } catch (Throwable t) {
                            append("[!] 拉起管理器失败: " + t);
                            if (!managerOpened) {
                                managerOpened = launchManagerByShell(managerPkg, baseEnv);
                                if (!managerOpened)
                                    append("[!] 无法找到管理器启动入口");
                            }
                        }
                        for (int i = 0; i < 30 && !id.contains("uid=0"); i++) {
                            Thread.sleep(2000);
                            id = Shz.exec(new String[]{"/system/bin/sh", "-c", suCmd},
                                    baseEnv, "/");
                            if (i == 0 || id.contains("uid=0")) {
                                append("[*] 等待 su… " + ((i + 1) * 2) + "s");
                            }
                        }
                    }
                    append("[*] su 检测:\n" + id);
                    ok = id.contains("uid=0");
                    if (ok && !managerOpened) {
                        append("[*] 提权成功，正在打开管理器…");
                        try {
                            final Intent mi2 = getPackageManager()
                                    .getLaunchIntentForPackage(managerPkg);
                            if (mi2 != null) {
                                mi2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                ui.post(new Runnable() {
                                    @Override public void run() { startActivity(mi2); }
                                });
                            } else {
                                launchManagerByShell(managerPkg, baseEnv);
                            }
                        } catch (Throwable ignored) {
                            launchManagerByShell(managerPkg, baseEnv);
                        }
                    }
                } catch (Throwable t) {
                    append("[-] 异常: " + t);
                } finally {
                    if (marked) {
                        prefs.edit().putString("last_result", ok ? "success" : "fail").apply();
                    }
                    final boolean success = ok;
                    ui.post(new Runnable() {
                        @Override public void run() {
                            running = false;
                            busy.setVisibility(View.GONE);
                            runBtn.setEnabled(true);
                            checkBtn.setEnabled(true);
                            permBtn.setEnabled(true);
                            runBtn.setAlpha(1f);
                            if (success) {
                                setStatus(CHIP_GREEN, "提权成功");
                                setChip(shizukuChip, "Shizuku 已授权", CHIP_GREEN);
                                setChip(managerChip, "KernelSU 已安装", CHIP_GREEN);
                                Toast.makeText(MainActivity.this,
                                        "ROOT 成功，仅当前开机有效", Toast.LENGTH_LONG).show();
                                append("[+] ROOT 成功。重启后需要重新执行。");
                            } else {
                                setStatus(CHIP_RED, "提权失败");
                                append("[-] 未检测到 root。请重启手机后再试；重启后 App 会自动建议切换另一个漏洞选项（如有）。");
                            }
                        }
                    });
                }
            }
        }).start();
    }

    /** Decorative app badge drawn without resources. */
    private android.graphics.Bitmap loadAssetBitmap(String name) {
        java.io.InputStream in = null;
        try {
            in = getAssets().open(name);
            return android.graphics.BitmapFactory.decodeStream(in);
        } catch (Throwable t) {
            return null;
        } finally {
            if (in != null) try { in.close(); } catch (Throwable ignored) {}
        }
    }

    /** 圆形头像。 */
    private static final class AvatarView extends View {
        private final android.graphics.Bitmap bmp;
        private final RectF dst = new RectF();
        private final android.graphics.Path clip = new android.graphics.Path();
        private final android.graphics.Rect src = new android.graphics.Rect();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG
                | Paint.FILTER_BITMAP_FLAG);

        AvatarView(Activity a, android.graphics.Bitmap b) { super(a); bmp = b; }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            clip.reset();
            clip.addCircle(w * 0.5f, h * 0.5f, Math.min(w, h) * 0.5f,
                    android.graphics.Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            dst.set(0, 0, w, h);
            src.set(0, 0, bmp.getWidth(), bmp.getHeight());
            c.drawBitmap(bmp, src, dst, p);
            c.restore();
        }
    }

    /** 底部 Tab 图标：0 = 提权（盾牌）· 1 = 关于（信息圈）。 */
    private static final class TabIconView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int kind;
        private int tint = 0xFF8FA9BF;

        TabIconView(Activity a, int kind) { super(a); this.kind = kind; }

        void setTint(int c) { tint = c; invalidate(); }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            float cx = w * 0.5f, cy = h * 0.5f;
            float r = Math.min(w, h) * 0.5f;
            p.setColor(tint);
            p.setStyle(Paint.Style.FILL);
            if (kind == 0) {
                android.graphics.Path pth = new android.graphics.Path();
                pth.moveTo(cx, cy - r * 0.94f);
                pth.lineTo(cx + r * 0.80f, cy - r * 0.56f);
                pth.lineTo(cx + r * 0.80f, cy + r * 0.10f);
                pth.cubicTo(cx + r * 0.80f, cy + r * 0.60f, cx + r * 0.34f,
                        cy + r * 0.92f, cx, cy + r * 0.98f);
                pth.cubicTo(cx - r * 0.34f, cy + r * 0.92f, cx - r * 0.80f,
                        cy + r * 0.60f, cx - r * 0.80f, cy + r * 0.10f);
                pth.lineTo(cx - r * 0.80f, cy - r * 0.56f);
                pth.close();
                c.drawPath(pth, p);
            } else {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(1.6f, r * 0.17f));
                c.drawCircle(cx, cy, r * 0.82f, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, cy - r * 0.36f, r * 0.13f, p);
                p.setStrokeWidth(Math.max(1.6f, r * 0.20f));
                p.setStrokeCap(Paint.Cap.ROUND);
                c.drawLine(cx, cy - r * 0.06f, cx, cy + r * 0.42f, p);
            }
        }
    }

    private static final class BadgeView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        BadgeView(Activity a) { super(a); }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            RectF r = new RectF(0, 0, w, h);
            float radius = w * 0.30f;
            android.graphics.Path clip = new android.graphics.Path();
            clip.addRoundRect(r, radius, radius, android.graphics.Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            p.setShader(new LinearGradient(0, 0, w, h,
                    0xFF0EA5E9, 0xFF14B8A6, Shader.TileMode.CLAMP));
            c.drawRoundRect(r, radius, radius, p);
            p.setShader(null);
            p.setColor(0x33FFFFFF);
            c.drawCircle(w * 0.82f, h * 0.18f, w * 0.34f, p);
            c.restore();
            p.setColor(0xFFF4FBFF);
            // lock body
            RectF body = new RectF(w * 0.28f, h * 0.47f, w * 0.72f, h * 0.80f);
            c.drawRoundRect(body, w * 0.07f, w * 0.07f, p);
            // shackle
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w * 0.075f);
            RectF arc = new RectF(w * 0.34f, h * 0.23f, w * 0.66f, h * 0.57f);
            c.drawArc(arc, 180, 180, false, p);
            c.drawLine(w * 0.34f, h * 0.40f, w * 0.34f, h * 0.50f, p);
            c.drawLine(w * 0.66f, h * 0.40f, w * 0.66f, h * 0.50f, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF0B4A68);
            c.drawCircle(w * 0.50f, h * 0.61f, w * 0.055f, p);
            c.drawRoundRect(new RectF(w * 0.47f, h * 0.64f, w * 0.53f, h * 0.72f),
                    w * 0.02f, w * 0.02f, p);
        }
    }
}
