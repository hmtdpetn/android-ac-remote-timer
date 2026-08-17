package app.smartremote.timer.ir;

import java.util.ArrayList;
import java.util.List;

/**
 * Daikin 280-bit / 35-byte protocol used by many ARC433-family remotes.
 *
 * The timing and state layout are an independent Java implementation of the
 * public IRremoteESP8266 IRDaikinESP protocol description. This is one
 * candidate only; Daikin has several incompatible message variants.
 */
public final class Daikin280Protocol implements AcProtocol {
    public static final int STATE_LENGTH = 35;
    public static final int CARRIER_FREQUENCY_HZ = 38000;

    private static final int SECTION_1_LENGTH = 8;
    private static final int SECTION_2_LENGTH = 8;
    private static final int SECTION_3_LENGTH = STATE_LENGTH - SECTION_1_LENGTH - SECTION_2_LENGTH;
    private static final int HEADER_LENGTH_BITS = 5;
    private static final int HEADER_MARK_US = 3650;
    private static final int HEADER_SPACE_US = 1623;
    private static final int BIT_MARK_US = 428;
    private static final int ZERO_SPACE_US = 428;
    private static final int ONE_SPACE_US = 1280;
    private static final int GAP_US = 29000;
    private static final int SWING_ON = 0x0F;

    @Override
    public String getId() {
        return "DAIKIN_280";
    }

    @Override
    public String getDescription() {
        return "Daikin 280-bit / ARC433 candidate (38 kHz)";
    }

    @Override
    public IrFrame encode(AcState state) {
        if (state == null) {
            throw new IllegalArgumentException("state must not be null");
        }
        byte[] raw = buildState(state);
        return new IrFrame(getId(), CARRIER_FREQUENCY_HZ, buildTimings(raw), raw);
    }

    /** Build the 35-byte state and all three checksums without transmitting. */
    public static byte[] buildState(AcState state) {
        if (state == null) {
            throw new IllegalArgumentException("state must not be null");
        }
        byte[] raw = new byte[STATE_LENGTH];

        // Fixed section prefixes from the ARC433-family protocol.
        raw[0] = (byte) 0x11;
        raw[1] = (byte) 0xDA;
        raw[2] = (byte) 0x27;
        raw[4] = (byte) 0xC5;
        raw[8] = (byte) 0x11;
        raw[9] = (byte) 0xDA;
        raw[10] = (byte) 0x27;
        raw[12] = (byte) 0x42;
        raw[16] = (byte) 0x11;
        raw[17] = (byte) 0xDA;
        raw[18] = (byte) 0x27;
        raw[31] = (byte) 0xC0;

        if (state.comfort) {
            raw[6] = (byte) (raw[6] | 0x10);
        }

        int mode = modeCode(state.mode);
        int power = state.power ? 0x01 : 0x00;
        raw[21] = (byte) (power | 0x08 | (mode << 4));
        raw[22] = (byte) Math.round(state.temperatureC * 2.0f);

        int fan = fanCode(state.fan);
        int swingVertical = state.swingVertical ? SWING_ON : 0;
        int swingHorizontal = state.swingHorizontal ? SWING_ON : 0;
        raw[24] = (byte) ((fan << 4) | swingVertical);
        raw[25] = (byte) swingHorizontal;

        // 0x600 is the unused timer sentinel used by the upstream protocol.
        raw[27] = (byte) 0x06;
        raw[28] = (byte) 0x60;

        boolean quiet = state.quiet;
        boolean powerful = state.turbo && !quiet;
        boolean econo = state.econo && !quiet && !powerful;
        if (powerful) {
            raw[29] = (byte) (raw[29] | 0x01);
        }
        if (quiet) {
            raw[29] = (byte) (raw[29] | 0x20);
        }
        if (state.sensor) {
            raw[32] = (byte) (raw[32] | 0x02);
        }
        if (econo) {
            raw[32] = (byte) (raw[32] | 0x04);
        }
        if (state.mold) {
            raw[33] = (byte) (raw[33] | 0x02);
        }

        applyChecksums(raw);
        return raw;
    }

