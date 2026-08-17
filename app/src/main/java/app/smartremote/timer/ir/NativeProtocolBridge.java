package app.smartremote.timer.ir;

/** JNI access to the complete upstream IRremoteESP8266 IRac encoder set. */
final class NativeProtocolBridge {
    private static boolean available;

    static {
        try {
            System.loadLibrary("smart_remote_ir");
            available = true;
        } catch (LinkageError error) {
            available = false;
        }
    }

    private NativeProtocolBridge() { }

    static boolean isAvailable() { return available; }

    static String[] listProtocols() {
        if (!available) return new String[0];
        try { return nativeListProtocols(); }
        catch (RuntimeException error) { return new String[0]; }
    }

    static int[] encode(int protocol, int model, AcState state) {
        if (!available) return null;
        return nativeEncode(protocol, model, state.power, state.mode.ordinal(),
                state.temperatureC, state.fan.ordinal(), state.swingVertical,
                state.swingHorizontal, state.quiet, state.turbo, state.econo,
                state.comfort, state.sensor, state.mold);
    }

    private static native String[] nativeListProtocols();

    private static native int[] nativeEncode(int protocol, int model,
            boolean power, int mode, float degrees, int fan,
            boolean swingVertical, boolean swingHorizontal,
            boolean quiet, boolean turbo, boolean econo,
            boolean light, boolean filter, boolean clean);
}
