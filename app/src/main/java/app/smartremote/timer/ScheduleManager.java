package app.smartremote.timer;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import java.util.Calendar;

public final class ScheduleManager {
    private ScheduleManager() { }

    public static boolean scheduleTask(Context context, TaskStore.Task task) {
        if (task == null || !task.enabled) return false;
        long trigger = task.daily ? nextDaily(task.hour, task.minute) : task.triggerAtMillis;
        if (trigger <= System.currentTimeMillis()) return false;
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return false;
        PendingIntent pending = pendingIntent(context, task.id);
        manager.cancel(pending);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending);
        } else manager.set(AlarmManager.RTC_WAKEUP, trigger, pending);
        return true;
    }

    public static void cancel(Context context, String taskId) {
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager != null) manager.cancel(pendingIntent(context, taskId));
    }

    public static void restoreAll(Context context) {
        for (TaskStore.Task task : TaskStore.load(context)) if (task.enabled) scheduleTask(context, task);
    }

    private static PendingIntent pendingIntent(Context context, String id) {
        Intent intent = new Intent(context, ScheduleAlarmReceiver.class);
        intent.setAction(ScheduleAlarmReceiver.ACTION_FIRE);
        intent.setData(Uri.parse("smartremote://schedule/" + Uri.encode(id)));
        intent.putExtra(ScheduleAlarmReceiver.EXTRA_TASK_ID, id);
        return PendingIntent.getBroadcast(context, id.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static long nextDaily(int hour, int minute) {
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, hour); next.set(Calendar.MINUTE, minute);
        next.set(Calendar.SECOND, 0); next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_YEAR, 1);
        return next.getTimeInMillis();
    }
}
