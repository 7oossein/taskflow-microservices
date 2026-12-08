# TaskFlow — Architecture Microservices

TaskFlow est une application de gestion de tâches développée avec **Spring Boot et une architecture microservices**. Elle permet aux utilisateurs de gérer leurs tâches de manière sécurisée grâce à une authentification JWT.

Le projet utilise plusieurs technologies pour assurer la communication entre les services, la découverte dynamique des instances et la gestion des notifications asynchrones.

## Architecture du projet

L'application est composée de cinq services principaux :

| Service | Port | Responsabilité |
|---|---:|---|
| API Gateway | 8080 | Point d'entrée unique de l'application |
| Auth Service | 8081 | Inscription, authentification et gestion des utilisateurs |
| Task Service | 8082 | Gestion des tâches |
| Notification Service | 8083 | Gestion des notifications et communication SSE |
| Discovery Server (Eureka) | 8761 | Découverte et enregistrement des microservices |

### Vue globale

```text
                       CLIENT
                         |
                         v
                 +---------------+
                 |  API GATEWAY  |
                 |    :8080      |
                 +---------------+
                         |
              +----------+----------+
              |          |          |
              v          v          v
         +---------+ +---------+ +--------------+
         |  AUTH   | |  TASK   | | NOTIFICATION |
         | SERVICE | | SERVICE | |   SERVICE    |
         |  :8081  | |  :8082  | |    :8083     |
         +---------+ +---------+ +--------------+
              |          |          |
              +----------+----------+
                         |
                  +-------------+
                  |    EUREKA   |
                  |    :8761    |
                  +-------------+

       TASK SERVICE
             |
             v
         RABBITMQ
             |
             v
     NOTIFICATION SERVICE
             |
             v
       SERVER-SENT EVENTS
```

## Technologies utilisées

### Backend
- Java 25
- Spring Boot 4.2.0
- Spring Security
- Spring Data JPA
- Spring WebFlux
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring Cloud LoadBalancer
- Springdoc OpenAPI / Swagger

### Communication
- REST API
- JSON
- JWT (JSON Web Token)
- RabbitMQ
- Server-Sent Events (SSE)

### Base de données et outils
- PostgreSQL
- Maven
- Docker
- IntelliJ IDEA
- Git / GitHub

## Fonctionnalités

### 1. Auth Service
- Inscription des utilisateurs.
- Authentification avec username et password.
- Génération de tokens JWT.
- Vérification de l'identité de l'utilisateur connecté.
- Gestion des rôles USER et ADMIN.

### 2. Task Service
- Création d'une tâche.
- Consultation des tâches.
- Consultation d'une tâche par son identifiant.
- Modification d'une tâche.
- Suppression d'une tâche.
- Marquer une tâche comme terminée.
- Réactiver une tâche.
- Isolation des tâches selon l'utilisateur connecté.

### 3. Notification Service
- Réception des événements provenant de RabbitMQ.
- Enregistrement des notifications.
- Diffusion des notifications en temps réel avec Server-Sent Events (SSE).

### 4. API Gateway
L'API Gateway constitue le point d'entrée unique de l'application.

Il assure :
- Le routage des requêtes vers les microservices.
- La communication avec Eureka.
- La découverte dynamique des services.
- Le routage des documentations Swagger.
- L'accès centralisé aux API.

### 5. Discovery Server
Eureka permet :
- L'enregistrement des microservices.
- La découverte automatique des services.
- La communication entre les services sans dépendre directement de leurs adresses physiques.

## Communication asynchrone avec RabbitMQ

TaskFlow utilise RabbitMQ pour la communication événementielle entre Task Service et Notification Service.

Exemple du fonctionnement :

1. Un utilisateur crée une tâche.
2. Task Service enregistre la tâche.
3. Task Service publie un événement `task.created`.
4. RabbitMQ reçoit l'événement via l'exchange `taskflow.events`.
5. Notification Service consomme l'événement.
6. Une notification est enregistrée et peut être diffusée au client via SSE.

