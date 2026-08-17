package app.smartremote.timer.ir;

/** Electra/AUX 104-bit full-state protocol (YKR-T/011 family). */
public final class ElectraProtocol implements AcProtocol {
    @Override public String getId() { return "ELECTRA_AUX_104"; }
    @Override public String getDescription() { return "Electra/AUX 104-bit"; }

    @Override public IrFrame encode(AcState state) {
        byte[] raw = new byte[13];
        raw[0] = (byte) 0xC3;
        raw[11] = 0x08;
        int temperature = Math.max(16, Math.min(32, Math.round(state.temperatureC)));
        raw[1] = (byte) (((temperature - 8) << 3) | (state.swingVertical ? 0 : 7));
        raw[2] = (byte) ((state.swingHorizontal ? 0 : 7) << 5);
        raw[4] = (byte) (fan(state.fan) << 5);
        raw[5] = (byte) ((state.turbo ? 0x40 : 0) | (state.quiet ? 0x80 : 0));
        raw[6] = (byte) ((state.sensor ? 0x08 : 0) | (mode(state.mode) << 5));
        raw[9] = (byte) ((state.mold ? 0x04 : 0) | (state.power ? 0x20 : 0));
        int sum = 0;
        for (int index = 0; index < 12; index++) sum = (sum + (raw[index] & 0xFF)) & 0xFF;
        raw[12] = (byte) sum;

        PulseBuilder pulses = new PulseBuilder().add(9166, 4470);
        for (byte value : raw) pulses.byteLsb(value & 0xFF, 646, 1647, 547);
        pulses.add(646, 100000);
        return new IrFrame(getId(), 38000, pulses.build(), raw);
    }

    private int mode(AcState.Mode value) {
        switch (value) {
            case COOL: return 1;
            case DRY: return 2;
            case HEAT: return 4;
            case FAN_ONLY: return 6;
            default: return 0;
        }
    }

    private int fan(AcState.Fan value) {
        switch (value) {
            case LEVEL_1: return 3;
            case LEVEL_2: case LEVEL_3: return 2;
            case LEVEL_4: case LEVEL_5: return 1;
            default: return 5;
        }
    }
}
