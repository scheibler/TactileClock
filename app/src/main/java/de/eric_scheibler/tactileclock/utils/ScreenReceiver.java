package de.eric_scheibler.tactileclock.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.content.ContextCompat;
import timber.log.Timber;


public class ScreenReceiver extends BroadcastReceiver {

    @Override public void onReceive(Context context, Intent intent) {
        Timber.d("onReceive: action = %1$s", intent.getAction());

        // the receiver is exported, so the intent may come from other apps and have no action
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            Intent updateNotificationIntent = new Intent(context, TactileClockService.class);
            updateNotificationIntent.setAction(TactileClockService.ACTION_UPDATE_NOTIFICATION);
            ContextCompat.startForegroundService(context, updateNotificationIntent);

        } else if (Intent.ACTION_SCREEN_ON.equals(action)
                || Intent.ACTION_SCREEN_OFF.equals(action)) {
            Intent screenOnOffIntent = new Intent(context, TactileClockService.class);
            screenOnOffIntent.setAction(action);
            ContextCompat.startForegroundService(context, screenOnOffIntent);
        }
    }

}
