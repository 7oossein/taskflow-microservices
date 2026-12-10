 
# TaskFlow — Application de gestion des tâches basée sur les microservices

## Présentation

**TaskFlow** est une application de gestion des tâches développée avec une architecture microservices à l'aide de Spring Boot.

Elle permet aux utilisateurs de gérer leurs tâches personnelles et aux administrateurs de superviser les utilisateurs ainsi que l'ensemble des tâches de la plateforme.

Le projet met en œuvre plusieurs concepts avancés du développement backend : architecture microservices, communication REST, authentification JWT, découverte de services, messagerie asynchrone avec RabbitMQ et notifications en temps réel avec Server-Sent Events (SSE).

## Architecture du projet

Le projet est composé de cinq microservices principaux et d'un module partagé pour les contrats d'événements.

| Service / Module | Port | Responsabilité |
|---|---:|---|
| Discovery Server | 8761 | Découverte des microservices avec Eureka |
| API Gateway | 8080 | Point d'entrée unique de l'application |
| Auth Service | 8081 | Authentification et gestion des utilisateurs |
| Task Service | 8082 | Gestion des tâches |
| Notification Service | 8083 | Gestion et diffusion des notifications |
| Contracts | — | Événements partagés entre les services |

### Schéma architectural

```text
                   Client / Postman
                          |
                          v
                    API Gateway
                      :8080
                          |
              +-----------+-----------+
              |           |           |
              v           v           v
          Auth Service  Task Service  Notification
            :8081        :8082        Service :8083
              |           |               ^
              |           |               |
              |           +-- RabbitMQ ---+
              |             Events
              |
              +------ REST ------> Task Service
                    (suppression
                     des tâches
                     et changement
                     de username)

                 Discovery Server
                      Eureka
                      :8761
```

Les microservices s'enregistrent auprès d'Eureka. L'API Gateway utilise cette découverte pour acheminer les requêtes vers les services concernés.

## Technologies utilisées

### Backend
- Java 25
- Spring Boot 4
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring AMQP
- Spring WebFlux pour le flux SSE

### Sécurité
- JSON Web Token (JWT)
- BCrypt pour le hachage des mots de passe
- Gestion des rôles USER, ADMIN et SERVICE
- Architecture stateless

### Communication
- REST API pour la communication synchrone entre Auth Service et Task Service.
- RabbitMQ pour la communication asynchrone entre Task Service et Notification Service.
- Server-Sent Events (SSE) pour la diffusion des notifications en temps réel.

### Base de données et outils
- MySQL
- Maven
- Docker
- RabbitMQ Management
- IntelliJ IDEA
- Postman
- Swagger / OpenAPI

## Fonctionnalités principales

### 1. Auth Service

Gestion des comptes utilisateurs et authentification.

**Fonctionnalités :**
- Inscription d'un nouvel utilisateur.
- Connexion avec username et mot de passe.
- Génération et validation des JWT.
- Consultation de l'utilisateur connecté.
- Modification de son propre username.
- Modification de son propre mot de passe avec vérification de l'ancien.
- Gestion des utilisateurs par l'administrateur.
- Modification des rôles.
- Suppression d'un utilisateur et de ses tâches associées.

**Sécurité :**
- Les mots de passe sont stockés sous forme de hash BCrypt.
- Les endpoints d'administration sont réservés aux ADMIN.
- Les utilisateurs ne peuvent modifier que leurs propres informations.

### 2. Task Service

Gestion complète des tâches.

**Fonctionnalités USER :**
- Créer une tâche.
- Afficher ses propres tâches.
- Consulter une tâche.
- Modifier une tâche.
- Supprimer une tâche.
- Marquer une tâche comme terminée.
- Réactiver une tâche.

**Fonctionnalités ADMIN :**
- Consulter toutes les tâches.
- Consulter les tâches d'un utilisateur.
- Consulter une tâche par son identifiant.
- Modifier n'importe quelle tâche.
- Supprimer n'importe quelle tâche.
- Marquer une tâche comme terminée ou la réactiver.

**Restriction :** l'administrateur ne peut pas créer de tâches. Cette opération est réservée au rôle USER.

### 3. Notification Service

Gestion des notifications liées aux événements des tâches.

Les événements sont transmis depuis Task Service vers Notification Service avec RabbitMQ.

**Événements pris en charge :**
- Création d'une tâche.
- Modification d'une tâche.
- Suppression d'une tâche.

**Fonctionnalités :**
- Enregistrement des notifications dans la base de données.
- Association des notifications à leur utilisateur.
- Diffusion des notifications en temps réel avec SSE.
- Consultation des notifications.
- Suivi de leur état de lecture.

### 4. API Gateway

L'API Gateway constitue le point d'entrée unique de l'application.

Elle permet :
- De centraliser les requêtes HTTP.
- De router les requêtes vers les microservices.
- D'utiliser Eureka pour découvrir les services.
- De simplifier l'accès aux API.

### 5. Discovery Server

Le Discovery Server utilise Eureka pour permettre aux microservices de s'enregistrer et de découvrir dynamiquement les autres services.

## Sécurité et gestion des rôles

Le projet utilise JWT pour sécuriser les communications entre le client et les microservices.

Trois rôles sont utilisés :

| Rôle | Permissions |
|---|---|
| USER | Gérer ses propres tâches et son compte |
| ADMIN | Gérer les utilisateurs et toutes les tâches, sauf créer des tâches |
| SERVICE | Autoriser certaines communications internes entre microservices |

Les mots de passe sont hachés avec BCrypt.

Les JWT permettent d'identifier l'utilisateur et de déterminer ses autorisations.

### Communication interne sécurisée