    public static boolean validChecksum(byte[] state) {
        if (state == null || state.length != STATE_LENGTH) {
            return false;
        }
        return (state[7] & 0xFF) == sum(state, 0, 7)
                && (state[15] & 0xFF) == sum(state, 8, 7)
                && (state[34] & 0xFF) == sum(state, 16, 18);
    }

    private static void applyChecksums(byte[] raw) {
        raw[7] = (byte) sum(raw, 0, SECTION_1_LENGTH - 1);
        raw[15] = (byte) sum(raw, SECTION_1_LENGTH, SECTION_2_LENGTH - 1);
        raw[34] = (byte) sum(raw, SECTION_1_LENGTH + SECTION_2_LENGTH, SECTION_3_LENGTH - 1);
    }

    private static int sum(byte[] bytes, int offset, int length) {
        int result = 0;
        for (int index = 0; index < length; index++) {
            result = (result + (bytes[offset + index] & 0xFF)) & 0xFF;
        }
        return result;
    }

    private static int modeCode(AcState.Mode mode) {
        switch (mode) {
            case AUTO:
                return 0;
            case DRY:
                return 2;
            case COOL:
                return 3;
            case HEAT:
                return 4;
            case FAN_ONLY:
                return 6;
            default:
                return 0;
        }
    }

    private static int fanCode(AcState.Fan fan) {
        switch (fan) {
            case AUTO:
                return 0x0A;
            case QUIET:
                return 0x0B;
            case LEVEL_1:
                return 3;
            case LEVEL_2:
                return 4;
            case LEVEL_3:
                return 5;
            case LEVEL_4:
                return 6;
            case LEVEL_5:
                return 7;
            default:
                return 0x0A;
        }
    }

    /** Build alternating mark/space microseconds; this method never transmits. */
    public static int[] buildTimings(byte[] raw) {
        if (raw == null || raw.length != STATE_LENGTH) {
            throw new IllegalArgumentException("Daikin 280-bit state must contain 35 bytes");
        }
        List<Integer> timings = new ArrayList<Integer>(584);

        appendBits(timings, 0, HEADER_LENGTH_BITS, BIT_MARK_US, ZERO_SPACE_US, ONE_SPACE_US);
        timings.add(BIT_MARK_US);
        timings.add(ZERO_SPACE_US + GAP_US);

        appendSection(timings, raw, 0, SECTION_1_LENGTH);
        appendSection(timings, raw, SECTION_1_LENGTH, SECTION_2_LENGTH);
        appendSection(timings, raw, SECTION_1_LENGTH + SECTION_2_LENGTH, SECTION_3_LENGTH);

        int[] result = new int[timings.size()];
        for (int index = 0; index < timings.size(); index++) {
            result[index] = timings.get(index);
        }
        return result;
    }

    private static void appendSection(List<Integer> timings, byte[] raw, int offset, int length) {
        timings.add(HEADER_MARK_US);
        timings.add(HEADER_SPACE_US);
        appendBytes(timings, raw, offset, length);
        timings.add(BIT_MARK_US);
        timings.add(ZERO_SPACE_US + GAP_US);
    }

    private static void appendBytes(List<Integer> timings, byte[] raw, int offset, int length) {
        for (int byteIndex = 0; byteIndex < length; byteIndex++) {
            int value = raw[offset + byteIndex] & 0xFF;
            for (int bit = 0; bit < 8; bit++) {
                timings.add(BIT_MARK_US);
                timings.add((value & (1 << bit)) == 0 ? ZERO_SPACE_US : ONE_SPACE_US);
            }
        }
    }

    private static void appendBits(List<Integer> timings, int value, int bitCount,
                                   int mark, int zeroSpace, int oneSpace) {
        for (int bit = 0; bit < bitCount; bit++) {
            timings.add(mark);
            timings.add((value & (1 << bit)) == 0 ? zeroSpace : oneSpace);
        }
    }
}
