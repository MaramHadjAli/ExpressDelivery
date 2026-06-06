# 🚚 ExpressDelivery

ExpressDelivery est une solution complète de gestion et de suivi de livraisons en temps réel. Le projet se compose d'un serveur backend Spring Boot robuste connecté à une base de données MySQL et d'une application mobile Android native destinée aux livreurs et contrôleurs.

---

## 📋 Table des matières
1. [Fonctionnalités principales](#-fonctionnalités-principales)
2. [Architecture & Technologies](#%EF%B8%8F-architecture--technologies)
3. [Structure du projet](#-structure-du-projet)
4. [Configuration et Installation](#-configuration-et-installation)
   - [Prérequis](#1-prérequis)
   - [Base de données](#2-base-de-données)
   - [Serveur Backend](#3-serveur-backend)
   - [Application Android](#4-application-android)
5. [Sécurité & Authentification](#-sécurité--authentification)
6. [Spécifications WebSocket](#-spécifications-websocket)

---

## ✨ Fonctionnalités principales

*   **Gestion des livraisons :** Suivi en temps réel de l'état des commandes et des assignations aux livreurs.
*   **Messagerie en temps réel :** Chat intégré entre les livreurs et les administrateurs/contrôleurs via WebSockets (STOMP).
*   **Alertes d'urgence :** Système d'envoi d'alertes instantanées en cas de problème sur la route.
*   **Tableaux de bord & Statistiques :** Graphiques et indicateurs de performance clés (KPI) pour le suivi des livraisons, des tournées et des activités.
*   **Gestion des profils :** Authentification sécurisée et consultation des profils utilisateurs.

---

## 🛠️ Architecture & Technologies

### Backend
*   **Framework :** Spring Boot 3.x
*   **Base de données :** MySQL (`bdg_livraisoncom_25`)
*   **Accès aux données :** Spring Data JPA / Hibernate
*   **Sécurité :** Spring Security avec jetons JWT
*   **Temps réel :** Spring WebSocket (protocole STOMP)
*   **Outil de build :** Maven

### Mobile Client
*   **OS Cible :** Android
*   **Langage :** Java
*   **Outil de build :** Gradle
*   **Communication :** Retrofit / OkHttp (API REST) et Client WebSocket STOMP

---

## 📁 Structure du projet

```text
LivraisonExpress/
├── android-app/          # Code source de l'application Android (Gradle)
│   ├── app/
│   │   └── src/main/java/com/livraisonexpress/
│   │       ├── api/      # Clients et interfaces API
│   │       ├── manager/  # Gestionnaires de session et de WebSocket
│   │       ├── model/    # Modèles de données locaux (Client, Commande, etc.)
│   │       └── ui/       # Activités, Fragments et Adaptateurs (UI)
│   └── build.gradle
├── backend/              # Code source du serveur Spring Boot (Maven)
│   ├── src/main/java/com/livraisonexpress/
│   │   ├── config/       # Configurations (WebSocket, Security, etc.)
│   │   ├── controller/   # Contrôleurs API REST et WebSocket
│   │   ├── dto/          # Data Transfer Objects (DTO)
│   │   ├── model/        # Entités JPA (Client, Commande, Livraison, Personnel, Postes)
│   │   ├── repository/   # Interfaces de repository Spring Data
│   │   └── service/      # Services métier
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
└── specs/                # Documents de spécifications et d'architecture
```

---

## 🚀 Configuration et Installation

### 1. Prérequis
Assurez-vous d'avoir installé les outils suivants sur votre machine :
*   **Java JDK 17** ou version ultérieure
*   **MySQL Server 8.0+**
*   **Android Studio** (pour compiler et exécuter l'application mobile)
*   **Maven 3.8+** (facultatif si vous utilisez le wrapper Maven ou un IDE avec support Maven)

---

### 2. Base de données
1. Connectez-vous à votre instance MySQL locale.
2. Créez la base de données nommée `bdg_livraisoncom_25` :
   ```sql
   CREATE DATABASE bdg_livraisoncom_25 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. La base de données doit contenir les tables essentielles (`clients`, `commandes`, `livraisons`, `personnel`, `postes`). Lors du premier démarrage du backend, Hibernate mettra automatiquement à jour le schéma en fonction des entités JPA (`spring.jpa.hibernate.ddl-auto=update`).

---

### 3. Serveur Backend
1. Naviguez dans le dossier `backend` :
   ```bash
   cd backend
   ```
2. Modifiez le fichier [application.properties](file:///c:/LivraisonExpress/backend/src/main/resources/application.properties) si vous devez adapter les identifiants de votre base de données :
   ```properties
   spring.datasource.username=votre_utilisateur
   spring.datasource.password=votre_mot_de_passe
   ```
3. Démarrez l'application Spring Boot :
   ```bash
   mvn spring-boot:run
   ```
   Le serveur démarrera par défaut sur le port **8080** avec le chemin contextuel `/`.

---

### 4. Application Android
1. Ouvrez le dossier `android-app` dans **Android Studio**.
2. Synchronisez le projet avec les fichiers Gradle.
3. Configurez l'adresse IP du serveur backend dans la configuration de l'API mobile (par défaut `http://10.0.2.2:8080/` pour l'émulateur Android pointant vers la machine hôte).
4. Compilez et exécutez l'application sur un émulateur ou un appareil physique connecté.

---

## 🔒 Sécurité & Authentification
*   **Authentification JWT :** L'accès aux points de terminaison de l'API (`/api/**`) et du WebSocket (`/ws/**`) est sécurisé par des jetons JWT (JSON Web Tokens).
*   **Point d'accès public :** Seul l'endpoint d'authentification `/api/auth/login` est accessible sans authentification.
*   **Intercepteur WebSocket :** Les poignées de main WebSocket (Handshake) sont interceptées par `JwtHandshakeInterceptor` pour valider l'identité de l'utilisateur à partir du jeton.
*   **Mots de passe :** Les mots de passe stockés dans la base de données sont cryptés en utilisant `BCryptPasswordEncoder`.

---

## 🌐 Spécifications WebSocket

Le système de messagerie et de notifications utilise le protocole STOMP sur WebSocket.

### Endpoints WebSocket
*   **Point de connexion (Handshake) :** `/ws/websocket` (configuré dans [WebSocketConfig](file:///c:/LivraisonExpress/backend/src/main/java/com/livraisonexpress/config/WebSocketConfig.java))

### Topics d'abonnement (Destinations)
*   `/topic/messages` : Diffusion globale de messages de chat à tous les utilisateurs.
*   `/topic/livraisons` : Mises à jour en temps réel sur les états des livraisons.
*   `/topic/alertes` : Alertes d'urgence critiques envoyées par les livreurs en cas d'incident.
*   `/user/{userId}/queue` : Boîte de réception privée pour les messages ciblés.
