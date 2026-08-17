package app.smartremote.timer.ir;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Brand-facing registry. Each brand exposes every encoder currently ported. */
public final class BrandProtocolLibrary {
    private static final Map<String, List<AcProtocol>> NATIVE_BY_BRAND = loadNative();

    private BrandProtocolLibrary() { }

    public static List<AcProtocol> forBrand(String brand) {
        List<AcProtocol> result = new ArrayList<AcProtocol>();
        if ("大金".equals(brand)) result.addAll(DaikinProtocolLibrary.all());
        if ("格力".equals(brand)) {
            result.add(new GreeProtocol("YAW1F"));
            result.add(new GreeProtocol("YBOFB"));
            result.add(new GreeProtocol("YX1FSF"));
        }
        if ("美的".equals(brand)) result.add(new MideaProtocol());
        if ("海尔".equals(brand)) result.add(new HaierProtocol());
        if ("海信".equals(brand)) result.add(new Kelon168Protocol());
        if ("奥克斯".equals(brand)) result.add(new ElectraProtocol());
        if ("松下".equals(brand)) {
            result.add(new PanasonicProtocol("DKE"));
            result.add(new PanasonicProtocol("JKE"));
            result.add(new PanasonicProtocol("LKE"));
            result.add(new PanasonicProtocol("NKE"));
            result.add(new PanasonicProtocol("CKP"));
            result.add(new PanasonicProtocol("RKR"));
        }
        if ("三菱".equals(brand)) {
            result.add(new MitsubishiProtocol());
            result.add(new Mitsubishi136Protocol());
            result.add(new Mitsubishi112Protocol());
        }
        if ("日立".equals(brand)) result.add(new HitachiProtocol());
        if ("TCL".equals(brand)) {
            result.add(new Tcl112Protocol("TAC09CHSD"));
            result.add(new Tcl112Protocol("GZ055BE1"));
        }
        List<AcProtocol> nativeProtocols = NATIVE_BY_BRAND.get(brand);
        if (nativeProtocols != null) result.addAll(nativeProtocols);
        addAliasedJavaProtocols(brand, result);
        Map<String, AcProtocol> unique = new LinkedHashMap<String, AcProtocol>();
        for (AcProtocol protocol : result) unique.put(protocol.getId(), protocol);
        return Collections.unmodifiableList(new ArrayList<AcProtocol>(unique.values()));
    }

    /** Every brand exposed by either the Java-tested set or upstream IRac. */
    public static List<String[]> brands() {
        Map<String, String> names = new LinkedHashMap<String, String>();
        names.put("奥克斯", "AUX"); names.put("大金", "Daikin");
        names.put("格力", "Gree"); names.put("海尔", "Haier");
        names.put("海信", "Hisense / Kelon"); names.put("美的", "Midea");
        names.put("日立", "Hitachi"); names.put("三菱", "Mitsubishi Electric");
        names.put("三菱重工", "Mitsubishi Heavy"); names.put("松下", "Panasonic");
        names.put("TCL", "TCL");
        for (String brand : NATIVE_BY_BRAND.keySet()) {
            if (!names.containsKey(brand)) names.put(brand, brand);
        }
        for (String brand : ProtocolBrandAliases.allBrands()) {
            if (!names.containsKey(brand)) names.put(brand, brand);
        }
        List<String[]> result = new ArrayList<String[]>();
        for (Map.Entry<String, String> entry : names.entrySet()) {
            result.add(new String[]{entry.getKey(), entry.getValue()});
        }
        Collections.sort(result, new Comparator<String[]>() {
            public int compare(String[] left, String[] right) {
                return left[1].compareToIgnoreCase(right[1]);
            }
        });
        return Collections.unmodifiableList(result);
    }

    public static AcProtocol findById(String id) {
        if (id != null) {
            if (id.startsWith("GREE_")) return new GreeProtocol(id.substring("GREE_".length()));
            if (id.startsWith("MIDEA_")) return new MideaProtocol();
            if (id.startsWith("HAIER_")) return new HaierProtocol();
            if (id.startsWith("KELON168_")) return new Kelon168Protocol();
            if (id.startsWith("ELECTRA_AUX_")) return new ElectraProtocol();
            if (id.startsWith("PANASONIC_AC_216_")) return new PanasonicProtocol(id.substring("PANASONIC_AC_216_".length()));
            if ("MITSUBISHI_136".equals(id)) return new Mitsubishi136Protocol();
            if ("MITSUBISHI_112".equals(id)) return new Mitsubishi112Protocol();
            if (id.startsWith("MITSUBISHI_")) return new MitsubishiProtocol();
            if (id.startsWith("HITACHI_")) return new HitachiProtocol();
            if (id.startsWith("TCL_112_")) return new Tcl112Protocol(id.substring("TCL_112_".length()));
            if ("TCL_112".equals(id)) return new Tcl112Protocol();
            if (id.startsWith("NATIVE_")) {
                String[] parts = id.split("_");
                if (parts.length == 3) {
                    int protocol = Integer.parseInt(parts[1]);
                    int model = Integer.parseInt(parts[2]);
                    return new NativeAcProtocol(protocol, model, "IRac " + protocol);
                }
            }
        }
        return DaikinProtocolLibrary.findById(id);
    }

