package app.smartremote.timer.ir;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Generated from the locked upstream SupportedProtocols.md table. */
final class ProtocolBrandAliases {
    private static final Map<String, List<String>> BY_PROTOCOL = create();
    private ProtocolBrandAliases() { }

    static List<String> forProtocol(String protocol) {
        List<String> result = new ArrayList<String>();
        int longest = -1;
        for (Map.Entry<String, List<String>> entry : BY_PROTOCOL.entrySet()) {
            if (!protocol.startsWith(entry.getKey())) continue;
            int length = entry.getKey().length();
            if (length > longest) { result.clear(); longest = length; }
            if (length == longest) result.addAll(entry.getValue());
        }
        return result;
    }

    static List<String> protocolsForBrand(String brand) {
        List<String> result = new ArrayList<String>();
        for (Map.Entry<String, List<String>> entry : BY_PROTOCOL.entrySet()) {
            if (entry.getValue().contains(brand)) result.add(entry.getKey());
        }
        return result;
    }

    static List<String> allBrands() {
        List<String> result = new ArrayList<String>();
        for (List<String> brands : BY_PROTOCOL.values()) {
            for (String brand : brands) if (!result.contains(brand)) result.add(brand);
        }
        return result;
    }

    private static Map<String, List<String>> create() {
        Map<String, List<String>> map = new LinkedHashMap<String, List<String>>();
        add(map, "AIRTON", new String[]{"Airton"});
        add(map, "AIRWELL", new String[]{"Airwell"});
        add(map, "AMCOR", new String[]{"Amcor"});
        add(map, "ARGO", new String[]{"Argo"});
        add(map, "BOSCH", new String[]{"博世", "Durastar"});
        add(map, "CARRIER", new String[]{"开利", "Carrier/Surrey"});
        add(map, "COOLIX", new String[]{"Beko", "美的", "Airwell", "博世", "Comfee", "Fisher", "Kastron", "Kaysun", "Tokio", "东芝"});
        add(map, "CORONA", new String[]{"Corona"});
        add(map, "DAIKIN", new String[]{"大金"});
        add(map, "DELONGHI", new String[]{"Delonghi"});
        add(map, "ECOCLIM", new String[]{"EcoClim"});
        add(map, "ELECTRA", new String[]{"AEG", "奥克斯", "Centek", "Electra", "Electrolux", "Frigidaire", "Subtropic", "Delonghi"});
        add(map, "EUROM", new String[]{"Eurom"});
        add(map, "FUJITSU", new String[]{"富士通", "Fujitsu General", "OGeneral"});
        add(map, "GOODWEATHER", new String[]{"Goodweather"});
        add(map, "GREE", new String[]{"Amana", "Cooper & Hunter", "EKOKAI", "格力", "Green", "RusClimate", "Soleus Air", "Ultimate", "Vailland"});
        add(map, "HAIER", new String[]{"Daichi", "海尔", "Mabe"});
        add(map, "HITACHI", new String[]{"日立"});
        add(map, "KELON", new String[]{"海信", "Kelon"});
        add(map, "KELVINATOR", new String[]{"格力", "Kelvinator", "夏普"});
        add(map, "LG", new String[]{"General Electric", "LG"});
        add(map, "MIDEA", new String[]{"Comfee", "Danby", "Kaysun", "Keystone", "Lennox", "美的", "MrCool", "Pioneer System", "Trotec"});
        add(map, "MIRAGE", new String[]{"Maxell", "Mirage", "Tronitechnik"});
        add(map, "MITSUBISHI", new String[]{"三菱"});
        add(map, "MITSUBISHI_HEAVY", new String[]{"三菱重工"});
        add(map, "NEOCLIMA", new String[]{"Neoclima", "Soleus Air"});
        add(map, "PANASONIC", new String[]{"松下"});
        add(map, "RHOSS", new String[]{"Rhoss"});
        add(map, "SAMSUNG", new String[]{"三星"});
        add(map, "SANYO", new String[]{"三洋"});
        add(map, "SHARP", new String[]{"夏普"});
        add(map, "TCL", new String[]{"Daewoo", "Electrolux", "Leberg", "TCL", "Teknopoint"});
        add(map, "TECHNIBEL", new String[]{"Technibel"});
        add(map, "TECO", new String[]{"Alaska"});
        add(map, "TEKNOPOINT", new String[]{"Teknopoint"});
        add(map, "TOSHIBA", new String[]{"开利", "东芝"});
        add(map, "TRANSCOLD", new String[]{"Transcold"});
        add(map, "TROTEC", new String[]{"Duux", "Trotec"});
        add(map, "TRUMA", new String[]{"Truma"});
        add(map, "VESTEL", new String[]{"Vestel"});
        add(map, "VOLTAS", new String[]{"Voltas"});
        add(map, "WHIRLPOOL", new String[]{"惠而浦"});
        add(map, "YORK", new String[]{"York"});
        return map;
    }

    private static void add(Map<String, List<String>> map, String protocol, String[] brands) {
        List<String> values = new ArrayList<String>();
        Collections.addAll(values, brands);
        map.put(protocol, Collections.unmodifiableList(values));
    }
}
