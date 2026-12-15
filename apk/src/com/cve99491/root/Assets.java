package com.cve99491.root;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.*;

/** assets 解到外部目录（shell 可读），供 Shizuku 后续 cp 到 /data/local/tmp。 */
public final class Assets {
    private static final String[] FILES = {
        "exp", "kernelsu.ko", "ksud",
        "ko-syms-6.12.69-android16-6-g5fd39602326e-ab16372235-4k.txt",
        "profile.json"
    };

    public static String extractAll(Context ctx) throws IOException {
        AssetManager am = ctx.getAssets();
        File d = new File(ctx.getExternalFilesDir(null), "bin");
        if (!d.exists() && !d.mkdirs()) throw new IOException("mkdir " + d);
        for (String n : FILES) {
            File f = new File(d, n);
            InputStream in = am.open(n);
            OutputStream out = new FileOutputStream(f);
            byte[] b = new byte[65536];
            int k;
            while ((k = in.read(b)) > 0) out.write(b, 0, k);
            out.close();
            in.close();
        }
        return d.getAbsolutePath();
    }
}