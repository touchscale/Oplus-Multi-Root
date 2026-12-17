package com.littlecodesauce.oplusroot;

import android.app.RemoteInput;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/** Receives the pairing code typed into the wireless-debugging notification. */
public class WirelessPairReceiver extends BroadcastReceiver {
    public static final String ACTION_REPLY = "com.littlecodesauce.oplusroot.WADB_REPLY";

    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || !ACTION_REPLY.equals(intent.getAction())) return;
        Bundle results = RemoteInput.getResultsFromIntent(intent);
        CharSequence code = results == null ? null : results.getCharSequence("code");
        if (code == null) return;
        Intent svc = new Intent(context, WirelessDebugService.class)
                .setAction(WirelessDebugService.ACTION_PAIR)
                .putExtra(WirelessDebugService.KEY_CODE, code.toString());
        try {
            context.startService(svc);
        } catch (Throwable ignored) {}
    }
}