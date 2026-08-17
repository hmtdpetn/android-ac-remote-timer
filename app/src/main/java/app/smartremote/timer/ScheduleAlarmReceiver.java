package app.smartremote.timer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.ConsumerIrManager;
import android.util.Log;

import app.smartremote.timer.ir.AcProtocol;
import app.smartremote.timer.ir.BrandProtocolLibrary;
import app.smartremote.timer.ir.IrFrame;
import app.smartremote.timer.ir.IrTransmitter;

public final class ScheduleAlarmReceiver extends BroadcastReceiver {
    public static final String ACTION_FIRE = "app.smartremote.timer.action.FIRE_FULL_STATE";
    public static final String EXTRA_TASK_ID = "task_id";
    private static final String TAG = "SmartRemoteSchedule";

    @Override public void onReceive(Context context, Intent intent) {
        if (!ACTION_FIRE.equals(intent.getAction())) return;
        String id = intent.getStringExtra(EXTRA_TASK_ID);
        TaskStore.Task task = TaskStore.find(context, id);
        if (task == null || !task.enabled) { Log.w(TAG, "TASK_SKIPPED=id=" + id); return; }
        try {
            ConsumerIrManager manager = (ConsumerIrManager) context.getSystemService(Context.CONSUMER_IR_SERVICE);
            AcProtocol protocol = BrandProtocolLibrary.findById(task.protocolId);
            IrFrame frame = protocol.encode(task.state);
            new IrTransmitter(manager).transmit(frame);
            Log.i(TAG, "TASK_TRANSMIT_SENT=true id=" + id + " protocol=" + frame.getProtocolId());
        } catch (RuntimeException exception) {
            Log.e(TAG, "TASK_TRANSMIT_ERROR=id=" + id, exception);
        } finally {
            if (task.daily) ScheduleManager.scheduleTask(context, task);
            else { ScheduleManager.cancel(context, task.id); TaskStore.remove(context, task.id); }
        }
    }
}
