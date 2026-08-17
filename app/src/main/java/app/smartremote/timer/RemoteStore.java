package app.smartremote.timer;

import android.content.Context;
import android.content.SharedPreferences;

import app.smartremote.timer.ir.AcState;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Persistent user-created remotes. The verified Daikin remote is seeded once. */
public final class RemoteStore {
    private static final String PREFS = "smart_remote_remotes_v1";
    private static final String KEY = "items";

    public static final class Remote {
        public final String id;
        public final String name;
        public final String brand;
        public final String protocolId;
        public final AcState state;

        public Remote(String id, String name, String brand, String protocolId, AcState state) {
            this.id = id;
            this.name = name;
            this.brand = brand;
            this.protocolId = protocolId;
            this.state = state;
        }

        public Remote withName(String value) {
            return new Remote(id, value, brand, protocolId, state);
        }

        public Remote withState(AcState value) {
            return new Remote(id, name, brand, protocolId, value);
        }
    }

    private RemoteStore() {
    }

    public static List<Remote> load(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = preferences.getString(KEY, null);
        if (raw == null) {
            List<Remote> seeded = new ArrayList<Remote>();
            seeded.add(new Remote("verified-daikin", "大金空调", "大金", "DAIKIN_176",
                    AcState.defaultDaikin()));
            saveAll(context, seeded);
            return seeded;
        }
        List<Remote> result = new ArrayList<Remote>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                result.add(fromJson(item));
            }
        } catch (Exception ignored) {
            // Keep the app usable if old development data is malformed.
        }
        return result;
    }

    public static void put(Context context, Remote remote) {
        List<Remote> items = load(context);
        boolean replaced = false;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id.equals(remote.id)) {
                items.set(i, remote);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            items.add(remote);
        }
        saveAll(context, items);
    }

    public static void remove(Context context, String id) {
        List<Remote> items = load(context);
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).id.equals(id)) {
                items.remove(i);
            }
        }
        saveAll(context, items);
    }

    public static Remote find(Context context, String id) {
        List<Remote> items = load(context);
        for (Remote item : items) {
            if (item.id.equals(id)) {
                return item;
            }
        }
        return null;
    }

    private static void saveAll(Context context, List<Remote> items) {
        JSONArray array = new JSONArray();
        try {
            for (Remote item : items) {
                array.put(toJson(item));
            }
        } catch (Exception ignored) {
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, array.toString()).apply();
    }

    private static JSONObject toJson(Remote remote) throws Exception {
        JSONObject json = new JSONObject();
        json.put("id", remote.id);
        json.put("name", remote.name);
        json.put("brand", remote.brand);
        json.put("protocol", remote.protocolId);
        putState(json, remote.state);
        return json;
    }

    private static Remote fromJson(JSONObject json) throws Exception {
        return new Remote(json.getString("id"), json.getString("name"),
                json.optString("brand", "大金"), json.optString("protocol", "DAIKIN_176"),
                readState(json));
    }

    static void putState(JSONObject json, AcState state) throws Exception {
        json.put("power", state.power);
        json.put("mode", state.mode.name());
        json.put("temperature", state.temperatureC);
        json.put("fan", state.fan.name());
        json.put("swingV", state.swingVertical);
        json.put("swingH", state.swingHorizontal);
        json.put("quiet", state.quiet);
        json.put("turbo", state.turbo);
        json.put("econo", state.econo);
    }

    static AcState readState(JSONObject json) throws Exception {
        return new AcState(json.optBoolean("power", false),
                AcState.Mode.valueOf(json.optString("mode", AcState.Mode.COOL.name())),
                (float) json.optDouble("temperature", 26.0),
                AcState.Fan.valueOf(json.optString("fan", AcState.Fan.LEVEL_2.name())),
                json.optBoolean("swingV", false), json.optBoolean("swingH", false),
                json.optBoolean("quiet", false), json.optBoolean("turbo", false),
                json.optBoolean("econo", false), false, false, false);
    }
}
