#!/bin/sh
# Usage : sh scripts/scan.sh avant   (puis : apres)
set -e
N=${1:-avant}
mkdir -p reports
semgrep scan --config p/java --config p/secrets --config semgrep-rules.yml --json-output=reports/semgrep-$N.json src
mvn -B dependency:tree -DoutputFile="$PWD/reports/dependances-$N.txt"
trivy fs --scanners vuln --format table --output reports/trivy-$N.txt .
trivy fs --scanners vuln --format json --output reports/trivy-$N.json .
