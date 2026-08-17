package app.smartremote.timer.ir;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Ordered, explicit list of Daikin candidates shown by the tester UI. */
public final class DaikinProtocolLibrary {
    private static final List<AcProtocol> ALL = buildAll();

    private DaikinProtocolLibrary() {
    }

    public static List<AcProtocol> all() {
        return ALL;
    }

    public static AcProtocol findById(String id) {
        if (id != null) {
            for (AcProtocol protocol : ALL) {
                if (id.equals(protocol.getId())) {
                    return protocol;
                }
            }
        }
        return ALL.get(0);
    }

    public static int indexOf(String id) {
        if (id != null) {
            for (int index = 0; index < ALL.size(); index++) {
                if (id.equals(ALL.get(index).getId())) {
                    return index;
                }
            }
        }
        return 0;
    }

    private static List<AcProtocol> buildAll() {
        List<AcProtocol> result = new ArrayList<AcProtocol>();
        result.add(new Daikin280Protocol());
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN2,
                "DAIKIN_2_312_36K7",
                "Daikin2 / ARC477A1 312-bit candidate (36.7 kHz)",
                36700));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN2,
                "DAIKIN_2_312_36K",
                "Daikin2 / ARC477A1 312-bit fallback (36 kHz)",
                36000));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN312,
                "DAIKIN_312_36K7",
                "Daikin312 / ARC466A67 312-bit candidate (36.7 kHz)",
                36700));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN312,
                "DAIKIN_312_36K",
                "Daikin312 / ARC466A67 312-bit fallback (36 kHz)",
                36000));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN216,
                "DAIKIN_216",
                "Daikin216 / ARC433B69 or ARC484A4 candidate (38 kHz)",
                38000));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN160,
                "DAIKIN_160",
                "Daikin160 / ARC423A5 candidate (38 kHz)",
                38000));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN176,
                "DAIKIN_176",
                "Daikin176 / BRC4C15x candidate (38 kHz)",
                38000));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN128,
                "DAIKIN_128",
                "Daikin128 / ARC433-family compact candidate (38 kHz)",
                38000));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN152,
                "DAIKIN_152",
                "Daikin152 / ARC480A5 candidate (38 kHz)",
                38000));
        result.add(new DaikinVariantProtocol(
                DaikinVariantProtocol.Variant.DAIKIN64,
                "DAIKIN_64_TOGGLE",
                "Daikin64 / DGS01 or FFN candidate; power is toggle (38 kHz)",
                38000));
        return Collections.unmodifiableList(result);
    }
}