Configuration utilisée :

| Élément | Valeur |
|---|---|
| Exchange | `taskflow.events` |
| Routing Key | `task.created` |
| Queue | `taskflow.notifications` |
| RabbitMQ | `localhost:5672` |
| Management UI | `http://localhost:15672` |

## API Gateway — Routes principales

Les requêtes passent par le port 8080.

| Méthode | Endpoint | Service |
|---|---|---|
| POST | `/auth/register` | Auth |
| POST | `/auth/login` | Auth |
| GET | `/auth/me` | Auth |
| GET | `/taches` | Task |
| POST | `/taches` | Task |
| GET | `/taches/{id}` | Task |
| PUT | `/taches/{id}` | Task |
| DELETE | `/taches/{id}` | Task |
| PATCH | `/taches/{id}/terminer` | Task |
| PATCH | `/taches/{id}/reactiver` | Task |
| GET | `/notifications/stream` | Notification |

Les endpoints protégés nécessitent un token JWT dans l'en-tête HTTP :

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

## Documentation API — Swagger centralisé

Le projet utilise Springdoc OpenAPI pour générer automatiquement la documentation des API.

Les documentations individuelles restent accessibles :

- Auth Service : `http://localhost:8081/swagger-ui/index.html`
- Task Service : `http://localhost:8082/swagger-ui/index.html`
- Notification Service : `http://localhost:8083/swagger-ui/index.html`

Une interface Swagger centralisée est également disponible via l'API Gateway :

**http://localhost:8080/swagger-ui.html**

Elle regroupe les trois documentations :

- Auth Service
- Task Service
- Notification Service

Les documents OpenAPI sont accessibles à travers le Gateway :

```text
http://localhost:8080/v3/api-docs/auth
http://localhost:8080/v3/api-docs/task
http://localhost:8080/v3/api-docs/notification
```

## Installation et lancement

### Prérequis

Avant de lancer le projet, installer :

- JDK 25
- Maven
- PostgreSQL
- Docker Desktop
- IntelliJ IDEA (recommandé)

### 1. Cloner le projet

```bash
git clone https://github.com/7oossein/taskflow-microservices.git

cd taskflow-microservices
```

### 2. Configurer PostgreSQL

Créer la base de données :

```sql
CREATE DATABASE taskflow;
```

Configurer les informations de connexion dans les fichiers `application.properties` des services concernés.

### 3. Démarrer RabbitMQ

Avec Docker :

```bash
docker run -d \
  --name rabbitmq-taskflow \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:4-management
```

Configurer les identifiants RabbitMQ dans le fichier de configuration du Notification Service et du Task Service si nécessaire.

### 4. Démarrer les microservices

Lancer les applications dans cet ordre :

1. Discovery Server (port 8761).
2. Auth Service (port 8081).
3. Task Service (port 8082).
4. Notification Service (port 8083).
5. API Gateway (port 8080).

Chaque service peut être démarré depuis IntelliJ IDEA ou avec Maven :

```bash
mvn spring-boot:run
```

### 5. Vérifier Eureka

Ouvrir :

`http://localhost:8761`

Les microservices démarrés doivent apparaître dans le tableau de bord Eureka.

### 6. Accéder à Swagger

Ouvrir :

`http://localhost:8080/swagger-ui.html`

Tu peux maintenant consulter et tester les API des trois microservices depuis une seule interface.

## Sécurité

La sécurité repose sur Spring Security et JWT.

- Authentification par token JWT.
- Gestion des rôles USER et ADMIN.
- Protection des endpoints.
- Communication authentifiée avec les API protégées.
- Isolation des données des utilisateurs pour les tâches.

## Auteur

**Houssein Sdiri**

- GitHub : https://github.com/7oossein

---

*Projet de développement d'une architecture microservices avec Spring Boot, Spring Cloud et RabbitMQ.*