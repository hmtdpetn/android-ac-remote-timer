package app.smartremote.timer.ir;

/**
 * Complete target state for one air conditioner command.
 *
 * The object is immutable so a scheduled command can retain an absolute
 * target rather than a relative operation such as "temperature +1".
 */
public final class AcState {
    public enum Mode {
        AUTO,
        COOL,
        DRY,
        HEAT,
        FAN_ONLY
    }

    public enum Fan {
        AUTO,
        LEVEL_1,
        LEVEL_2,
        LEVEL_3,
        LEVEL_4,
        LEVEL_5,
        QUIET
    }

    public final boolean power;
    public final Mode mode;
    public final float temperatureC;
    public final Fan fan;
    public final boolean swingVertical;
    public final boolean swingHorizontal;
    public final boolean quiet;
    public final boolean turbo;
    public final boolean econo;
    public final boolean sensor;
    public final boolean mold;
    public final boolean comfort;

    public AcState(
            boolean power,
            Mode mode,
            float temperatureC,
            Fan fan,
            boolean swingVertical,
            boolean swingHorizontal,
            boolean quiet,
            boolean turbo,
            boolean econo,
            boolean sensor,
            boolean mold,
            boolean comfort) {
        if (mode == null) {
            throw new IllegalArgumentException("mode must not be null");
        }
        if (fan == null) {
            throw new IllegalArgumentException("fan must not be null");
        }
        if (Float.isNaN(temperatureC) || Float.isInfinite(temperatureC)
                || temperatureC < 10.0f || temperatureC > 32.0f) {
            throw new IllegalArgumentException("temperature must be between 10 and 32 C");
        }
        this.power = power;
        this.mode = mode;
        this.temperatureC = temperatureC;
        this.fan = fan;
        this.swingVertical = swingVertical;
        this.swingHorizontal = swingHorizontal;
        this.quiet = quiet;
        this.turbo = turbo;
        this.econo = econo;
        this.sensor = sensor;
        this.mold = mold;
        this.comfort = comfort;
    }

    /** A conservative starting state; it is powered off to avoid surprises. */
    public static AcState defaultDaikin() {
        return new AcState(false, Mode.COOL, 26.0f, Fan.LEVEL_2,
                false, false, false, false, false, false, false, false);
    }

    public AcState withPower(boolean value) {
        return new AcState(value, mode, temperatureC, fan, swingVertical,
                swingHorizontal, quiet, turbo, econo, sensor, mold, comfort);
    }

    public AcState withMode(Mode value) {
        return new AcState(power, value, temperatureC, fan, swingVertical,
                swingHorizontal, quiet, turbo, econo, sensor, mold, comfort);
    }

    public AcState withTemperature(float value) {
        return new AcState(power, mode, value, fan, swingVertical,
                swingHorizontal, quiet, turbo, econo, sensor, mold, comfort);
    }

    public AcState withFan(Fan value) {
        return new AcState(power, mode, temperatureC, value, swingVertical,
                swingHorizontal, quiet, turbo, econo, sensor, mold, comfort);
    }

    public AcState withSwingVertical(boolean value) {
        return new AcState(power, mode, temperatureC, fan, value,
                swingHorizontal, quiet, turbo, econo, sensor, mold, comfort);
    }

    public AcState withSwingHorizontal(boolean value) {
        return new AcState(power, mode, temperatureC, fan, swingVertical,
                value, quiet, turbo, econo, sensor, mold, comfort);
    }

    public AcState withQuiet(boolean value) {
        return new AcState(power, mode, temperatureC, fan, swingVertical,
                swingHorizontal, value, turbo, econo, sensor, mold, comfort);
    }

    public AcState withTurbo(boolean value) {
        return new AcState(power, mode, temperatureC, fan, swingVertical,
                swingHorizontal, quiet, value, econo, sensor, mold, comfort);
    }

    public AcState withEcono(boolean value) {
        return new AcState(power, mode, temperatureC, fan, swingVertical,
                swingHorizontal, quiet, turbo, value, sensor, mold, comfort);
    }

    public AcState withSensor(boolean value) {
        return new AcState(power, mode, temperatureC, fan, swingVertical,
                swingHorizontal, quiet, turbo, econo, value, mold, comfort);
    }

    public AcState withMold(boolean value) {
        return new AcState(power, mode, temperatureC, fan, swingVertical,
                swingHorizontal, quiet, turbo, econo, sensor, value, comfort);
    }

    public AcState withComfort(boolean value) {
        return new AcState(power, mode, temperatureC, fan, swingVertical,
                swingHorizontal, quiet, turbo, econo, sensor, mold, value);
    }
}
