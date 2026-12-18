package com.littlecodesauce.oplusroot;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Daily cleanup of the app's downloaded update APKs. */
public class UpdateCleanupReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        MainActivity.cleanupOldUpdateApks(context, true);
        MainActivity.scheduleUpdateCleanup(context);
    }
}
