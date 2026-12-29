# À lancer depuis la racine du projet : powershell -ExecutionPolicy Bypass -File scripts\tests-locaux.ps1
# Docker Desktop doit être démarré.
New-Item -ItemType Directory -Force reports | Out-Null
function Etape($nom) { Write-Host "`n=== $nom ===" -ForegroundColor Cyan }
function Resultat { if ($LASTEXITCODE -eq 0) { Write-Host "OK" -ForegroundColor Green } else { Write-Host "ECHEC (code $LASTEXITCODE)" -ForegroundColor Red } }

if (-not (Test-Path target\tasks.jar)) { Write-Host "Lancez d'abord Maven verify dans IntelliJ." -ForegroundColor Red; exit 1 }

Etape "1. Secrets (Gitleaks)"
gitleaks git . --redact --report-format json --report-path reports/gitleaks.json; Resultat

Etape "2. Images Docker (avant / après)"
docker build -f Dockerfile.initial -t lab:avant . ; Resultat
docker build -t lab:apres . ; Resultat

Etape "3. Fonctionnement"
docker rm -f labtest 2>$null | Out-Null
$env:APP_USER_PASSWORD = [guid]::NewGuid().ToString("N")
$env:APP_ADMIN_PASSWORD = [guid]::NewGuid().ToString("N")
docker run -d --name labtest -p 127.0.0.1:8080:8080 -e APP_USER_PASSWORD -e APP_ADMIN_PASSWORD lab:apres | Out-Null
Start-Sleep -Seconds 20
curl.exe -sf -o NUL http://localhost:8080/; Resultat
Write-Host "Utilisateur du conteneur :"; docker exec labtest id
docker rm -f labtest | Out-Null

Etape "4. Configuration Docker"
trivy config --output reports/config.txt . ; Resultat

Etape "5. Vulnérabilités avant / après"
trivy image --severity HIGH,CRITICAL --output reports/image-avant.txt lab:avant; Resultat
trivy image --severity HIGH,CRITICAL --output reports/image-apres.txt lab:apres; Resultat

trivy image --format json --output reports/image.json lab:apres; Resultat

Etape "6. SBOM"
syft lab:apres -o cyclonedx-json=reports/sbom.cdx.json; Resultat
Write-Host "Rapports dans le dossier reports\"
