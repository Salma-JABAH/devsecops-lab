# Enrichit le rapport Trivy (JSON) avec EPSS et CISA KEV
param([string]$Rapport = "reports/image.json", [string]$Sortie = "reports/priorisation.csv")
$ErrorActionPreference = "Stop"
$vulns = @((Get-Content $Rapport -Raw -Encoding UTF8 | ConvertFrom-Json).Results |
    ForEach-Object { $_.Vulnerabilities } | Where-Object { $_.VulnerabilityID -like "CVE-*" })
if ($vulns.Count -eq 0) { Write-Host "Aucune CVE dans le rapport."; exit 0 }
$kev = (Invoke-RestMethod "https://www.cisa.gov/sites/default/files/feeds/known_exploited_vulnerabilities.json").vulnerabilities.cveID
$epss = @{}
$ids = @($vulns.VulnerabilityID | Sort-Object -Unique)
for ($i = 0; $i -lt $ids.Count; $i += 50) {
    $lot = $ids[$i..([Math]::Min($i + 49, $ids.Count - 1))] -join ","
    foreach ($d in (Invoke-RestMethod "https://api.first.org/data/v1/epss?cve=$lot").data) {
        $epss[$d.cve] = [double]::Parse($d.epss, [Globalization.CultureInfo]::InvariantCulture)
    }
}
$rang = @{ CRITICAL = 4; HIGH = 3; MEDIUM = 2; LOW = 1; UNKNOWN = 0 }
$vulns | ForEach-Object {
    [pscustomobject]@{
        CVE = $_.VulnerabilityID; Composant = $_.PkgName; Version = $_.InstalledVersion
        Corrigee = $_.FixedVersion; Gravite = $_.Severity
        CVSS = ($_.CVSS.PSObject.Properties.Value.V3Score | Measure-Object -Maximum).Maximum
        EPSS = $epss[$_.VulnerabilityID]; KEV = $kev -contains $_.VulnerabilityID
        Exposition = ""; Utilisation = ""; Impact = ""
    }
} | Sort-Object @{e={$_.KEV};Descending=$true}, @{e={$rang[$_.Gravite]};Descending=$true}, @{e={$_.EPSS};Descending=$true} |
    Export-Csv $Sortie -NoTypeInformation -Encoding UTF8 -Delimiter ";"
Write-Host "Résultat : $Sortie"
