$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

$projectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$supported = Join-Path $projectRoot 'third_party\IRremoteESP8266\SupportedProtocols.md'
$output = Join-Path $projectRoot 'app\src\main\java\app\smartremote\timer\ir\ProtocolBrandAliases.java'

if (-not (Test-Path -LiteralPath $supported -PathType Leaf)) {
    throw "Missing upstream support table: $supported"
}

$protocolKeys = @{
    'Airton'='AIRTON'; 'Airwell'='AIRWELL'; 'Amcor'='AMCOR'; 'Argo'='ARGO';
    'Bosch'='BOSCH'; 'Carrier'='CARRIER'; 'Coolix'='COOLIX'; 'Corona'='CORONA';
    'Daikin'='DAIKIN'; 'Delonghi'='DELONGHI'; 'Ecoclim'='ECOCLIM';
    'Electra'='ELECTRA'; 'Eurom'='EUROM'; 'Fujitsu'='FUJITSU';
    'Goodweather'='GOODWEATHER'; 'Gree'='GREE'; 'Haier'='HAIER';
    'Hitachi'='HITACHI'; 'Kelon'='KELON'; 'Kelvinator'='KELVINATOR';
    'LG'='LG'; 'Midea'='MIDEA'; 'Mirage'='MIRAGE';
    'Mitsubishi'='MITSUBISHI'; 'MitsubishiHeavy'='MITSUBISHI_HEAVY';
    'Neoclima'='NEOCLIMA'; 'Panasonic'='PANASONIC'; 'Rhoss'='RHOSS';
    'Samsung'='SAMSUNG'; 'Sanyo'='SANYO'; 'Sharp'='SHARP'; 'Tcl'='TCL';
    'Technibel'='TECHNIBEL'; 'Teco'='TECO'; 'Teknopoint'='TEKNOPOINT';
    'Toshiba'='TOSHIBA'; 'Transcold'='TRANSCOLD'; 'Trotec'='TROTEC';
    'Truma'='TRUMA'; 'Vestel'='VESTEL'; 'Voltas'='VOLTAS';
    'Whirlpool'='WHIRLPOOL'; 'York'='YORK'
}

$displayNames = @{
    'AUX'='奥克斯'; 'Daikin'='大金'; 'Gree'='格力'; 'Haier'='海尔';
    'Hisense'='海信'; 'Midea'='美的'; 'Hitachi'='日立';
    'Mitsubishi'='三菱'; 'Mitsubishi Electric'='三菱';
    'Mitsubishi Heavy Industries'='三菱重工'; 'Panasonic'='松下';
    'Samsung'='三星'; 'Toshiba'='东芝'; 'Sharp'='夏普'; 'Sanyo'='三洋';
    'Whirlpool'='惠而浦'; 'Carrier'='开利'; 'Bosch'='博世';
    'Fujitsu'='富士通'; 'LG'='LG'; 'TCL'='TCL'
}

$aliases = [ordered]@{}
foreach ($line in Get-Content -LiteralPath $supported -Encoding UTF8) {
    if (-not $line.StartsWith('| [')) { continue }
    $cells = $line.Split('|')
    if ($cells.Count -lt 4) { continue }
    $protocolMatch = [regex]::Match($cells[1], '\[([^\]]+)\]')
    if (-not $protocolMatch.Success) { continue }
    $protocolName = $protocolMatch.Groups[1].Value.Trim()
    if (-not $protocolKeys.ContainsKey($protocolName)) { continue }

    $brandCell = [regex]::Replace($cells[2], '\[([^\]]+)\]\([^\)]+\)', '$1')
    $brand = $brandCell.Replace('**', '').Trim()
    if ([string]::IsNullOrWhiteSpace($brand)) { continue }
    if ($displayNames.ContainsKey($brand)) { $brand = $displayNames[$brand] }

    $key = $protocolKeys[$protocolName]
    if (-not $aliases.Contains($key)) {
        $aliases[$key] = New-Object System.Collections.Generic.List[string]
    }
    if (-not $aliases[$key].Contains($brand)) { $aliases[$key].Add($brand) }
}

# Additional brand uses documented directly in the locked protocol headers.
$headerAliases = @{
    'COOLIX'=@('Airwell', '博世', 'Comfee', 'Fisher', 'Kastron', 'Kaysun', 'Tokio', '东芝');
    'ELECTRA'=@('Delonghi')
}
foreach ($key in $headerAliases.Keys) {
    if (-not $aliases.Contains($key)) {
        $aliases[$key] = New-Object System.Collections.Generic.List[string]
    }
    foreach ($brand in $headerAliases[$key]) {
        if (-not $aliases[$key].Contains($brand)) { $aliases[$key].Add($brand) }
    }
}

