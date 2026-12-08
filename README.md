\# TaskFlow – Architecture Microservices



\*\*TaskFlow\*\* est une application de gestion de tâches développée avec une architecture microservices basée sur Spring Boot. Elle permet aux utilisateurs de gérer leurs tâches de manière sécurisée et de recevoir des notifications lors de la création de nouvelles tâches.



\## Architecture du projet



Le projet est composé de cinq composants principaux :



| Composant | Rôle | Port |

|---|---|---:|

| API Gateway | Point d'entrée unique de l'application | 8080 |

| Auth Service | Inscription, connexion et authentification JWT | 8081 |

| Task Service | Gestion des tâches et isolation des utilisateurs | 8082 |

| Notification Service | Gestion des notifications et SSE | 8083 |

| Discovery Server | Découverte et enregistrement des services avec Eureka | 8761 |



\### Vue globale



```text

&#x20;                   CLIENT

&#x20;                      |

&#x20;                      v

&#x20;                API GATEWAY

&#x20;                   :8080

&#x20;                      |

&#x20;         +------------+------------+

&#x20;         |            |            |

&#x20;         v            v            v

&#x20;     AUTH SERVICE  TASK SERVICE  NOTIFICATION

&#x20;        :8081        :8082        SERVICE :8083

&#x20;                      |

&#x20;                      v

&#x20;                  RABBITMQ

&#x20;                      |

&#x20;                      v

&#x20;               NOTIFICATION SERVICE

&#x20;                      |

&#x20;                      v

&#x20;                  DATABASE



&#x20;             EUREKA SERVER :8761

&#x20;             Service Discovery

```



\## Technologies utilisées



\- \*\*Java 25\*\*

\- \*\*Spring Boot 4.2\*\*

\- Spring Security

\- Spring Cloud Gateway

\- Netflix Eureka

\- JWT (JSON Web Token)

\- PostgreSQL

\- RabbitMQ

\- Spring WebFlux

\- Server-Sent Events (SSE)

\- Maven

\- Docker

\- Postman



\## Fonctionnalités



\### Auth Service

\- Inscription des utilisateurs.

\- Connexion et génération de JWT.

\- Authentification sécurisée.

\- Gestion des rôles USER et ADMIN.

\- Identification de l'utilisateur connecté.



\### Task Service

\- Création de tâches.

\- Consultation des tâches.

\- Modification et suppression.

\- Marquer une tâche comme terminée ou la réactiver.

\- Isolation des tâches par utilisateur grâce au JWT.



\### Notification Service

\- Réception des événements RabbitMQ.

\- Création et consultation des notifications.

\- Gestion des notifications lues et non lues.

\- Notifications en temps réel avec SSE.

\- Suppression des notifications.



\### API Gateway

\- Point d'entrée unique pour les requêtes HTTP.

\- Routage vers les microservices.

\- Intégration avec Eureka.



\### Discovery Server

\- Enregistrement des microservices.

\- Découverte dynamique des services.

\- Communication entre les composants via leurs noms de services.



\## Communication entre les services



Deux mécanismes de communication sont utilisés :



\*\*1. Communication HTTP\*\*



Le client envoie ses requêtes à l'API Gateway, qui les redirige vers le microservice concerné.



\*\*2. Communication asynchrone avec RabbitMQ\*\*



Lorsqu'une tâche est créée :



1\. Task Service enregistre la tâche.

2\. Task Service publie un événement `task.created`.

3\. RabbitMQ transmet l'événement.

4\. Notification Service consomme l'événement.

5\. Une notification est enregistrée et peut être transmise en temps réel via SSE.



\## Installation et lancement



\### Prérequis



\- JDK 25

\- Maven

\- PostgreSQL

\- RabbitMQ

\- Docker (facultatif, selon la configuration)



\### Configuration



Avant le lancement, configure les propriétés de connexion à PostgreSQL et RabbitMQ dans les fichiers `application.properties` des services concernés.



Configure également le secret JWT de manière identique dans Auth Service et Task Service.



\*\*Important :\*\* utilise des variables d'environnement ou des secrets locaux pour les identifiants et les clés sensibles. Ne publie jamais tes mots de passe ou secrets JWT sur GitHub.



\### Ordre de lancement



1\. Démarrer PostgreSQL et RabbitMQ.

2\. Démarrer Discovery Server.

3\. Démarrer Auth Service.

4\. Démarrer Task Service.

5\. Démarrer Notification Service.

6\. Démarrer API Gateway.



\### Accès



\- API Gateway : `http://localhost:8080`

\- Eureka Dashboard : `http://localhost:8761`



\## Principales routes API



| Méthode | Endpoint | Description |

|---|---|---|

| POST | `/auth/register` | Inscription |

| POST | `/auth/login` | Connexion |

| GET | `/auth/me` | Utilisateur connecté |

| GET | `/taches` | Liste des tâches |

| POST | `/taches` | Créer une tâche |

| GET | `/taches/{id}` | Consulter une tâche |

| PUT | `/taches/{id}` | Modifier une tâche |

| DELETE | `/taches/{id}` | Supprimer une tâche |

| PATCH | `/taches/{id}/terminer` | Terminer une tâche |

| PATCH | `/taches/{id}/reactiver` | Réactiver une tâche |

| GET | `/notifications` | Consulter les notifications |

| GET | `/notifications/stream` | Notifications en temps réel |



Toutes les routes protégées nécessitent un token JWT dans l'en-tête :



```http

Authorization: Bearer <token>

```



\## Tests



Les API ont été testées avec Postman, notamment :



\- Inscription et authentification.

\- Validation du JWT.

\- Création, modification et suppression des tâches.

\- Isolation des tâches entre utilisateurs.

\- Communication asynchrone via RabbitMQ.

\- Réception des notifications.

\- Gestion des erreurs HTTP.



\## Auteur



\*\*Houssein Sdiri\*\*



\- GitHub : \[@7oossein](https://github.com/7oossein)



\---



\*Projet académique – Développement d'une application de gestion de tâches avec une architecture microservices.\*

