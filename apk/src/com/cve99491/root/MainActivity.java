package com.cve99491.root;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    private TextView log, status;
    private Button runBtn, checkBtn, permBtn;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final StringBuilder buf = new StringBuilder();
    private static final int REQ = 1001;
    private static final String WORK = "/data/local/tmp/cve99491";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#101418"));
        int p = (int) (12 * getResources().getDisplayMetrics().density);
        root.setPadding(p, p, p, p);

        TextView t = new TextView(this);
        t.setText("CVE-2026-99491 一键 Root");
        t.setTextColor(Color.parseColor("#7CE38B"));
        t.setTextSize(20);
        root.addView(t);

        status = new TextView(this);
        status.setText("状态：等待操作");
        status.setTextColor(Color.parseColor("#FFC857"));
        status.setTextSize(14);
        status.setPadding(0, p / 2, 0, p / 2);
        root.addView(status);

        checkBtn = new Button(this);
        checkBtn.setText("1. 检查 Shizuku 状态");
        root.addView(checkBtn);

        permBtn = new Button(this);
        permBtn.setText("2. 请求 Shizuku 授权");
        root.addView(permBtn);

        runBtn = new Button(this);
        runBtn.setText("3. 开始提权");
        root.addView(runBtn);

        ScrollView sv = new ScrollView(this);
        log = new TextView(this);
        log.setTextColor(Color.parseColor("#D6DEE8"));
        log.setTextSize(10);
        log.setTypeface(Typeface.MONOSPACE);
        sv.addView(log);
        root.addView(sv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        checkBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { check(); }
        });
        permBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { reqPerm(); }
        });
        runBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { run(); }
        });
        setStatus("状态：就绪，按 1 → 2 → 3 顺序操作", "#FFC857");
        append("提示：需要 Shizuku 已启动并授权。\n");
    }

    private void setStatus(final String s, final String color) {
        ui.post(new Runnable() {
            public void run() {
                status.setText(s);
                status.setTextColor(Color.parseColor(color));
            }
        });
    }

    private void append(final String s) {
        ui.post(new Runnable() {
            public void run() {
                buf.append(s);
                log.setText(buf.toString());
            }
        });
    }

    private void check() {
        append("\n--- 检查 Shizuku ---\n");
        String st = Shz.status();
        append(st);
        if (st.contains("pingBinder = false")) {
            setStatus("状态：Shizuku 未运行，请先启动 Shizuku", "#FF6B6B");
        } else if (st.contains("permission = DENIED")) {
            setStatus("状态：已连上 Shizuku，但未授权，请点第 2 步", "#FFC857");
        } else if (st.contains("permission = GRANTED")) {
            setStatus("状态：Shizuku 已就绪，可以点第 3 步提权", "#7CE38B");
        }
    }

    private void reqPerm() {
        if (!Shz.pingOK()) {
            setStatus("状态：Shizuku 未运行，请先启动 Shizuku", "#FF6B6B");
            return;
        }
        if (Shz.permGranted()) {
            setStatus("状态：已授权，可以点第 3 步提权", "#7CE38B");
            return;
        }
        append("\n[*] 请求授权，请在 Shizuku 弹窗点「允许」\n");
        setStatus("状态：等待 Shizuku 授权弹窗…", "#FFC857");
        Shz.requestPermission(REQ);
    }

    private void run() {
        // 提权前提示：可能重启，请勿惊慌
        try {
            new AlertDialog.Builder(this)
                    .setTitle("开始前请注意")
                    .setMessage("提权过程中设备可能会自动重启，这是正常现象，请不要惊慌。\n\n"
                              + "工具不写分区、不主动清数据；内核漏洞利用仍可能导致重启或崩溃。"
                              + "请仅在自有测试机上使用，源码可在项目仓库审查。\n\n"
                              + "是否继续？")
                    .setPositiveButton("继续提权", new android.content.DialogInterface.OnClickListener() {
                        public void onClick(android.content.DialogInterface d, int w) {
                            doRun();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        } catch (Throwable t) {
            doRun();
        }
    }

    private void doRun() {
        runBtn.setEnabled(false);
        setStatus("状态：正在提权，请勿退出…", "#FFC857");
        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                try {
                    append("\n=== 开始 ===\n");
                    if (!Shz.ready()) {
                        setStatus("状态：Shizuku 未授权，请先完成第 1、2 步", "#FF6B6B");
                        return;
                    }

                    String src = Assets.extractAll(MainActivity.this);
                    append("[*] 资源已解出\n");

                    String mv = "mkdir -p " + WORK + " && cp " + src + "/* " + WORK + "/ && "
                            + "chmod 755 " + WORK + " " + WORK + "/exp " + WORK + "/ksud";
                    append("[*] 部署工作目录\n");
                    String mvOut = Shz.exec(mv);
                    if (mvOut.contains("__ERR__") || mvOut.contains("Permission denied")) {
                        append(mvOut);
                        setStatus("状态：部署失败，请重试", "#FF6B6B");
                        return;
                    }

                    String cmd = "cd " + WORK + " && ./exp --mode=real_cred --ksu "
                            + "--spread 6144 500 --profile ./profile.json 2>&1";
                    append("[*] 执行提权…（约 40 秒）\n");
                    String out = Shz.exec(cmd);
                    append(out);

                    // 成功判据：exp 打印 ksu ready，且 su 可用
                    String su = Shz.exec("su -c id 2>&1");
                    append("[*] su 检测: " + su.trim() + "\n");
                    ok = su.contains("uid=0");
                } catch (Throwable t) {
                    append("[-] " + t + "\n");
                } finally {
                    final boolean success = ok;
                    ui.post(new Runnable() {
                        public void run() {
                            runBtn.setEnabled(true);
                            if (success) {
                                setStatus("状态：ROOT 成功，正在打开 KernelSU…", "#7CE38B");
                                // 用 shell 身份拉起 KSU 管理器
                                new Thread(new Runnable() {
                                    public void run() {
                                        // 用 monkey 启动，不依赖具体 activity 名
                                        String[] cmds = {
                                            "monkey -p me.weishu.kernelsu -c android.intent.category.LAUNCHER 1",
                                            "am start -n me.weishu.kernelsu/.ui.MainActivity",
                                            "monkey -p com.sukisu.nova -c android.intent.category.LAUNCHER 1"
                                        };
                                        boolean opened = false;
                                        for (String c : cmds) {
                                            String r = Shz.exec(c + " 2>&1");
                                            append("[*] " + c.split(" ")[0] + " -> " + (r.trim().isEmpty() ? "ok" : r.trim()) + "\n");
                                            if (!r.contains("No activities found") && !r.contains("Error")
                                                    && !r.contains("__ERR__") && !r.contains("monkey aborted")) {
                                                opened = true;
                                                break;
                                            }
                                        }
                                        append(opened ? "[+] 已打开 KernelSU\n"
                                                      : "[!] 请手动打开 KernelSU\n");
                                    }
                                }).start();
                                showDialog("提权成功",
                                        "KernelSU 已加载，root 权限已获得。\n\n"
                                              + "请打开 KernelSU 管理器：\n"
                                              + "  • 确认状态显示「工作中」\n"
                                              + "  • 在「超级用户」里给需要的应用授权\n\n"
                                              + "注意：本次 root 仅对当前开机有效，"
                                              + "重启后需要重新执行本流程。");
                            } else {
                                setStatus("状态：提权失败", "#FF6B6B");
                                showDialog("提权失败",
                                        "本次提权没有成功，常见原因：\n\n"
                                              + "1. 当前开机已经执行过一次（漏洞一次开机只能用一次）\n"
                                              + "2. 内存喷溅未命中（概率性失败，重试即可）\n\n"
                                              + "请重启手机后再试一次。\n"
                                              + "重启后记得先启动 Shizuku。");
                            }
                        }
                    });
                }
            }
        }).start();
    }

    /** 打开 QQ 群加群页。先用 App 自身 startActivity（不依赖 Shizuku），再用 shell 兜底。 */
    private void openQQGroup() {
        final String key = "738834258";
        boolean okLocal = false;
        String[][] links = {
            { "mqqapi://card/show_pslcard?src_type=internal&version=1&uin=" + key + "&card_type=group&source=external", "com.tencent.mobileqq" },
            { "mqqapi://card/show_pslcard?src_type=internal&version=1&uin=" + key + "&card_type=group&source=qrcode", "com.tencent.mobileqq" },
            { "https://qm.qq.com/cgi-bin/qm/qr?k=" + key + "&group_code=" + key, null }
        };
        for (String[] lk : links) {
            try {
                android.content.Intent it = new android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(lk[0]));
                it.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                if (lk[1] != null) it.setPackage(lk[1]);
                startActivity(it);
                append("[*] 已用 App 身份打开: " + lk[0] + "\n");
                okLocal = true;
                break;
            } catch (Throwable t) {
                append("[*] App 身份失败: " + t.getClass().getSimpleName() + "\n");
            }
        }
        if (okLocal) {
            append("[+] 已打开 QQ 群加群页 " + key + "\n");
            return;
        }
        new Thread(new Runnable() {
            public void run() {
                String[] cmds = {
                    "am start -a android.intent.action.VIEW -d \"mqqapi://card/show_pslcard?src_type=internal&version=1&uin=" + key + "&card_type=group&source=external\"",
                    "am start -a android.intent.action.VIEW -d \"mqqapi://card/show_pslcard?src_type=internal&version=1&uin=" + key + "&card_type=group&source=qrcode\"",
                    "am start -a android.intent.action.VIEW -d \"https://qm.qq.com/cgi-bin/qm/qr?k=" + key + "&group_code=" + key + "\"",
                    "monkey -p com.tencent.mobileqq -c android.intent.category.LAUNCHER 1"
                };
                for (String c : cmds) {
                    String r = Shz.exec(c + " 2>&1");
                    append("[*] shell: " + r.trim().split("\n")[0] + "\n");
                    if (!r.contains("Error") && !r.contains("__ERR__")
                            && !r.contains("No activities found")) {
                        append("[+] 已打开 QQ 群加群页 " + key + "\n");
                        return;
                    }
                }
                append("[!] QQ 跳转失败，请手动搜索群号 " + key + "\n");
            }
        }).start();
    }

    private void showDialog(String title, String msg) {
        try {
            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setMessage(msg)
                    .setPositiveButton("知道了", null)
                    .show();
        } catch (Throwable ignored) {}
    }
}