package app.smartremote.timer.ir;

/** Midea/Comfee/Pioneer 48-bit full-state protocol. */
public final class MideaProtocol implements AcProtocol {
    @Override public String getId() { return "MIDEA_48"; }
    @Override public String getDescription() { return "Midea 48-bit / RG57 family"; }

    @Override public IrFrame encode(AcState state) {
        byte[] raw = new byte[]{0, (byte) 0xFF, (byte) 0xFF, 0, 0, (byte) 0xA1};
        raw[3] = (byte) (Math.max(17, Math.min(30, Math.round(state.temperatureC))) - 17);
        raw[4] = (byte) (mode(state.mode) | (fan(state.fan) << 3)
                | (state.power ? 0x80 : 0));
        int sum = 0;
        for (int i = 1; i < 6; i++) sum += PulseBuilder.reverse8(raw[i] & 0xFF);
        raw[0] = (byte) PulseBuilder.reverse8((-sum) & 0xFF);

        PulseBuilder p = new PulseBuilder();
        appendPhase(p, raw, false);
        appendPhase(p, raw, true);
        appendSpecial(p, state.quiet ? 0xA212FFFFFF6EL : 0xA213FFFFFF6FL);
        return new IrFrame(getId(), 38000, p.build(), raw);
    }

    private void appendSpecial(PulseBuilder pulses, long value) {
        byte[] raw = new byte[6];
        for (int index = 0; index < raw.length; index++) raw[index] = (byte) (value >> (index * 8));
        appendPhase(pulses, raw, false);
        appendPhase(pulses, raw, true);
    }

    private void appendPhase(PulseBuilder p, byte[] raw, boolean inverted) {
        p.add(4480, 4480);
        for (int i = 5; i >= 0; i--) {
            int value = raw[i] & 0xFF;
            if (inverted) value = (~value) & 0xFF;
            p.byteMsb(value, 560, 1680, 560);
        }
        p.add(560, 5600);
    }

    private int mode(AcState.Mode value) {
        switch (value) {
            case COOL: return 0; case DRY: return 1; case HEAT: return 3;
            case FAN_ONLY: return 4; default: return 2;
        }
    }

    private int fan(AcState.Fan value) {
        switch (value) {
            case LEVEL_1: return 1; case LEVEL_2: case LEVEL_3: return 2;
            case LEVEL_4: case LEVEL_5: return 3; default: return 0;
        }
    }
}
