package app.smartremote.timer.ir;

/** Gree YAW1F-compatible 64-bit full-state protocol. */
public final class GreeProtocol implements AcProtocol {
    private final String model;

    public GreeProtocol() { this("YAW1F"); }
    public GreeProtocol(String model) { this.model = model; }

    @Override public String getId() { return "GREE_" + model; }
    @Override public String getDescription() { return "Gree 64-bit / " + model; }

    @Override public IrFrame encode(AcState state) {
        byte[] raw = new byte[]{0, 9, 0x20, 0x50, 0, 0x20, 0, 0};
        int mode = mode(state.mode);
        int fan = fan(state.fan);
        if (mode == 0) raw[1] = 9;
        else raw[1] = (byte) (Math.max(16, Math.min(30, Math.round(state.temperatureC))) - 16);
        if (mode == 2) fan = 1;
        raw[0] = (byte) (mode | (state.power ? 0x08 : 0) | (fan << 4)
                | (state.swingVertical ? 0x40 : 0));
        if (state.power && "YAW1F".equals(model)) raw[2] |= 0x40;
        if (state.turbo) raw[2] |= 0x10;
        raw[4] = (byte) ((state.swingVertical ? 1 : 0)
                | ((state.swingHorizontal ? 1 : 0) << 4));
        if (state.econo) raw[7] |= 0x04;
        raw[7] = (byte) ((raw[7] & 0x0F) | (checksum(raw) << 4));

        PulseBuilder p = new PulseBuilder().add(9000, 4500);
        for (int i = 0; i < 4; i++) p.byteLsb(raw[i] & 0xFF, 620, 1600, 540);
        p.bitsLsb(0b010, 3, 620, 1600, 540).add(620, 19980);
        for (int i = 4; i < 8; i++) p.byteLsb(raw[i] & 0xFF, 620, 1600, 540);
        p.add(620, 19980);
        return new IrFrame(getId(), 38000, p.build(), raw);
    }

    private int checksum(byte[] raw) {
        int sum = 10;
        for (int i = 0; i < 4; i++) sum += raw[i] & 0x0F;
        for (int i = 4; i < 7; i++) sum += (raw[i] >> 4) & 0x0F;
        return sum & 0x0F;
    }

    private int mode(AcState.Mode value) {
        switch (value) {
            case COOL: return 1; case DRY: return 2; case FAN_ONLY: return 3;
            case HEAT: return 4; default: return 0;
        }
    }

    private int fan(AcState.Fan value) {
        switch (value) {
            case LEVEL_1: return 1; case LEVEL_2: case LEVEL_3: return 2;
            case LEVEL_4: case LEVEL_5: return 3; default: return 0;
        }
    }
}
