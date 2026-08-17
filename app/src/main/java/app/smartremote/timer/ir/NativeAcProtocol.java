package app.smartremote.timer.ir;

/** One protocol/model candidate backed by the complete native upstream engine. */
final class NativeAcProtocol implements AcProtocol {
    private final int protocol;
    private final int model;
    private final String name;

    NativeAcProtocol(int protocol, int model, String name) {
        this.protocol = protocol;
        this.model = model;
        this.name = name;
    }

    public String getId() { return "NATIVE_" + protocol + "_" + model; }

    public String getDescription() {
        return name + (model < 0 ? "" : " model " + model) + " · upstream IRac";
    }

    public IrFrame encode(AcState state) {
        int[] nativeFrame = NativeProtocolBridge.encode(protocol, model, state);
        if (nativeFrame == null || nativeFrame.length < 3) {
            throw new IllegalStateException("upstream encoder rejected " + name);
        }
        int[] timing = new int[nativeFrame.length - 1];
        System.arraycopy(nativeFrame, 1, timing, 0, timing.length);
        return new IrFrame(getId(), nativeFrame[0], timing, new byte[0]);
    }
}

