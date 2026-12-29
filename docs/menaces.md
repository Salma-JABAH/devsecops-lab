# Analyse des menaces (STRIDE)

## Processus
    Développeur --(F1)--> Dépôt GitHub --(F2)--> Build Maven --> Tests et scans --(F3)--> JAR / image
                                                   ^
                                  Maven Central --(F4)
Frontières de confiance : F1 poste vers GitHub, F2 GitHub vers le build, F3 build vers la livraison, F4 dépendances externes.

**Actifs :** code source, compte et dépôt GitHub, dépendances, configuration, mots de passe, JAR et image.

**Points d'entrée et surfaces d'attaque :** push et Pull Request, pom.xml, workflow, images de base, API /api/tasks.

**Acteurs :** attaquant externe, contributeur malveillant, dépendance compromise, erreur d'un développeur.

## Matrice (probabilité et impact : 1 à 3 ; priorité = P x I)
| STRIDE | Menace | Actif | P | I | Priorité | Contrôle |
|---|---|---|---|---|---|---|
| Spoofing | Vol du compte GitHub | Dépôt | 2 | 3 | 6 | 2FA, clés SSH |
| Tampering | Code modifié sans autorisation | Code | 2 | 3 | 6 | Branche protégée, revue |
| Tampering | Dépendance malveillante ou vulnérable | pom.xml | 2 | 3 | 6 | Trivy, versions fixes |
| Tampering | Pipeline modifié | Workflow | 2 | 3 | 6 | Revue, permissions minimales |
| Tampering | Artefact remplacé | JAR, image | 1 | 3 | 3 | Attestation de provenance |
| Repudiation | Un auteur nie un changement | Historique | 1 | 2 | 2 | Commits signés, journaux |
| Information disclosure | Secret dans Git | Mots de passe | 2 | 3 | 6 | Variables d'environnement, Gitleaks |
| Denial of service | Trop de requêtes sur l'API | Application | 2 | 2 | 4 | Limite de débit (pas encore faite) |
| Elevation of privilege | USER supprime des données | Tâches | 2 | 2 | 4 | Rôles Spring Security, test |
| Elevation of privilege | Token CI trop puissant | Dépôt | 2 | 3 | 6 | Permissions en lecture seule |
| Tampering | Cache Maven ou runner compromis | Environnement de build | 1 | 3 | 3 | Runner éphémère, cache vérifié |
| Information disclosure | Secret dans les couches de l'image | Image Docker | 2 | 3 | 6 | Build multi-étapes, `.dockerignore`, Gitleaks |
| Tampering | Image de base vulnérable ou falsifiée | Image Docker | 2 | 3 | 6 | Version d'image épinglée, Trivy image |

**Priorités :** protéger le dépôt, ne mettre aucun secret dans le code, scanner les dépendances, limiter les droits du pipeline.
