package app.smartremote.timer.ir;

/** Mitsubishi Electric 144-bit full-state protocol. */
public final class MitsubishiProtocol implements AcProtocol {
    @Override public String getId() { return "MITSUBISHI_AC_144"; }
    @Override public String getDescription() { return "Mitsubishi Electric 144-bit / SG15 family"; }

    @Override public IrFrame encode(AcState state) {
        byte[] raw = new byte[18];
        int[] reset = new int[]{0x23,0xCB,0x26,0x01,0x00,0x20,0x08,0x06,0x30,0x45,0x67};
        for (int i = 0; i < reset.length; i++) raw[i] = (byte) reset[i];
        if (state.power) raw[5] |= 0x20; else raw[5] &= ~0x20;
        int mode = mode(state.mode);
        raw[6] = (byte) ((raw[6] & 0xC7) | (mode << 3));
        int celsius = Math.max(16, Math.min(31, Math.round(state.temperatureC)));
        raw[7] = (byte) ((raw[7] & 0xE0) | (celsius - 16));
        raw[8] = (byte) modeByte(state.mode);
        raw[8] = (byte) ((raw[8] & 0x0F) | ((state.swingHorizontal ? 8 : 3) << 4));
        int fan = fan(state.fan);
        int vane = state.swingVertical ? 7 : 0;
        raw[9] = (byte) ((fan & 7) | ((vane & 7) << 3) | (fan == 0 ? 0x80 : 0));
        int sum = 0;
        for (int i = 0; i < 17; i++) sum = (sum + (raw[i] & 0xFF)) & 0xFF;
        raw[17] = (byte) sum;

        PulseBuilder p = new PulseBuilder();
        append(p, raw); append(p, raw);
        return new IrFrame(getId(), 38000, p.build(), raw);
    }

    private void append(PulseBuilder p, byte[] raw) {
        p.add(3400,1750);
        for (byte value : raw) p.byteLsb(value & 0xFF,450,1300,420);
        p.add(440,15500);
    }

    private int mode(AcState.Mode value) {
        switch (value) { case HEAT:return 1;case DRY:return 2;case COOL:return 3;
            case FAN_ONLY:return 7;default:return 4; }
    }
    private int modeByte(AcState.Mode value) {
        switch (value) { case COOL:return 0x36;case DRY:return 0x32;case FAN_ONLY:return 0x37;default:return 0x30; }
    }
    private int fan(AcState.Fan value) {
        switch (value) { case LEVEL_1:return 1;case LEVEL_2:return 2;case LEVEL_3:return 3;
            case LEVEL_4:case LEVEL_5:return 4;case QUIET:return 5;default:return 0; }
    }
}
