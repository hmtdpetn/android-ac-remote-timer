package app.smartremote.timer.ir;

/** Protocol encoder contract. */
public interface AcProtocol {
    String getId();

    String getDescription();

    IrFrame encode(AcState state);
}
