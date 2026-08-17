package app.smartremote.timer.ir;

import java.util.ArrayList;
import java.util.List;

/** Shared helpers for building alternating mark/space arrays. */
final class PulseBuilder {
    private final List<Integer> values = new ArrayList<Integer>();

    PulseBuilder add(int mark, int space) {
        values.add(mark); values.add(space); return this;
    }

    PulseBuilder byteLsb(int value, int mark, int oneSpace, int zeroSpace) {
        for (int bit = 0; bit < 8; bit++) add(mark, ((value >> bit) & 1) != 0 ? oneSpace : zeroSpace);
        return this;
    }

    PulseBuilder byteMsb(int value, int mark, int oneSpace, int zeroSpace) {
        for (int bit = 7; bit >= 0; bit--) add(mark, ((value >> bit) & 1) != 0 ? oneSpace : zeroSpace);
        return this;
    }

    PulseBuilder bitsLsb(int value, int count, int mark, int oneSpace, int zeroSpace) {
        for (int bit = 0; bit < count; bit++) add(mark, ((value >> bit) & 1) != 0 ? oneSpace : zeroSpace);
        return this;
    }

    int[] build() {
        int[] result = new int[values.size()];
        for (int i = 0; i < result.length; i++) result[i] = values.get(i);
        return result;
    }

    static int reverse8(int value) {
        int result = 0;
        for (int i = 0; i < 8; i++) result = (result << 1) | ((value >> i) & 1);
        return result;
    }
}
