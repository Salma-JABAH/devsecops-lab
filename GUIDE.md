# Guide Bloc B (Windows 11 + IntelliJ)

## 1. Installation
IntelliJ fournit Maven et peut télécharger un JDK, mais PAS les outils ci-dessous. Dans PowerShell :

    winget install Git.Git
    winget install GitHub.cli
    winget install Docker.DockerDesktop
    winget install Gitleaks.Gitleaks
    winget install AquaSecurity.Trivy
    winget install Anchore.Syft

Redémarrez le PC, lancez Docker Desktop, puis vérifiez : `git --version`, `docker version`,
`gitleaks version`, `trivy --version` (refusez 0.69.4), `syft version`, `gh --version`.
Notez les versions dans le rapport (elles peuvent différer de celles du pipeline).

## 2. IntelliJ
1. Décompressez le ZIP, puis File > Open sur le dossier `devsecops-lab`.
2. File > Project Structure > SDK : JDK 21 (Add SDK > Download JDK si absent).
3. Panneau Maven > Lifecycle > `verify`. Attendu : 5 tests réussis et `target/app.jar`.

## 3. GitHub
Créez un dépôt PUBLIC vide `devsecops-lab`, puis dans le terminal IntelliJ :

    git init -b main
    git add .
    git commit -m "Laboratoire DevSecOps"
    git remote add origin https://github.com/VOTRE_COMPTE/devsecops-lab.git
    git push -u origin main

Ouvrez l'onglet Actions : les 5 jobs doivent s'exécuter.
Si Gate 3 ou 4 échoue, lisez le journal : c'est un résultat à analyser, pas à ignorer.

Settings > Rules > Rulesets : protégez `main` (PR obligatoire, checks `secrets`, `build`,
`container` obligatoires). Settings > Advanced Security : secret protection et push protection.
Activez la 2FA sur votre compte.

## 4. Tests locaux
    powershell -ExecutionPolicy Bypass -File scripts\tests-locaux.ps1

## 5. Scénarios (chacun sur sa branche, partant de main)
Pour chacun : `git switch -c lab/nom`, introduire le défaut, commit, `git push -u origin lab/nom`,
capturer l'échec, corriger, commit, push, capturer la réussite.

| Branche | Défaut à introduire | Attendu |
|---|---|---|
| lab/tests | Dans AppTest, remplacer 200 par 201 | Gate 2 échoue |
| lab/docker | Supprimer la ligne `USER app` du Dockerfile | Gate 3 échoue |
| lab/secret | Créer le faux secret (ci-dessous) | Gate 1 échoue |
| lab/cve | Ajouter une ancienne dépendance (ci-dessous) | Gate 4 échoue |

Faux secret (sans valeur réelle) :

    "token=LAB_SECRET_" + "ABCD1234EFGH5678" | Set-Content config.txt

Important : supprimer le fichier ne suffit PAS, le secret reste dans l'historique et le Gate 1
échoue toujours. Montrez-le, puis supprimez la branche :

    git switch main
    git branch -D lab/secret
    git push origin --delete lab/secret

Puis recréez une branche propre pour montrer la réussite. Pour un vrai secret : le révoquer
d'abord, nettoyer l'historique ensuite. Stockage correct : GitHub Actions Secrets
(Settings > Secrets and variables), jamais dans le code.

Dépendance vulnérable (branche de labo uniquement, ne pas déployer), dans `<dependencies>` :

    <dependency>
      <groupId>org.apache.logging.log4j</groupId>
      <artifactId>log4j-core</artifactId>
      <version>2.14.1</version>
    </dependency>

## 6. Provenance (après un pipeline réussi sur main)
    gh auth login
    gh run download --name app-jar --dir preuve
    gh attestation verify preuve\app.jar --repo VOTRE_COMPTE/devsecops-lab
    gh attestation verify preuve\app.jar --repo VOTRE_COMPTE/devsecops-lab --format json > preuve\attestation.json
    Copy-Item preuve\app.jar preuve\app-modifie.jar
    Add-Content preuve\app-modifie.jar "x"
    gh attestation verify preuve\app-modifie.jar --repo VOTRE_COMPTE/devsecops-lab

Attendu : la première vérification réussit, la dernière échoue. Dans le JSON, relevez le dépôt,
le workflow et l'identité du signataire. N'ajoutez pas le dossier `preuve` au dépôt.

## 7. Notions à savoir expliquer
- SBOM : liste des composants. Rapport de vulnérabilités : failles connues de ces composants.
  Attestation : où, comment et par quel workflow l'artefact a été produit.
- Sigstore : infrastructure de signature ; Cosign : outil de signature ; SLSA : niveaux d'exigences.
- Une attestation valide ne prouve pas l'absence de vulnérabilités.

## 8. Ajouts
- Lancez Maven `verify` avant toute construction de `Dockerfile`.
- Le job `delivery` (main uniquement) vérifie la provenance et rejette un JAR modifié.
- Fixer les images par digest : `powershell -ExecutionPolicy Bypass -File scripts\fixer-digests.ps1`,
  relisez le `Dockerfile`, puis commitez.
- Prioriser les CVE : après les tests locaux,
  `powershell -ExecutionPolicy Bypass -File scripts\priorisation.ps1`
  puis remplissez les colonnes Exposition et Utilisation dans `reports\priorisation.csv`.
- Dependabot ouvre des PR chaque semaine. Il ne suit pas les versions de `install-tool.sh`.

## 9. Limites restantes (à mentionner)
- L'image n'est pas publiée dans un registre ni signée : seul le JAR qu'elle contient est attesté.
- `Dockerfile.initial` reste volontairement faible.
- Le Gate 4 ignore les CVE HIGH et les CVE sans correctif.

## Preuves à conserver
Captures des jobs (échec puis réussite), artefacts téléchargés, rapports avant/après, sorties de `gh`.
