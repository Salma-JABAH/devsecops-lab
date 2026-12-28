#!/usr/bin/env bash
# Télécharge une version fixe d'un outil et vérifie son empreinte SHA-256
set -euo pipefail
case "$1" in
  gitleaks) url=https://github.com/gitleaks/gitleaks/releases/download/v8.30.1/gitleaks_8.30.1_linux_x64.tar.gz
            sha=551f6fc83ea457d62a0d98237cbad105af8d557003051f41f3e7ca7b3f2470eb ;;
  trivy)    url=https://github.com/aquasecurity/trivy/releases/download/v0.76.2/trivy_0.76.2_Linux-64bit.tar.gz
            sha=bc0fc726e017b8927a62b2d3531d7a84ee01769daf5c99ed866dced54089fdbf ;;
  syft)     url=https://github.com/anchore/syft/releases/download/v1.57.2/syft_1.57.2_linux_amd64.tar.gz
            sha=ad92bd3ec1b94a3df01d4d0aec199afa9c42b72e86da436ff5f837914d32706b ;;
  *) echo "Outil inconnu" >&2; exit 1 ;;
esac
curl -sSfL "$url" -o /tmp/tool.tgz
echo "$sha  /tmp/tool.tgz" | sha256sum -c -
mkdir -p "$HOME/bin"
tar -xzf /tmp/tool.tgz -C "$HOME/bin" "$1"
