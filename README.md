# eBank — Application bancaire web

Application web de gestion bancaire développée dans le cadre d’un projet personnel. Elle permet la gestion des clients, des comptes et des virements avec une authentification sécurisée par rôles.

---

## Présentation du projet

eBank est une application full-stack qui simule les fonctionnalités d’un portail bancaire :

- **Espace agent / administrateur** : création de clients, ouverture de comptes, consultation de la liste des clients.
- **Espace client** : consultation du tableau de bord (comptes, solde, opérations), réalisation de virements.

L’authentification est gérée par **JWT** (JSON Web Token) et les accès sont restreints selon le rôle (ADMIN, AGENT_GUICHET, CLIENT).

---

## Stack technique

| Couche        | Technologies                          |
|---------------|----------------------------------------|
| **Backend**   | Java 17, Spring Boot, Spring Security, Spring Data JPA |
| **Frontend**  | Angular 18, RxJS, Angular Router      |
| **Base de données** | MySQL 8                              |
| **Sécurité**  | JWT, BCrypt                            |

---

## Fonctionnalités principales

### Authentification
- Connexion par login / mot de passe
- Token JWT stocké côté client, envoyé automatiquement sur chaque requête API
- Changement de mot de passe obligatoire à la première connexion (optionnel)
- Déconnexion et redirection selon le rôle après login

### Rôles et accès
- **ADMIN** et **AGENT_GUICHET** : accès à l’espace agent (liste clients, ajout client, création de compte).
- **CLIENT** : accès au tableau de bord et aux virements.

### Espace agent
- Liste des clients avec recherche (nom, prénom, numéro d’identité)
- Création d’un nouveau client (identité, email, adresse, etc.) avec génération d’un login
- Création d’un nouveau compte bancaire (RIB, client, solde initial)

### Espace client
- Tableau de bord : liste des comptes, solde par compte, dernières opérations avec pagination
- Nouveau virement : choix du compte émetteur, RIB destinataire, montant, motif

---

## Comment l'application fonctionne

### Architecture globale

```
[ Navigateur ]  ←→  [ Frontend Angular (port 4200) ]  ←→  [ Backend Spring Boot (port 8080) ]  ←→  [ MySQL ]
```