Lorsqu'un administrateur supprime un utilisateur ou modifie son username, Auth Service communique avec Task Service via REST.

Cette communication utilise un JWT interne ayant le rôle SERVICE.

Cela permet notamment de :
- Supprimer les tâches de l'utilisateur avant de supprimer son compte.
- Mettre à jour le username associé à ses tâches.

## Communication asynchrone avec RabbitMQ

RabbitMQ est utilisé entre Task Service et Notification Service.

**Configuration :**

| Élément | Nom |
|---|---|
| Exchange | `taskflow.events` |
| Queue | `taskflow.notifications` |
| Routing key création | `task.created` |
| Routing key modification | `task.updated` |
| Routing key suppression | `task.deleted` |

Le Task Service publie des événements après les opérations concernées.

Le Notification Service reçoit ces événements, enregistre les notifications et les diffuse aux utilisateurs concernés.

## Communication en temps réel avec SSE

Le Notification Service utilise Server-Sent Events pour transmettre les notifications au client sans que celui-ci ait besoin d'interroger régulièrement le serveur.

Endpoint :

```http
GET /notifications/stream
```

Le client établit une connexion HTTP persistante pour recevoir les notifications au fur et à mesure de leur publication.

## Endpoints principaux

Toutes les requêtes peuvent être envoyées à travers l'API Gateway sur `http://localhost:8080`.

### Auth Service

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Inscription |
| POST | `/auth/login` | Connexion |
| GET | `/auth/me` | Utilisateur connecté |
| PUT | `/auth/me/username` | Modifier son username |
| PUT | `/auth/me/password` | Modifier son mot de passe |

### Administration des utilisateurs

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/utilisateurs` | Afficher tous les utilisateurs |
| GET | `/utilisateurs/{id}` | Consulter un utilisateur |
| PATCH | `/utilisateurs/{id}/role` | Modifier son rôle |
| PUT | `/utilisateurs/{id}/username` | Modifier son username |
| PUT | `/utilisateurs/{id}/password` | Modifier son mot de passe |
| DELETE | `/utilisateurs/{id}` | Supprimer un utilisateur |

### Task Service

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/taches` | Afficher ses tâches |
| POST | `/taches` | Créer une tâche (USER uniquement) |
| GET | `/taches/{id}` | Consulter une tâche |
| PUT | `/taches/{id}` | Modifier une tâche |
| DELETE | `/taches/{id}` | Supprimer une tâche |
| PATCH | `/taches/{id}/terminer` | Terminer une tâche |
| PATCH | `/taches/{id}/reactiver` | Réactiver une tâche |
| GET | `/taches/admin` | Afficher toutes les tâches (ADMIN) |
| GET | `/taches/admin/utilisateur/{username}` | Afficher les tâches d'un utilisateur (ADMIN) |

### Notification Service

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/notifications/stream` | Recevoir les notifications en temps réel |

*Les autres endpoints de consultation et de gestion des notifications dépendent des contrôleurs configurés dans Notification Service.*

## Installation et lancement

### Prérequis

- JDK 25
- Maven
- MySQL
- Docker Desktop
- RabbitMQ

### 1. Cloner le projet

```bash
git clone https://github.com/7oossein/taskflow-microservices.git
cd taskflow-microservices
```

### 2. Configurer MySQL

Créer les bases de données utilisées par les services :

```sql
CREATE DATABASE taskflow_auth;
CREATE DATABASE taskflow_tasks;
```

Configurer les informations de connexion dans les fichiers `application.properties` correspondants.

### 3. Démarrer RabbitMQ

Avec Docker :

```bash
docker run -d \
  --name rabbitmq-taskflow \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:management
```

Interface de gestion :

`http://localhost:15672`

Identifiants par défaut du conteneur officiel :

- Username : `guest`
- Password : `guest`

### 4. Compiler le projet

Si le projet est configuré comme un projet Maven multi-modules :

```bash
mvn clean install
```

Si les modules sont compilés séparément, installer d'abord le module Contracts, puis compiler les services qui en dépendent.

### 5. Démarrer les microservices

Démarrer les services dans cet ordre :

1. Discovery Server
2. Auth Service
3. Task Service
4. Notification Service
5. API Gateway

Pour chaque module :

```bash
mvn spring-boot:run
```

Vérifier Eureka :

`http://localhost:8761`

### 6. Accéder à Swagger

Les interfaces Swagger sont disponibles selon la configuration OpenAPI de chaque service :

- Auth Service : `http://localhost:8081/swagger-ui/index.html`
- Task Service : `http://localhost:8082/swagger-ui/index.html`
- Notification Service : `http://localhost:8083/swagger-ui/index.html`

## Tests avec Postman

Les requêtes sont envoyées à travers :

```text
http://localhost:8080
```

Pour les endpoints protégés, ajouter le JWT dans l'en-tête :

```http
Authorization: Bearer <JWT_TOKEN>
```

Exemple d'inscription :

```http
POST /auth/register
Content-Type: application/json
```

```json
{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123"
}
```

Exemple de connexion :

```http
POST /auth/login
Content-Type: application/json
```

```json
{
  "username": "testuser",
  "password": "password123"
}
```

La réponse contient le JWT à utiliser pour les requêtes authentifiées.

## Auteur

**Houssein Sdiri**

- GitHub : https://github.com/7oossein
- LinkedIn : https://www.linkedin.com/in/sdiri-houssein-9b987b3b6/

## Conclusion

TaskFlow est un projet backend basé sur une architecture microservices qui met en pratique la séparation des responsabilités, la communication synchrone et asynchrone, la sécurisation des API et la gestion des événements.

Il constitue une mise en application des concepts de Spring Boot, Spring Cloud, Spring Security, RabbitMQ et des architectures distribuées.
