package app.smartremote.timer.ir;

import java.util.Locale;

/** A complete carrier + mark/space frame ready for ConsumerIrManager. */
public final class IrFrame {
    private final String protocolId;
    private final int carrierFrequencyHz;
    private final int[] timingsMicros;
    private final byte[] stateBytes;

    public IrFrame(String protocolId, int carrierFrequencyHz,
                   int[] timingsMicros, byte[] stateBytes) {
        if (protocolId == null || timingsMicros == null || stateBytes == null) {
            throw new IllegalArgumentException("frame fields must not be null");
        }
        if (timingsMicros.length == 0 || (timingsMicros.length & 1) != 0) {
            throw new IllegalArgumentException("mark/space timings must be non-empty and even");
        }
        this.protocolId = protocolId;
        this.carrierFrequencyHz = carrierFrequencyHz;
        this.timingsMicros = timingsMicros.clone();
        this.stateBytes = stateBytes.clone();
    }

    public String getProtocolId() {
        return protocolId;
    }

    public int getCarrierFrequencyHz() {
        return carrierFrequencyHz;
    }

    public int[] getTimingsMicros() {
        return timingsMicros.clone();
    }

    public byte[] getStateBytes() {
        return stateBytes.clone();
    }

    public long getTotalDurationMicros() {
        long total = 0;
        for (int timing : timingsMicros) {
            total += timing;
        }
        return total;
    }

    public String getStateHex() {
        StringBuilder builder = new StringBuilder(stateBytes.length * 3);
        for (int index = 0; index < stateBytes.length; index++) {
            if (index > 0) {
                builder.append(' ');
            }
            builder.append(String.format(Locale.US, "%02X", stateBytes[index] & 0xFF));
        }
        return builder.toString();
    }

    public String getTimingPreview(int count) {
        int limit = Math.min(Math.max(count, 0), timingsMicros.length);
        StringBuilder builder = new StringBuilder();
        builder.append('[');
        for (int index = 0; index < limit; index++) {
            if (index > 0) {
                builder.append(", ");
            }
            builder.append(timingsMicros[index]);
        }
        if (limit < timingsMicros.length) {
            builder.append(", ...");
        }
        return builder.append(']').toString();
    }
}