- L’utilisateur ouvre **http://localhost:4200** dans le navigateur.
- Le **frontend Angular** affiche les pages et envoie les requêtes vers l’**API** du backend (**http://localhost:8080/api**).
- Le **backend** vérifie le JWT, exécute la logique métier et lit/écrit en **base MySQL**.

### Connexion (login)

1. L’utilisateur saisit **login** et **mot de passe** sur la page de connexion.
2. Le frontend envoie `POST /api/auth/login` avec ces identifiants.
3. Le backend vérifie les identifiants (BCrypt), crée un **JWT** et renvoie le token + rôle (ADMIN, AGENT_GUICHET ou CLIENT).
4. Le frontend stocke le JWT (localStorage) et redirige :
   - **CLIENT** → tableau de bord client (`/client/dashboard`)
   - **AGENT_GUICHET** ou **ADMIN** → espace agent (`/agent`).
5. À chaque requête suivante, le frontend envoie le JWT dans l’en-tête `Authorization`. Le backend le valide avant d’accéder aux données.

### Espace agent (création d’un client)

1. L’agent va sur **« Ajouter client »** et remplit le formulaire (identité, nom, prénom, date de naissance, email, adresse).
2. Le frontend envoie `POST /api/clients` avec ces données.
3. Le backend crée l’utilisateur (login généré, mot de passe temporaire, rôle CLIENT), enregistre le client en base, puis envoie un **e-mail** au client avec login et mot de passe (config mail dans `application.properties`).
4. La réponse renvoie le **login** généré ; le client peut se connecter avec ce login et le mot de passe reçu par e-mail.

### Espace agent (création d’un compte)

1. L’agent va sur **« Nouveau compte »** et saisit le **RIB**, le **numéro d’identité du client** et le **solde initial**.
2. Le frontend envoie `POST /api/accounts` avec ces données.
3. Le backend associe le compte au client (via son identité), crée le compte en base et renvoie les infos du compte créé (RIB, solde, nom du client).

### Espace client (tableau de bord et virement)

1. Le client se connecte et arrive sur le **tableau de bord**.
2. Le frontend appelle `GET /api/client/dashboard` avec le **RIB** du compte sélectionné (et pagination). Le backend renvoie les comptes du client, le solde et les **dernières opérations**.
3. Pour un **virement**, le client va sur **« Nouveau virement »**, choisit le compte émetteur, saisit le **RIB destinataire**, le **montant** et le **motif**.
4. Le frontend envoie `POST /api/transfers` avec ces données.
5. Le backend débite le compte émetteur, crédite le compte destinataire, enregistre les opérations (débit/crédit) et renvoie le détail du virement (nouveau solde, etc.).

### Rôles et sécurité

- Les **routes** du frontend sont protégées par des **guards** : selon le rôle (CLIENT, AGENT_GUICHET, ADMIN), l’utilisateur n’accède qu’aux pages autorisées.
- Le backend utilise **Spring Security** + **JWT** : seules les requêtes avec un token valide et le bon rôle peuvent appeler les endpoints protégés (clients, comptes, virements, dashboard client).

---

## Structure du projet

```
javaa (1)/
├── javaa/
│   ├── ebank/ebank/          # Backend Spring Boot
│   │   ├── src/main/java/    # Contrôleurs, services, entités, sécurité
│   │   └── src/main/resources/
│   │       └── application.properties
│   └── ebank-frontend-angular/ # Frontend Angular
│       ├── src/app/
│       │   ├── core/         # Services (auth, API), intercepteur JWT, guards
│       │   ├── features/     # Pages (login, agent, client, virements, etc.)
│       │   └── shared/      # Composants partagés (navbar)
│       └── src/environments/
└── README.md
```

---

## Prérequis

- **Java 17** (JDK 17)
- **Maven** 3.6+
- **Node.js** 18+ et **npm**
- **MySQL** 8 (serveur démarré localement)

---

## Installation et démarrage

### 1. Base de données MySQL

- Démarrer MySQL.
- Créer une base (ou laisser Spring Boot la créer) : par défaut le nom utilisé est `ebank_db`.
- Configurer l’URL, l’utilisateur et le mot de passe dans :
  - `javaa/ebank/ebank/src/main/resources/application.properties`

### 2. Backend (Spring Boot)

```bash
cd javaa/ebank/ebank
./mvnw spring-boot:run
```

Sous Windows :

```bash
mvnw.cmd spring-boot:run
```

Le serveur démarre sur **http://localhost:8080**. L’API est exposée sous le préfixe `/api`.

### 3. Frontend (Angular)

```bash
cd javaa/ebank-frontend-angular
npm install
npm start
```

L’application est accessible sur **http://localhost:4200**.

### 4. Comptes de démonstration

Au premier démarrage du backend, des comptes de test peuvent être créés automatiquement (selon la configuration). Exemples typiques :

- **Admin** : login `admin`, mot de passe `admin123`
- **Agent** : login `agent`, mot de passe `agent123`

À adapter selon votre propre configuration dans le projet.

---

## API principale

| Méthode | Endpoint              | Description                    |
|---------|------------------------|--------------------------------|
| POST    | `/api/auth/login`      | Connexion, retourne un JWT    |
| POST    | `/api/auth/change-password` | Changement de mot de passe |
| GET     | `/api/clients`        | Liste des clients (recherche)  |
| POST    | `/api/clients`         | Création d’un client           |
| GET     | `/api/accounts`       | —                              |
| POST    | `/api/accounts`       | Création d’un compte            |
| GET     | `/api/client/dashboard` | Tableau de bord client     |
| POST    | `/api/transfers`       | Exécution d’un virement       |

---

## Ce que ce projet met en avant

- **Backend** : API REST avec Spring Boot, sécurisation (JWT, rôles), couche service, JPA/Hibernate, gestion d’erreurs.
- **Frontend** : SPA Angular (routing, guards, intercepteurs HTTP, formulaires, appels API).
- **Architecture** : séparation backend / frontend, CORS, utilisation d’environnements (dev/prod) côté Angular.

---

## Auteur

Projet réalisé à des fins d’apprentissage et de démonstration de compétences (stage / portfolio).
