package app.smartremote.timer;

import android.content.Context;
import android.content.SharedPreferences;

import app.smartremote.timer.ir.AcState;

/** Stores one explicitly enabled full-state schedule. */
public final class ScheduleStore {
    private static final String PREFS = "full_state_schedule";
    private static final String ENABLED = "enabled";
    private static final String TYPE = "type";
    private static final String TYPE_DAILY = "daily";
    private static final String TYPE_ONCE = "once";
    private static final String PROTOCOL_ID = "protocol_id";
    private static final String HOUR = "hour";
    private static final String MINUTE = "minute";
    private static final String TRIGGER_AT_MILLIS = "trigger_at_millis";
    private static final String POWER = "power";
    private static final String MODE = "mode";
    private static final String TEMPERATURE = "temperature";
    private static final String FAN = "fan";
    private static final String SWING_VERTICAL = "swing_vertical";
    private static final String SWING_HORIZONTAL = "swing_horizontal";
    private static final String QUIET = "quiet";
    private static final String TURBO = "turbo";
    private static final String ECONO = "econo";
    private static final String SENSOR = "sensor";
    private static final String MOLD = "mold";
    private static final String COMFORT = "comfort";

    private ScheduleStore() {
    }

    public static final class Schedule {
        public final boolean once;
        public final int hour;
        public final int minute;
        public final long triggerAtMillis;
        public final String protocolId;
        public final AcState state;

        public Schedule(boolean once, int hour, int minute, long triggerAtMillis,
                        String protocolId, AcState state) {
            this.once = once;
            this.hour = hour;
            this.minute = minute;
            this.triggerAtMillis = triggerAtMillis;
            this.protocolId = protocolId;
            this.state = state;
        }
    }

    public static void save(Context context, int hour, int minute,
                            String protocolId, AcState state) {
        SharedPreferences.Editor editor = preferences(context).edit();
        editor.putBoolean(ENABLED, true);
        editor.putString(TYPE, TYPE_DAILY);
        editor.putString(PROTOCOL_ID, protocolId == null ? "DAIKIN_280" : protocolId);
        editor.putInt(HOUR, hour);
        editor.putInt(MINUTE, minute);
        editor.putLong(TRIGGER_AT_MILLIS, 0L);
        putState(editor, state);
        editor.apply();
    }

    public static void saveOnce(Context context, long triggerAtMillis,
                                String protocolId, AcState state) {
        java.util.Calendar trigger = java.util.Calendar.getInstance();
        trigger.setTimeInMillis(triggerAtMillis);
        SharedPreferences.Editor editor = preferences(context).edit();
        editor.putBoolean(ENABLED, true);
        editor.putString(TYPE, TYPE_ONCE);
        editor.putString(PROTOCOL_ID, protocolId == null ? "DAIKIN_280" : protocolId);
        editor.putInt(HOUR, trigger.get(java.util.Calendar.HOUR_OF_DAY));
        editor.putInt(MINUTE, trigger.get(java.util.Calendar.MINUTE));
        editor.putLong(TRIGGER_AT_MILLIS, triggerAtMillis);
        putState(editor, state);
        editor.apply();
    }

    private static void putState(SharedPreferences.Editor editor, AcState state) {
        editor.putBoolean(POWER, state.power);
        editor.putString(MODE, state.mode.name());
        editor.putFloat(TEMPERATURE, state.temperatureC);
        editor.putString(FAN, state.fan.name());
        editor.putBoolean(SWING_VERTICAL, state.swingVertical);
        editor.putBoolean(SWING_HORIZONTAL, state.swingHorizontal);
        editor.putBoolean(QUIET, state.quiet);
        editor.putBoolean(TURBO, state.turbo);
        editor.putBoolean(ECONO, state.econo);
        editor.putBoolean(SENSOR, state.sensor);
        editor.putBoolean(MOLD, state.mold);
        editor.putBoolean(COMFORT, state.comfort);
    }

    public static void save(Context context, int hour, int minute, AcState state) {
        save(context, hour, minute, "DAIKIN_280", state);
    }

    public static Schedule load(Context context) {
        SharedPreferences preferences = preferences(context);
        if (!preferences.getBoolean(ENABLED, false)
                || !preferences.contains(HOUR)
                || !preferences.contains(MINUTE)
                || !preferences.contains(MODE)
                || !preferences.contains(FAN)) {
            return null;
        }
        try {
            int hour = preferences.getInt(HOUR, 0);
            int minute = preferences.getInt(MINUTE, 0);
            String type = preferences.getString(TYPE, TYPE_DAILY);
            boolean once = TYPE_ONCE.equals(type);
            long triggerAtMillis = preferences.getLong(TRIGGER_AT_MILLIS, 0L);
            String protocolId = preferences.getString(PROTOCOL_ID, "DAIKIN_280");
            if ((!once && (hour < 0 || hour > 23 || minute < 0 || minute > 59))
                    || (once && triggerAtMillis <= 0L)) {
                return null;
            }
            AcState state = new AcState(
                    preferences.getBoolean(POWER, false),
                    AcState.Mode.valueOf(preferences.getString(MODE, AcState.Mode.COOL.name())),
                    preferences.getFloat(TEMPERATURE, 26.0f),
                    AcState.Fan.valueOf(preferences.getString(FAN, AcState.Fan.LEVEL_2.name())),
                    preferences.getBoolean(SWING_VERTICAL, false),
                    preferences.getBoolean(SWING_HORIZONTAL, false),
                    preferences.getBoolean(QUIET, false),
                    preferences.getBoolean(TURBO, false),
                    preferences.getBoolean(ECONO, false),
                    preferences.getBoolean(SENSOR, false),
                    preferences.getBoolean(MOLD, false),
                    preferences.getBoolean(COMFORT, false));
            return new Schedule(once, hour, minute, triggerAtMillis, protocolId, state);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    public static void clear(Context context) {
        preferences(context).edit().clear().apply();
    }

    public static boolean isEnabled(Context context) {
        return preferences(context).getBoolean(ENABLED, false);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
