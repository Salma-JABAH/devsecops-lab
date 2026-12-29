# SAST et SCA : procédure et résultats
Remplir les cases avec VOS résultats. Garder une capture pour chaque étape.

## Scénario 1 : Semgrep
Risque : injection SQL.
1. `sh scripts/scan.sh avant`
2. `git switch -c lab/sast`
3. `cp lab/SearchLab.java.txt src/main/java/ma/enset/tasks/service/SearchLab.java`
4. `semgrep scan --config semgrep-rules.yml src` : une alerte est attendue.
5. Correction : remplacer la concaténation par `:title` puis `.setParameter("title", title)`.
6. Relancer Semgrep.

| Fichier | Ligne | Règle | Gravité | Vrai ou faux positif | Décision |
|---|---|---|---|---|---|
| | | | | | |

À examiner si signalé : CSRF désactivé. Justification : pas de cookie ni de session, et le navigateur ne mémorise pas les identifiants.

Commande pour le pipeline : `semgrep scan --config p/java --config semgrep-rules.yml --error src`

## Scénario 2 : Trivy
Risque : dépendance avec une CVE connue.
1. `git switch main && git switch -c lab/sca`
2. Ajouter dans pom.xml : `org.apache.commons:commons-text:1.9` (CVE-2022-42889).
3. `sh scripts/scan.sh avant`
4. Passer à la version 1.10.0 ou plus (ou supprimer la dépendance).
5. `mvn test` puis `sh scripts/scan.sh apres`

L'application n'appelle pas cette bibliothèque : elle est présente, mais pas exploitable par l'API.

| CVE | Paquet | Version | Version corrigée | CVSS | EPSS / KEV | Utilisé et exposé ? | Priorité |
|---|---|---|---|---|---|---|---|
| | | | | | | | |

Commande pour le pipeline : `trivy fs --scanners vuln --severity CRITICAL,HIGH --exit-code 1 .`
