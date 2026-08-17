package app.smartremote.timer.ir;

/** Hitachi AC1 104-bit full-state protocol. */
public final class HitachiProtocol implements AcProtocol {
    @Override public String getId() { return "HITACHI_AC1_104"; }
    @Override public String getDescription() { return "Hitachi AC1 104-bit"; }

    @Override public IrFrame encode(AcState state) {
        int[] seed = new int[]{0xB2,0xAE,0x4D,0x91,0xF0,0xE1,0xA4,0,0,0,0,0x61,0x24};
        byte[] raw = new byte[13];
        for (int index = 0; index < raw.length; index++) raw[index] = (byte) seed[index];
        raw[5] = (byte) ((mode(state.mode) << 4) | fan(state.fan));
        int temperature = Math.max(16, Math.min(32, Math.round(state.temperatureC)));
        raw[6] = (byte) ((reverse(temperature - 7, 5) & 0x1F) << 2);
        raw[11] = (byte) 0x01;
        if (state.power) raw[11] |= 0x20; else raw[11] |= 0x10;
        if (state.swingVertical) raw[11] |= 0x40;
        if (state.swingHorizontal) raw[11] |= (byte) 0x80;
        if (state.quiet) raw[11] |= 0x02;
        int sum = 0;
        for (int index = 5; index < 12; index++) {
            int value = raw[index] & 0xFF;
            sum += reverse(value & 0x0F, 4) + reverse((value >> 4) & 0x0F, 4);
        }
        raw[12] = (byte) PulseBuilder.reverse8(sum & 0xFF);
        PulseBuilder pulses = new PulseBuilder().add(3400, 3400);
        for (byte value : raw) pulses.byteMsb(value & 0xFF, 400, 1250, 500);
        pulses.add(400, 100000);
        return new IrFrame(getId(), 38000, pulses.build(), raw);
    }

    private int mode(AcState.Mode value) {
        switch (value) {
            case DRY: return 2;
            case FAN_ONLY: return 4;
            case COOL: return 6;
            case HEAT: return 9;
            default: return 14;
        }
    }

    private int fan(AcState.Fan value) {
        switch (value) {
            case LEVEL_4: case LEVEL_5: return 2;
            case LEVEL_2: case LEVEL_3: return 4;
            case LEVEL_1: case QUIET: return 8;
            default: return 1;
        }
    }

    private int reverse(int value, int bits) {
        int result = 0;
        for (int index = 0; index < bits; index++) result = (result << 1) | ((value >> index) & 1);
        return result;
    }
}
