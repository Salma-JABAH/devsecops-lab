# Remplace "FROM image:tag" par "FROM image:tag@sha256:..." dans le Dockerfile
$ErrorActionPreference = "Stop"
$lignes = foreach ($ligne in Get-Content Dockerfile -Encoding UTF8) {
    if ($ligne -match '^FROM\s+([^\s@]+)(@sha256:\S+)?(.*)$') {
        $image = $Matches[1]; $suite = $Matches[3]
        docker pull $image | Out-Host
        if ($LASTEXITCODE -ne 0) { throw "Impossible de télécharger $image" }
        $ref = docker image inspect $image --format '{{index .RepoDigests 0}}'
        if ($ref -notmatch '@(sha256:[0-9a-f]{64})$') { throw "Digest introuvable pour $image" }
        "FROM $image@$($Matches[1])$suite"
    } else { $ligne }
}
[IO.File]::WriteAllLines((Join-Path (Get-Location) "Dockerfile"), [string[]]$lignes)
Write-Host "Dockerfile mis à jour."
