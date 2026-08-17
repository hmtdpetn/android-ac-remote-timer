package app.smartremote.timer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public final class ScheduleBootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        ScheduleManager.restoreAll(context);
        Log.i("SmartRemoteSchedule", "TASKS_RESTORED=true reason=" + intent.getAction());
    }
}
