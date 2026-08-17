package app.smartremote.timer;

import android.content.Context;

import app.smartremote.timer.ir.AcState;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Multiple named one-time or daily full-state schedules. */
public final class TaskStore {
    private static final String PREFS = "smart_remote_tasks_v1";
    private static final String KEY = "items";

    public static final class Task {
        public final String id;
        public final String remoteId;
        public final String name;
        public final boolean enabled;
        public final boolean daily;
        public final int hour;
        public final int minute;
        public final long triggerAtMillis;
        public final String protocolId;
        public final AcState state;

        public Task(String id, String remoteId, String name, boolean enabled, boolean daily,
                    int hour, int minute, long triggerAtMillis, String protocolId, AcState state) {
            this.id = id;
            this.remoteId = remoteId;
            this.name = name;
            this.enabled = enabled;
            this.daily = daily;
            this.hour = hour;
            this.minute = minute;
            this.triggerAtMillis = triggerAtMillis;
            this.protocolId = protocolId;
            this.state = state;
        }

        public Task withEnabled(boolean value) {
            return new Task(id, remoteId, name, value, daily, hour, minute,
                    triggerAtMillis, protocolId, state);
        }
    }

    private TaskStore() {
    }

    public static List<Task> load(Context context) {
        List<Task> result = new ArrayList<Task>();
        String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject json = array.getJSONObject(i);
                result.add(new Task(json.getString("id"), json.getString("remoteId"),
                        json.optString("name", "空调任务"), json.optBoolean("enabled", true),
                        json.optBoolean("daily", false), json.optInt("hour", 0),
                        json.optInt("minute", 0), json.optLong("triggerAt", 0L),
                        json.optString("protocol", "DAIKIN_176"), RemoteStore.readState(json)));
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    public static Task find(Context context, String id) {
        for (Task task : load(context)) {
            if (task.id.equals(id)) return task;
        }
        return null;
    }

    public static void put(Context context, Task task) {
        List<Task> tasks = load(context);
        boolean replaced = false;
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id.equals(task.id)) {
                tasks.set(i, task);
                replaced = true;
                break;
            }
        }
        if (!replaced) tasks.add(task);
        save(context, tasks);
    }

    public static void remove(Context context, String id) {
        List<Task> tasks = load(context);
        for (int i = tasks.size() - 1; i >= 0; i--) {
            if (tasks.get(i).id.equals(id)) tasks.remove(i);
        }
        save(context, tasks);
    }

    private static void save(Context context, List<Task> tasks) {
        JSONArray array = new JSONArray();
        try {
            for (Task task : tasks) {
                JSONObject json = new JSONObject();
                json.put("id", task.id);
                json.put("remoteId", task.remoteId);
                json.put("name", task.name);
                json.put("enabled", task.enabled);
                json.put("daily", task.daily);
                json.put("hour", task.hour);
                json.put("minute", task.minute);
                json.put("triggerAt", task.triggerAtMillis);
                json.put("protocol", task.protocolId);
                RemoteStore.putState(json, task.state);
                array.put(json);
            }
        } catch (Exception ignored) {
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, array.toString()).apply();
    }
}
