# API de gestion de tâches (Bloc A)

Il faut : Java 21, Maven, Docker, Semgrep, Trivy (Mac : `brew install openjdk@21 maven semgrep trivy`).

## Lancer
    read -s APP_USER_PASSWORD; export APP_USER_PASSWORD     # 8 caractères minimum
    read -s APP_ADMIN_PASSWORD; export APP_ADMIN_PASSWORD
    mvn test
    mvn spring-boot:run
Ouvrir http://localhost:8080 (utilisateurs : `user` et `admin`).

## Docker
    docker build -t tasks .
    docker run --rm -p 127.0.0.1:8080:8080 -e APP_USER_PASSWORD -e APP_ADMIN_PASSWORD tasks

## API
| Méthode | URL | Rôle |
|---|---|---|
| GET | /api/tasks, /api/tasks/{id} | USER, ADMIN |
| POST | /api/tasks | USER, ADMIN |
| PUT | /api/tasks/{id} | USER, ADMIN |
| DELETE | /api/tasks/{id} | ADMIN |

Limites : comptes en mémoire, base H2 effacée à l'arrêt, pas de HTTPS en local, pas de limite de tentatives.