$builder = New-Object System.Text.StringBuilder
[void]$builder.AppendLine('package app.smartremote.timer.ir;')
[void]$builder.AppendLine('')
[void]$builder.AppendLine('import java.util.ArrayList;')
[void]$builder.AppendLine('import java.util.Collections;')
[void]$builder.AppendLine('import java.util.LinkedHashMap;')
[void]$builder.AppendLine('import java.util.List;')
[void]$builder.AppendLine('import java.util.Map;')
[void]$builder.AppendLine('')
[void]$builder.AppendLine('/** Generated from the locked upstream SupportedProtocols.md table. */')
[void]$builder.AppendLine('final class ProtocolBrandAliases {')
[void]$builder.AppendLine('    private static final Map<String, List<String>> BY_PROTOCOL = create();')
[void]$builder.AppendLine('    private ProtocolBrandAliases() { }')
[void]$builder.AppendLine('')
[void]$builder.AppendLine('    static List<String> forProtocol(String protocol) {')
[void]$builder.AppendLine('        List<String> result = new ArrayList<String>();')
[void]$builder.AppendLine('        int longest = -1;')
[void]$builder.AppendLine('        for (Map.Entry<String, List<String>> entry : BY_PROTOCOL.entrySet()) {')
[void]$builder.AppendLine('            if (!protocol.startsWith(entry.getKey())) continue;')
[void]$builder.AppendLine('            int length = entry.getKey().length();')
[void]$builder.AppendLine('            if (length > longest) { result.clear(); longest = length; }')
[void]$builder.AppendLine('            if (length == longest) result.addAll(entry.getValue());')
[void]$builder.AppendLine('        }')
[void]$builder.AppendLine('        return result;')
[void]$builder.AppendLine('    }')
[void]$builder.AppendLine('')
[void]$builder.AppendLine('    static List<String> protocolsForBrand(String brand) {')
[void]$builder.AppendLine('        List<String> result = new ArrayList<String>();')
[void]$builder.AppendLine('        for (Map.Entry<String, List<String>> entry : BY_PROTOCOL.entrySet()) {')
[void]$builder.AppendLine('            if (entry.getValue().contains(brand)) result.add(entry.getKey());')
[void]$builder.AppendLine('        }')
[void]$builder.AppendLine('        return result;')
[void]$builder.AppendLine('    }')
[void]$builder.AppendLine('')
[void]$builder.AppendLine('    static List<String> allBrands() {')
[void]$builder.AppendLine('        List<String> result = new ArrayList<String>();')
[void]$builder.AppendLine('        for (List<String> brands : BY_PROTOCOL.values()) {')
[void]$builder.AppendLine('            for (String brand : brands) if (!result.contains(brand)) result.add(brand);')
[void]$builder.AppendLine('        }')
[void]$builder.AppendLine('        return result;')
[void]$builder.AppendLine('    }')
[void]$builder.AppendLine('')
[void]$builder.AppendLine('    private static Map<String, List<String>> create() {')
[void]$builder.AppendLine('        Map<String, List<String>> map = new LinkedHashMap<String, List<String>>();')
foreach ($key in $aliases.Keys) {
    $escaped = @($aliases[$key] | ForEach-Object { '"' + $_.Replace('\\', '\\\\').Replace('"', '\\"') + '"' })
    [void]$builder.AppendLine('        add(map, "' + $key + '", new String[]{' + ($escaped -join ', ') + '});')
}
[void]$builder.AppendLine('        return map;')
[void]$builder.AppendLine('    }')
[void]$builder.AppendLine('')
[void]$builder.AppendLine('    private static void add(Map<String, List<String>> map, String protocol, String[] brands) {')
[void]$builder.AppendLine('        List<String> values = new ArrayList<String>();')
[void]$builder.AppendLine('        Collections.addAll(values, brands);')
[void]$builder.AppendLine('        map.put(protocol, Collections.unmodifiableList(values));')
[void]$builder.AppendLine('    }')
[void]$builder.AppendLine('}')

[System.IO.File]::WriteAllText($output, $builder.ToString(), (New-Object System.Text.UTF8Encoding($false)))
Write-Host "Generated: $output"
