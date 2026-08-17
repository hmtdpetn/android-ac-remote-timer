package app.smartremote.timer.ir;

/** Hisense/Kelon 168-bit full-state protocol (DG11R2-01 family). */
public final class Kelon168Protocol implements AcProtocol {
    @Override public String getId() { return "KELON168_HISENSE"; }
    @Override public String getDescription() { return "Hisense/Kelon 168-bit"; }

    @Override public IrFrame encode(AcState state) {
        byte[] raw = new byte[21];
        raw[0] = (byte) 0x83;
        raw[1] = 0x06;
        raw[6] = (byte) 0x80;
        raw[18] = 0x28;
        int nativeFan = fan(state.fan);
        int fanBits = nativeFan == 0 ? 0 : nativeFan >= 4 ? 1 : nativeFan == 3 ? 2 : 3;
        int fan2 = nativeFan == 2 || nativeFan == 4 ? 1 : 0;
        raw[2] = (byte) (fanBits | 0x04 | (state.quiet ? 0x08 : 0)
                | (state.swingVertical ? 0x80 : 0));
        int temperature = Math.max(16, Math.min(32, Math.round(state.temperatureC)));
        raw[3] = (byte) (mode(state.mode) | ((temperature - 16) << 4));
        raw[5] = (byte) (state.turbo ? 0x90 : 0);
        if (state.swingVertical) raw[8] |= 0x40;
        raw[13] = xor(raw, 2, 12);
        raw[15] = 0x01;
        raw[16] = (byte) (fan2 << 1);
        raw[18] = (byte) (0x28 | (state.power ? 0x10 : 0));
        raw[20] = xor(raw, 14, 19);

        PulseBuilder pulses = new PulseBuilder().add(9000, 4600);
        append(pulses, raw, 0, 6);
        pulses.add(560, 8000);
        append(pulses, raw, 6, 14);
        pulses.add(560, 8000);
        append(pulses, raw, 14, 21);
        pulses.add(560, 200000);
        return new IrFrame(getId(), 38000, pulses.build(), raw);
    }

    private void append(PulseBuilder pulses, byte[] raw, int from, int to) {
        for (int index = from; index < to; index++) pulses.byteLsb(raw[index] & 0xFF, 560, 1680, 600);
    }

    private byte xor(byte[] raw, int from, int through) {
        int result = 0;
        for (int index = from; index <= through; index++) result ^= raw[index] & 0xFF;
        return (byte) result;
    }

    private int mode(AcState.Mode value) {
        switch (value) {
            case HEAT: return 0;
            case COOL: return 2;
            case DRY: return 3;
            case FAN_ONLY: return 4;
            default: return 1;
        }
    }

    private int fan(AcState.Fan value) {
        switch (value) {
            case LEVEL_1: case QUIET: return 1;
            case LEVEL_2: return 2;
            case LEVEL_3: return 3;
            case LEVEL_4: return 4;
            case LEVEL_5: return 5;
            default: return 0;
        }
    }
}
