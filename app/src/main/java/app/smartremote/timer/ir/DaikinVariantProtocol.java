package app.smartremote.timer.ir;

import java.util.ArrayList;
import java.util.List;

/**
 * Encoders for the other public Daikin message families.
 *
 * These are independent protocol candidates, not a claim that every Daikin
 * indoor unit accepts every state layout.  The UI therefore exposes them one
 * at a time and requires a fresh confirmation before a frame is transmitted.
 */
public final class DaikinVariantProtocol implements AcProtocol {
    public enum Variant {
        DAIKIN2,
        DAIKIN312,
        DAIKIN216,
        DAIKIN160,
        DAIKIN176,
        DAIKIN128,
        DAIKIN152,
        DAIKIN64
    }

    private static final int COMMON_FREQUENCY_HZ = 38000;
    private static final int DAIKIN2_FREQUENCY_HZ = 36700;

    private final Variant variant;
    private final String id;
    private final String description;
    private final int carrierFrequencyHz;

    public DaikinVariantProtocol(Variant variant, String id, String description,
                                 int carrierFrequencyHz) {
        if (variant == null || id == null || description == null) {
            throw new IllegalArgumentException("protocol metadata must not be null");
        }
        this.variant = variant;
        this.id = id;
        this.description = description;
        this.carrierFrequencyHz = carrierFrequencyHz;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public IrFrame encode(AcState state) {
        if (state == null) {
            throw new IllegalArgumentException("state must not be null");
        }
        switch (variant) {
            case DAIKIN2:
                return encodeDaikin2(state);
            case DAIKIN312:
                return encodeDaikin312(state);
            case DAIKIN216:
                return encodeDaikin216(state);
            case DAIKIN160:
                return encodeDaikin160(state);
            case DAIKIN176:
                return encodeDaikin176(state);
            case DAIKIN128:
                return encodeDaikin128(state);
            case DAIKIN152:
                return encodeDaikin152(state);
            case DAIKIN64:
                return encodeDaikin64(state);
            default:
                throw new IllegalStateException("Unhandled Daikin variant: " + variant);
        }
    }

    private IrFrame encodeDaikin2(AcState state) {
        byte[] raw = buildDaikin2(state);
        int[] timings = buildTwoSectionTimings(raw, 20, 19,
                3500, 1728, 460, 420, 1270, 35204);
        return new IrFrame(id, carrierFrequencyHz, timings, raw);
    }

    private IrFrame encodeDaikin312(AcState state) {
        byte[] raw = buildDaikin312(state);
        int[] timings = buildDaikin312Timings(raw);
        return new IrFrame(id, carrierFrequencyHz, timings, raw);
    }

    private IrFrame encodeDaikin216(AcState state) {
        byte[] raw = buildDaikin216(state);
        int[] timings = buildTwoSectionTimings(raw, 8, 19,
                3440, 1750, 420, 450, 1300, 29650);
        return new IrFrame(id, COMMON_FREQUENCY_HZ, timings, raw);
    }

    private IrFrame encodeDaikin160(AcState state) {
        byte[] raw = buildDaikin160(state);
        int[] timings = buildTwoSectionTimings(raw, 7, 13,
                5000, 2145, 342, 700, 1786, 29650);
        return new IrFrame(id, COMMON_FREQUENCY_HZ, timings, raw);
    }

    private IrFrame encodeDaikin176(AcState state) {
        byte[] raw = buildDaikin176(state);
        int[] timings = buildTwoSectionTimings(raw, 7, 15,
                5070, 2140, 370, 710, 1780, 29410);
        return new IrFrame(id, COMMON_FREQUENCY_HZ, timings, raw);
    }

    private IrFrame encodeDaikin128(AcState state) {
        byte[] raw = buildDaikin128(state);
        List<Integer> timings = new ArrayList<Integer>(300);
        timings.add(9800);
        timings.add(9800);
        timings.add(9800);
        timings.add(9800);
        appendSection(timings, raw, 0, 8, 4600, 2500,
                350, 382, 954, 20300, true, true);
        appendSection(timings, raw, 8, 8, 0, 0,
                350, 382, 954, 20300, false, true);
        return new IrFrame(id, COMMON_FREQUENCY_HZ, toIntArray(timings), raw);
    }

    private IrFrame encodeDaikin152(AcState state) {
        byte[] raw = buildDaikin152(state);
        List<Integer> timings = new ArrayList<Integer>(170);
        appendBits(timings, 0, 5, 433, 433, 1529);
        timings.add(433);
        timings.add(25182);
        appendSection(timings, raw, 0, 19, 3492, 1718,
                433, 433, 1529, 25182, true, true);
        return new IrFrame(id, COMMON_FREQUENCY_HZ, toIntArray(timings), raw);
    }

    private IrFrame encodeDaikin64(AcState state) {
        long rawValue = buildDaikin64(state);
        byte[] raw = longToLittleEndianBytes(rawValue);
        List<Integer> timings = new ArrayList<Integer>(150);
        timings.add(9800);
        timings.add(9800);
        timings.add(9800);
        timings.add(9800);
        appendLongBits(timings, rawValue, 64, 4600, 2500,
                350, 382, 954, 20300, true);
        timings.add(4600);
        timings.add(100000);
        return new IrFrame(id, COMMON_FREQUENCY_HZ, toIntArray(timings), raw);
    }

    private static byte[] buildDaikin2(AcState state) {
        byte[] raw = new byte[39];
        raw[0] = (byte) 0x11;
        raw[1] = (byte) 0xDA;
        raw[2] = (byte) 0x27;
        raw[4] = (byte) 0x01;
        raw[6] = (byte) 0xC0;
        raw[7] = (byte) 0x70;
        raw[8] = (byte) 0x08;
        raw[9] = (byte) 0x0C;
        raw[10] = (byte) 0x80;
        raw[11] = (byte) 0x04;
        raw[12] = (byte) 0xB0;
        raw[13] = (byte) 0x16;
        raw[14] = (byte) 0x24;
        raw[17] = (byte) 0xBE;
        raw[18] = (byte) 0xD0;
        raw[20] = (byte) 0x11;
        raw[21] = (byte) 0xDA;
        raw[22] = (byte) 0x27;
        raw[25] = (byte) 0x08;
        raw[28] = (byte) 0xA0;
        raw[35] = (byte) 0xC1;
        raw[36] = (byte) 0x80;
        raw[37] = (byte) 0x60;

        raw[6] = (byte) ((raw[6] & 0x0F) | (state.power ? 0 : 0x80));
        raw[25] = (byte) (0x08 | (state.power ? 0x01 : 0x00)
                | (commonMode(state.mode) << 4));
        int temperature = state.mode == AcState.Mode.COOL
                ? clamp(Math.round(state.temperatureC), 18, 32)
                : clamp(Math.round(state.temperatureC), 10, 32);
        raw[26] = (byte) ((raw[26] & 0x01) | ((temperature & 0x3F) << 1));
        raw[28] = (byte) ((commonFan(state) << 4)
                | (state.swingVertical ? 0x0F : 0x0E));
        raw[17] = (byte) (state.swingHorizontal ? 0xBE : 0xBF);
        raw[33] = 0;
        if (state.turbo && !state.quiet) {
            raw[33] |= 0x01;
        }
        if (state.quiet) {
            raw[33] |= 0x20;
        }
        if (state.mold) {
            raw[8] = (byte) (raw[8] | 0x08);
        }
        if (state.econo) {
            raw[36] = (byte) (raw[36] | 0x04);
        }
        raw[19] = (byte) sum(raw, 0, 19);
        raw[38] = (byte) sum(raw, 20, 18);
        return raw;
    }

    private static byte[] buildDaikin312(AcState state) {
        byte[] raw = new byte[39];
        raw[0] = (byte) 0x11;
        raw[1] = (byte) 0xDA;
        raw[2] = (byte) 0x27;
        raw[3] = 0;
        raw[4] = (byte) 0x02;
        raw[5] = (byte) 0x58;
        raw[6] = (byte) (state.power ? 0x64 : 0xE4);
        raw[7] = 0;
        raw[8] = (byte) 0x64;
        raw[9] = 0;
        raw[12] = 0;
        raw[14] = 0;
        raw[19] = 0;
        raw[20] = (byte) 0x11;
        raw[21] = (byte) 0xDA;
        raw[22] = (byte) 0x27;
        raw[23] = 0;
        raw[24] = 0;
        raw[25] = (byte) (0x08 | (state.power ? 0x01 : 0x00)
                | (commonMode(state.mode) << 4));
        int temperature = Math.round(state.temperatureC * 2.0f);
        raw[26] = (byte) clamp(temperature, 20, 64);
        raw[27] = 0;
        raw[28] = (byte) ((commonFan(state) << 4)
                | (state.swingVertical ? 0x0F : 0x00));
        raw[29] = (byte) (state.swingHorizontal ? 0x0F : 0x00);
        raw[31] = (byte) 0x06;
        raw[32] = (byte) 0x60;
        raw[33] = 0;
        if (state.turbo && !state.quiet) {
            raw[33] |= 0x01;
        }
        if (state.quiet) {
            raw[33] |= 0x20;
        }
        raw[35] = (byte) 0xC5;
        raw[36] = (byte) (state.econo ? 0x04 : 0x00);
        if (state.mold) {
            raw[8] = (byte) (raw[8] | 0x08);
        }
        raw[37] = (byte) 0x08;
        raw[19] = (byte) sum(raw, 0, 19);
        raw[38] = (byte) sum(raw, 20, 18);
        return raw;
    }

    private static byte[] buildDaikin216(AcState state) {
        byte[] raw = new byte[27];
        raw[0] = (byte) 0x11;
        raw[1] = (byte) 0xDA;
        raw[2] = (byte) 0x27;
        raw[3] = (byte) 0xF0;
        raw[8] = (byte) 0x11;
        raw[9] = (byte) 0xDA;
        raw[10] = (byte) 0x27;
        raw[23] = (byte) 0xC0;
        raw[13] = (byte) (0x08 | (state.power ? 0x01 : 0x00)
                | (commonMode(state.mode) << 4));
        raw[14] = (byte) (clamp(Math.round(state.temperatureC), 10, 32) << 1);
        raw[16] = (byte) ((commonFan(state) << 4)
                | (state.swingVertical ? 0x0F : 0x00));
        raw[17] = (byte) (state.swingHorizontal ? 0x0F : 0x00);
        raw[21] = (byte) (state.turbo && !state.quiet ? 0x01 : 0x00);
        raw[7] = (byte) sum(raw, 0, 7);
        raw[26] = (byte) sum(raw, 8, 18);
        return raw;
    }

    private static byte[] buildDaikin160(AcState state) {
        byte[] raw = new byte[20];
        raw[0] = (byte) 0x11;
        raw[1] = (byte) 0xDA;
        raw[2] = (byte) 0x27;
        raw[3] = (byte) 0xF0;
        raw[4] = (byte) 0x0D;
        raw[7] = (byte) 0x11;
        raw[8] = (byte) 0xDA;
        raw[9] = (byte) 0x27;
        raw[11] = (byte) 0xD3;
        raw[12] = (byte) 0x30;
        raw[13] = (byte) 0x11;
        raw[16] = (byte) 0x1E;
        raw[17] = (byte) 0x0A;
        raw[18] = (byte) 0x08;
        raw[12] = (byte) (0x08 | (state.power ? 0x01 : 0x00)
                | (commonMode(state.mode) << 4));
        raw[13] = (byte) (state.swingVertical ? 0xF0 : 0x00);
        raw[16] = (byte) (clamp(Math.round(state.temperatureC), 10, 32) << 1);
        raw[17] = (byte) commonFan(state);
        raw[6] = (byte) sum(raw, 0, 6);
        raw[19] = (byte) sum(raw, 7, 12);
        return raw;
    }

    private static byte[] buildDaikin176(AcState state) {
        byte[] raw = new byte[22];
        raw[0] = (byte) 0x11;
        raw[1] = (byte) 0xDA;
        raw[2] = (byte) 0x17;
        raw[3] = (byte) 0x18;
        raw[4] = (byte) 0x04;
        raw[7] = (byte) 0x11;
        raw[8] = (byte) 0xDA;
        raw[9] = (byte) 0x17;
        raw[10] = (byte) 0x18;
        raw[12] = (byte) 0x73;
        raw[14] = (byte) 0x20;
        raw[18] = (byte) 0x16;
        raw[20] = (byte) 0x20;
        raw[14] = (byte) (0x08 | (state.power ? 0x01 : 0x00)
                | (daikin176Mode(state.mode) << 4));
        raw[17] = (byte) (clamp(Math.round(state.temperatureC), 10, 32) - 9);
        int fan = state.fan == AcState.Fan.LEVEL_1 ? 1 : 3;
        raw[18] = (byte) ((fan << 4) | (state.swingHorizontal ? 0x05 : 0x06));
        raw[6] = (byte) sum(raw, 0, 6);
        raw[21] = (byte) sum(raw, 7, 14);
        return raw;
    }

    private static byte[] buildDaikin128(AcState state) {
        byte[] raw = new byte[16];
        raw[0] = (byte) 0x16;
        raw[7] = (byte) 0x04;
        raw[8] = (byte) 0xA1;
        int mode = daikin128Mode(state.mode);
        int fan = daikin128Fan(state);
        raw[1] = (byte) ((mode & 0x0F) | ((fan & 0x0F) << 4));
        raw[6] = (byte) toBcd(clamp(Math.round(state.temperatureC), 16, 30));
        raw[7] = (byte) (0x04
                | (state.swingVertical ? 0x01 : 0x00)
                | (state.comfort ? 0x02 : 0x00)
                | (state.power ? 0x08 : 0x00));
        raw[9] = (byte) (state.econo ? 0x04 : 0x00);
        int firstChecksum = nibbleSum(raw, 0, 7) + (raw[7] & 0x0F);
        raw[7] = (byte) ((raw[7] & 0x0F) | ((firstChecksum & 0x0F) << 4));
        raw[15] = (byte) nibbleSum(raw, 8, 7);
        return raw;
    }

    private static byte[] buildDaikin152(AcState state) {
        byte[] raw = new byte[19];
        raw[0] = (byte) 0x11;
        raw[1] = (byte) 0xDA;
        raw[2] = (byte) 0x27;
        raw[15] = (byte) 0xC5;
        int temperature;
        if (state.mode == AcState.Mode.FAN_ONLY) {
            temperature = 0x60;
        } else if (state.mode == AcState.Mode.DRY) {
            temperature = 18;
        } else {
            temperature = clamp(Math.round(state.temperatureC), 10, 32);
        }
        raw[5] = (byte) (0x08 | (state.power ? 0x01 : 0x00)
                | (commonMode(state.mode) << 4));
        raw[6] = (byte) ((temperature & 0x7F) << 1);
        raw[8] = (byte) ((commonFan(state) << 4)
                | (state.swingVertical ? 0x0F : 0x00));
        raw[13] = (byte) ((state.turbo && !state.quiet ? 0x01 : 0x00)
                | (state.quiet ? 0x20 : 0x00));
        raw[16] = (byte) ((state.comfort ? 0x02 : 0x00)
                | (state.econo ? 0x04 : 0x00)
                | (state.sensor ? 0x08 : 0x00));
        raw[18] = (byte) sum(raw, 0, 18);
        return raw;
    }

    private static long buildDaikin64(AcState state) {
        byte[] raw = new byte[8];
        raw[0] = (byte) 0x16;
        int mode = state.mode == AcState.Mode.DRY ? 1
                : state.mode == AcState.Mode.FAN_ONLY ? 4
                : state.mode == AcState.Mode.HEAT ? 8 : 2;
        int fan;
        if (state.quiet) {
            fan = 9;
        } else if (state.turbo) {
            fan = 3;
        } else {
            switch (state.fan) {
                case AUTO: fan = 1; break;
                case LEVEL_1: fan = 8; break;
                case LEVEL_2: fan = 4; break;
                default: fan = 2; break;
            }
        }
        raw[1] = (byte) ((mode & 0x0F) | ((fan & 0x0F) << 4));
        raw[2] = 0;
        raw[3] = 0;
        raw[4] = (byte) 0x16;
        raw[5] = (byte) 0x16;
        raw[6] = (byte) toBcd(clamp(Math.round(state.temperatureC), 16, 30));
        raw[7] = (byte) (0x04
                | (state.swingVertical ? 0x01 : 0x00)
                | (state.comfort ? 0x02 : 0x00)
                | (state.power ? 0x08 : 0x00));
        int checksum = nibbleSum(raw, 0, 7) + (raw[7] & 0x0F);
        raw[7] = (byte) ((raw[7] & 0x0F) | ((checksum & 0x0F) << 4));
        long result = 0;
        for (int index = raw.length - 1; index >= 0; index--) {
            result = (result << 8) | (raw[index] & 0xFFL);
        }
        return result;
    }

    private static int commonMode(AcState.Mode mode) {
        switch (mode) {
            case DRY: return 2;
            case COOL: return 3;
            case HEAT: return 4;
            case FAN_ONLY: return 6;
            case AUTO:
            default: return 0;
        }
    }

    private static int commonFan(AcState state) {
        if (state.quiet || state.fan == AcState.Fan.QUIET) {
            return 0x0B;
        }
        switch (state.fan) {
            case AUTO: return 0x0A;
            case LEVEL_1: return 3;
            case LEVEL_2: return 4;
            case LEVEL_3: return 5;
            case LEVEL_4: return 6;
            case LEVEL_5: return 7;
            default: return 0x0A;
        }
    }

    private static int daikin176Mode(AcState.Mode mode) {
        switch (mode) {
            case FAN_ONLY: return 0;
            case HEAT: return 1;
            case COOL: return 2;
            case AUTO: return 3;
            case DRY: return 7;
            default: return 2;
        }
    }

    private static int daikin128Mode(AcState.Mode mode) {
        switch (mode) {
            case DRY: return 1;
            case COOL: return 2;
            case FAN_ONLY: return 4;
            case HEAT: return 8;
            case AUTO: return 10;
            default: return 2;
        }
    }

    private static int daikin128Fan(AcState state) {
        if (state.quiet || state.fan == AcState.Fan.QUIET) {
            return 9;
        }
        if (state.turbo) {
            return 3;
        }
        switch (state.fan) {
            case AUTO: return 1;
            case LEVEL_1: return 8;
            case LEVEL_2: return 4;
            case LEVEL_3:
            case LEVEL_4:
            case LEVEL_5: return 2;
            default: return 1;
        }
    }

    private static int[] buildDaikin312Timings(byte[] raw) {
        List<Integer> timings = new ArrayList<Integer>(650);
        timings.add(10024);
        timings.add(25180);
        appendSection(timings, raw, 0, 20, 3518, 1688,
                453, 414, 1275, 25100, true, true);
        appendSection(timings, raw, 20, 19, 3518, 1688,
                453, 414, 1275, 35512, true, true);
        return toIntArray(timings);
    }

    private static int[] buildTwoSectionTimings(byte[] raw, int firstLength,
                                                 int secondLength, int headerMark,
                                                 int headerSpace, int bitMark,
                                                 int zeroSpace, int oneSpace, int gap) {
        List<Integer> timings = new ArrayList<Integer>(700);
        appendSection(timings, raw, 0, firstLength, headerMark, headerSpace,
                bitMark, zeroSpace, oneSpace, gap, true, true);
        appendSection(timings, raw, firstLength, secondLength, headerMark, headerSpace,
                bitMark, zeroSpace, oneSpace, gap, true, true);
        return toIntArray(timings);
    }

    private static void appendSection(List<Integer> timings, byte[] raw, int offset,
                                      int length, int headerMark, int headerSpace,
                                      int bitMark, int zeroSpace, int oneSpace,
                                      int gap, boolean includeHeader,
                                      boolean includeFooter) {
        if (includeHeader) {
            timings.add(headerMark);
            timings.add(headerSpace);
        }
        appendBytes(timings, raw, offset, length, bitMark, zeroSpace, oneSpace);
        if (includeFooter) {
            timings.add(bitMark);
            timings.add(gap);
        }
    }

    private static void appendLongBits(List<Integer> timings, long value, int bitCount,
                                       int headerMark, int headerSpace, int bitMark,
                                       int zeroSpace, int oneSpace, int gap,
                                       boolean includeHeader) {
        if (includeHeader) {
            timings.add(headerMark);
            timings.add(headerSpace);
        }
        for (int bit = 0; bit < bitCount; bit++) {
            timings.add(bitMark);
            timings.add((value & (1L << bit)) == 0 ? zeroSpace : oneSpace);
        }
        timings.add(bitMark);
        timings.add(gap);
    }

    private static void appendBytes(List<Integer> timings, byte[] raw, int offset,
                                    int length, int bitMark, int zeroSpace,
                                    int oneSpace) {
        for (int byteIndex = 0; byteIndex < length; byteIndex++) {
            int value = raw[offset + byteIndex] & 0xFF;
            for (int bit = 0; bit < 8; bit++) {
                timings.add(bitMark);
                timings.add((value & (1 << bit)) == 0 ? zeroSpace : oneSpace);
            }
        }
    }

    private static void appendBits(List<Integer> timings, int value, int bitCount,
                                   int bitMark, int zeroSpace, int oneSpace) {
        for (int bit = 0; bit < bitCount; bit++) {
            timings.add(bitMark);
            timings.add((value & (1 << bit)) == 0 ? zeroSpace : oneSpace);
        }
    }

    private static int[] toIntArray(List<Integer> values) {
        int[] result = new int[values.size()];
        for (int index = 0; index < values.size(); index++) {
            result[index] = values.get(index);
        }
        return result;
    }

    private static byte[] longToLittleEndianBytes(long value) {
        byte[] result = new byte[8];
        for (int index = 0; index < result.length; index++) {
            result[index] = (byte) ((value >>> (index * 8)) & 0xFF);
        }
        return result;
    }

    private static int sum(byte[] values, int offset, int length) {
        int result = 0;
        for (int index = 0; index < length; index++) {
            result = (result + (values[offset + index] & 0xFF)) & 0xFF;
        }
        return result;
    }

    private static int nibbleSum(byte[] values, int offset, int length) {
        int result = 0;
        for (int index = 0; index < length; index++) {
            int value = values[offset + index] & 0xFF;
            result += value & 0x0F;
            result += (value >>> 4) & 0x0F;
        }
        return result;
    }

    private static int toBcd(int value) {
        return ((value / 10) << 4) | (value % 10);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

}