    private static Map<String, List<AcProtocol>> loadNative() {
        Map<String, List<AcProtocol>> result = new LinkedHashMap<String, List<AcProtocol>>();
        for (String entry : NativeProtocolBridge.listProtocols()) {
            String[] parts = entry.split("\\|", 4);
            if (parts.length != 4) continue;
            int protocol; int model;
            try { protocol = Integer.parseInt(parts[0]); model = Integer.parseInt(parts[2]); }
            catch (NumberFormatException error) { continue; }
            String name = parts[1];
            if (alreadyCoveredInJava(name, model)) continue;
            String description = "Default".equals(parts[3]) ? name : name + " · " + parts[3];
            NativeAcProtocol candidate = new NativeAcProtocol(protocol, model, description);
            List<String> brands = ProtocolBrandAliases.forProtocol(name);
            if (brands.isEmpty()) brands.add(brandForProtocol(name));
            for (String brand : brands) {
                List<AcProtocol> protocols = result.get(brand);
                if (protocols == null) {
                    protocols = new ArrayList<AcProtocol>();
                    result.put(brand, protocols);
                }
                protocols.add(candidate);
            }
        }
        return result;
    }

    private static void addAliasedJavaProtocols(String brand, List<AcProtocol> result) {
        for (String family : ProtocolBrandAliases.protocolsForBrand(brand)) {
            if ("GREE".equals(family)) {
                result.add(new GreeProtocol("YAW1F"));
                result.add(new GreeProtocol("YBOFB"));
                result.add(new GreeProtocol("YX1FSF"));
            } else if ("MIDEA".equals(family)) result.add(new MideaProtocol());
            else if ("HAIER".equals(family)) result.add(new HaierProtocol());
            else if ("KELON".equals(family)) result.add(new Kelon168Protocol());
            else if ("ELECTRA".equals(family)) result.add(new ElectraProtocol());
            else if ("PANASONIC".equals(family)) {
                result.add(new PanasonicProtocol("DKE")); result.add(new PanasonicProtocol("JKE"));
                result.add(new PanasonicProtocol("LKE")); result.add(new PanasonicProtocol("NKE"));
                result.add(new PanasonicProtocol("CKP")); result.add(new PanasonicProtocol("RKR"));
            } else if ("MITSUBISHI".equals(family)) {
                result.add(new MitsubishiProtocol()); result.add(new Mitsubishi136Protocol());
                result.add(new Mitsubishi112Protocol());
            } else if ("HITACHI".equals(family)) result.add(new HitachiProtocol());
            else if ("TCL".equals(family)) {
                result.add(new Tcl112Protocol("TAC09CHSD"));
                result.add(new Tcl112Protocol("GZ055BE1"));
            } else if ("DAIKIN".equals(family)) result.addAll(DaikinProtocolLibrary.all());
        }
    }

    private static boolean alreadyCoveredInJava(String name, int model) {
        return "DAIKIN".equals(name) || "DAIKIN2".equals(name)
                || "DAIKIN64".equals(name) || "DAIKIN128".equals(name)
                || "DAIKIN152".equals(name) || "DAIKIN160".equals(name)
                || "DAIKIN176".equals(name) || "DAIKIN216".equals(name)
                || "DAIKIN312".equals(name) || "GREE".equals(name)
                || "MIDEA".equals(name) || "HAIER_AC".equals(name)
                || "KELON168".equals(name) || "ELECTRA_AC".equals(name)
                || "PANASONIC_AC".equals(name) || "MITSUBISHI_AC".equals(name)
                || "MITSUBISHI136".equals(name) || "MITSUBISHI112".equals(name)
                || ("HITACHI_AC1".equals(name) && model == 1)
                || "TCL112AC".equals(name);
    }

    private static String brandForProtocol(String name) {
        if (name.startsWith("DAIKIN")) return "大金";
        if (name.startsWith("HAIER")) return "海尔";
        if (name.startsWith("HITACHI")) return "日立";
        if (name.startsWith("KELON")) return "海信";
        if (name.startsWith("MIDEA")) return "美的";
        if (name.startsWith("MITSUBISHI_HEAVY")) return "三菱重工";
        if (name.startsWith("MITSUBISHI")) return "三菱";
        if (name.startsWith("PANASONIC")) return "松下";
        if (name.startsWith("TCL")) return "TCL";
        if (name.startsWith("ELECTRA")) return "奥克斯";
        if (name.startsWith("FUJITSU")) return "富士通";
        if (name.startsWith("SAMSUNG")) return "三星";
        if (name.startsWith("TOSHIBA")) return "东芝";
        if (name.startsWith("SHARP")) return "夏普";
        if (name.startsWith("SANYO")) return "三洋";
        if (name.startsWith("WHIRLPOOL")) return "惠而浦";
        if (name.startsWith("CARRIER")) return "开利";
        if (name.startsWith("BOSCH")) return "博世";
        if (name.startsWith("LG")) return "LG";
        if (name.startsWith("VOLTAS")) return "Voltas";
        return pretty(name);
    }

    private static String pretty(String name) {
        String value = name.replace("_AC", "").replace('_', ' ');
        StringBuilder result = new StringBuilder();
        for (String word : value.toLowerCase().split(" ")) {
            if (word.length() == 0) continue;
            if (result.length() > 0) result.append(' ');
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }
}
