package app.smartremote.timer.ir;

import android.hardware.ConsumerIrManager;

/** The only class in the MVP that calls ConsumerIrManager.transmit(). */
public final class IrTransmitter {
    private final ConsumerIrManager manager;

    public IrTransmitter(ConsumerIrManager manager) {
        this.manager = manager;
    }

    public boolean isReady() {
        return manager != null && manager.hasIrEmitter();
    }

    /** Caller must perform its own user confirmation before invoking this. */
    public void transmit(IrFrame frame) {
        if (manager == null) {
            throw new IllegalStateException("ConsumerIrManager is unavailable");
        }
        if (!manager.hasIrEmitter()) {
            throw new IllegalStateException("No IR emitter is available");
        }
        manager.transmit(frame.getCarrierFrequencyHz(), frame.getTimingsMicros());
    }
}
