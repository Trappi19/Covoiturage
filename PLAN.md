# Plan du projet — Covoiturage (CESI INFETPC1)

Application mobile de covoiturage d'entreprise : app **Android + iOS** (Kotlin Multiplatform, Compose Multiplatform), **API Ktor** et base **MariaDB locale**.

Ce document sert de feuille de route pour toute l'équipe : ce qui est prévu, ce qui est fait, ce qu'il reste à faire, et comment on travaille.

> **Mis à jour le 10/12/2026.** Version livrée : **v0.1** (mi-parcours). Prochaine étape : **Phase 4, les covoiturages**.

---

## Sommaire

1. [Où on en est](#1-où-on-en-est)
2. [Workflow Git](#2-workflow-git)
3. [Architecture](#3-architecture)
4. [Modèle de données](#4-modèle-de-données)
5. [Règles métier et valeurs par défaut](#5-règles-métier-et-valeurs-par-défaut)
6. [API : routes faites et à faire](#6-api--routes-faites-et-à-faire)
7. [Écrans de l'app : faits et à faire](#7-écrans-de-lapp--faits-et-à-faire)
8. [Phases détaillées](#8-phases-détaillées)
9. [Écarts volontaires par rapport à l'énoncé](#9-écarts-volontaires-par-rapport-à-lénoncé)
10. [Points de vigilance et dette connue](#10-points-de-vigilance-et-dette-connue)
11. [Lancer le projet en local](#11-lancer-le-projet-en-local)
12. [Checklist des livrables](#12-checklist-des-livrables)

---

## 1. Où on en est

| Phase | Contenu | État |
|---|---|---|
| 1 — Socle | Projet, base de données, Flyway, `core` | ✅ Terminée |
| 2 — API salariés / postes | Auth JWT, profil, référentiel, véhicules | ✅ Terminée |
| 3 — App : socle + inscription | Connexion, inscription, accueil, profil, véhicules | ✅ Terminée — **🏷 v0.1** |
| 3 bis — Direction artistique | Refonte « bureau Windows XP » pixel, multi-véhicules | ✅ Terminée (incluse dans v0.1) |
| 4 — Covoiturages | Trajets, recherche compatible, réservations | ⏳ **À faire (prochaine étape)** |
| 5 — Évaluation et classement | Évaluations, points, classement mensuel | ⏳ À faire |
| 6 — Qualité et livraison | Tests, finitions, README, `docs/MODELES.md`, build iOS | ⏳ À faire — **🏷 v1.0** |

**Chiffres au 10/12/2026**
- 6 migrations Flyway (V1 à V6), ~80 salariés de démo + 1 admin.
- 39 tests d'API (`:server:test`) et 23 tests métier (`:core:allTests`), tous au vert.
- Branches mergées dans `dev` : `setup`, `server-db`, `core-dtos`, `api-auth`, `api-referentiel`, `api-vehicule`, `app-mobile`, `da-xp`, `da-xp-v2`, `multi-vehicules`, `fix-connexion`.
- `main` = tag `v0.1`. `dev` contient en plus le correctif de l'écran de connexion (adresse de serveur longue + clavier).

---

## 2. Workflow Git

```
main ──────────────●(v0.1)───────────●(v0.2)──────────●(v1.0)
                   ↑                 ↑                 ↑
dev  ──●──●──●─────●──●──●──●────────●──●──●───────────●──
       ↑  ↑  ↑        ↑  ↑  ↑           ↑  ↑
       feature/xxx (une branche par étape, créée depuis dev, mergée dans dev)
```

**Règles**
- Une étape = une branche `feature/<nom>` créée depuis `dev`.
- On merge dans `dev` (avec `--no-ff`, message `Merge feature/<nom> dans dev`) seulement quand la branche **compile** et que **les tests passent**.
- `dev` → `main` uniquement aux jalons de version, avec un tag (`v0.2`, `v1.0`).
- Messages de commit **en français**, clairs, du type `API : …`, `App : …`, `Core : …`.
- **Jamais de secrets commités** : `.env`, `local.properties`, mots de passe, `JWT_SECRET`.
- Avant de commencer une branche : `git switch dev` puis `git pull`, pour partir de la dernière version.
- Pas deux personnes sur les mêmes fichiers en même temps : on se répartit par branche (voir la colonne « Responsable » des phases).

**Vérifications avant chaque merge dans `dev`**

```powershell
.\gradlew :core:allTests :server:test :app:androidApp:assembleDebug
```

---

## 3. Architecture

```
Covoiturage/
├── app/
│   ├── androidApp/   # point d'entrée Android (MainActivity, manifest, BuildConfig.API_BASE_URL)
│   ├── iosApp/       # projet Xcode (point d'entrée iOS)
│   └── shared/       # code client commun (Compose Multiplatform)
│       └── src/commonMain/kotlin/fr/cesi/covoiturage/
│           ├── data/       # api/ (ApiClient, ApiResult), session/ (SessionStore), repository/
│           ├── di/         # modules Koin
│           ├── viewmodel/  # un ViewModel + un UiState par écran
│           └── ui/         # screens/, components/, navigation/, xp/ (kit graphique Windows XP)
├── core/             # partagé app ⇄ API : DTOs, enums, règles (Regles, Validation, Points, Distance, Compatibilite)
├── server/           # API Ktor
│   └── src/main/kotlin/fr/cesi/covoiturage/
│       ├── routes/         # déclaration des routes HTTP
│       ├── services/       # logique métier et contrôles
│       ├── repositories/   # requêtes Exposed
│       ├── database/       # connexion, tables Exposed, transactions
│       ├── auth/           # JWT, BCrypt
│       └── plugins/        # sérialisation, erreurs JSON, sécurité, logs
└── PLAN.md           # ce fichier
```

**Principes**
- L'app ne parle **jamais** à la base : uniquement à l'API.
- Les DTOs sont dans `core` et servent aux deux côtés (aucune duplication).
- Côté serveur : `route` → `service` (règles, erreurs métier) → `repository` (SQL).
- Côté app : `Screen` → `ViewModel` (`UiState`) → `Repository` → `ApiClient` (`ApiResult` : succès ou `ApiError`).
- Les erreurs de l'API sont toujours au format `ErrorResponse { code, message, details }`, avec un `code` stable (`EMAIL_DEJA_UTILISE`, `TRAJETS_A_VENIR`…).

**Stack**
- Kotlin 2.4.21, Compose Multiplatform 1.12.2, Ktor 3.6.1, AGP 9.1.1.
- Serveur : Exposed 1.6.1, HikariCP, Flyway 13 (+ flyway-mysql), MariaDB connector, BCrypt (at.favre), JWT.
- App : Koin, navigation-compose (routes typées), Compass (GPS + géocodage), multiplatform-settings, Kermit, police Pixelify Sans.

---

## 4. Modèle de données

Schéma géré par Flyway (`server/src/main/resources/db/migration/`), appliqué automatiquement au lancement de l'API.

| Migration | Contenu |
|---|---|
| `V1__init.sql` | Schéma complet : entreprise, service, poste, salarié, véhicule, trajet, réservation, évaluation |
| `V2__referentiel.sql` | Entreprise (Caen), 3 services, 4 postes |
| `V3__seed.sql` | ~80 salariés, véhicules, trajets (2 derniers mois + 2 semaines à venir), réservations, évaluations |
| `V4__role_admin.sql` | Colonne `role` (`SALARIE` / `ADMIN`) + compte `admin@entreprise.example` |
| `V5__vehicule_supprimable.sql` | `trajet.vehicule_id` nullable (`ON DELETE SET NULL`) : un véhicule supprimé ne casse pas l'historique |
| `V6__vehicules_multiples.sql` | Plusieurs véhicules par salarié + `salarie.vehicule_principal_id` (véhicule affiché sur le profil) |

| Entité | Propriétés principales | Contraintes clés |
|---|---|---|
| Entreprise | id, nom, adresse, latitude, longitude | Une seule ligne |
| Service | id, nom | `nom` unique |
| Poste | id, service_id, libellé, heure_debut, heure_fin, jours_travailles | `libelle` unique, index sur les heures |
| Salarié | id, nom, prénom, email, mot_de_passe_hash, role, téléphone, poste_id, vehicule_principal_id, adresse, lat/long, date_inscription | `email` unique |
| Véhicule | id, salarie_id, marque, modèle, couleur, immatriculation, nb_places | `immatriculation` unique, `nb_places` entre 2 et 9, 5 véhicules max par salarié (contrôle API) |
| Trajet | id, conducteur_id, vehicule_id, date_trajet, sens, heure, places_proposees, statut, commentaire | Un trajet par conducteur, par jour et par sens ; `places_proposees ≥ 1` |
| Réservation | id, trajet_id, passager_id, statut, message, date_demande | Une réservation par passager et par trajet |
| Évaluation | id, trajet_id, passager_id, conducteur_id, trajet_effectue, note, commentaire, date, points_attribues | Une évaluation par passager et par trajet, note entre 1 et 5 |

La **justification de chaque propriété** (pour le jury) sera écrite dans `docs/MODELES.md` (Phase 6).

---

## 5. Règles métier et valeurs par défaut

Toutes les constantes sont dans `core/.../regles/Regles.kt` : les changer là suffit pour l'app et l'API.

| Sujet | Valeur |
|---|---|
| Adresse de l'entreprise | Rue Alfred Kastler, 14000 Caen (49.2119, -0.3668) |
| Postes | Comptabilité 09h → 17h · Production matin 05h → 13h · Production après-midi 13h → 21h · Entretien 13h → 21h |
| Points | +10 par passager qui valide, +2 si note ≥ 4, 0 si trajet déclaré non effectué |
| Rayon de recherche | 15 km par défaut, 50 km max |
| Places d'un véhicule | 2 à 9 (conducteur inclus) ; places proposées ≤ places du véhicule − 1 |
| Véhicules par salarié | 5 max |
| Mot de passe | 8 à 72 caractères |
| Durée du JWT | 7 jours |

**Compatibilité des horaires** (déjà codée et testée dans `core/.../Compatibilite.kt`) :
- **Aller** compatible si même **heure de début** de poste ; **Retour** compatible si même **heure de fin**.
- Même date, places restantes > 0, pas son propre trajet, pas déjà réservé.
- Résultats triés par **distance** entre les deux domiciles (Haversine, `Distance.kt`), dans le rayon choisi.

**Contrôles de cohérence déjà en place**
- Impossible de changer de poste avec des trajets ou réservations à venir.
- Impossible de baisser les places d'un véhicule sous les places déjà proposées sur un trajet à venir.
- Impossible de supprimer un véhicule utilisé par un trajet à venir ; les trajets passés sont conservés.
- Supprimer le véhicule affiché fait passer automatiquement le suivant en véhicule affiché.

---

## 6. API : routes faites et à faire

Légende : 🔓 public · 🔒 JWT requis · 👑 rôle ADMIN.

### ✅ Faites

| Méthode | Route | Accès | Rôle |
|---|---|---|---|
| GET | `/health` | 🔓 | Vérifie l'API **et** la base |
| POST | `/auth/register` | 🔓 | Inscription (+ véhicule facultatif) → token + profil |
| POST | `/auth/login` | 🔓 | Connexion → token + profil |
| GET | `/me` | 🔒 | Mon profil (poste, véhicule affiché, liste des véhicules) |
| PUT | `/me` | 🔒 | Modifier mon profil |
| GET | `/me/vehicules` | 🔒 | Mes véhicules |
| POST | `/me/vehicules` | 🔒 | Ajouter un véhicule (5 max) |
| PUT | `/me/vehicules/{id}` | 🔒 | Modifier un véhicule |
| DELETE | `/me/vehicules/{id}` | 🔒 | Supprimer un véhicule |
| PUT | `/me/vehicules/{id}/principal` | 🔒 | Choisir le véhicule affiché sur le profil |
| GET | `/entreprise` | 🔓 | L'entreprise (adresse fixe) |
| GET | `/services` | 🔓 | Les services |
| GET | `/postes` | 🔓 | Les postes (nécessaire pour l'inscription) |
| POST / PUT / DELETE | `/postes`, `/postes/{id}` | 👑 | Gestion des postes |

### ⏳ À faire

| Méthode | Route | Accès | Phase | Rôle |
|---|---|---|---|---|
| POST | `/trajets` | 🔒 | 4 | Proposer un trajet |
| PUT | `/trajets/{id}` | 🔒 | 4 | Modifier mon trajet (places, commentaire) |
| DELETE | `/trajets/{id}` | 🔒 | 4 | Annuler mon trajet (statut `ANNULE`, réservations annulées) |
| GET | `/trajets/mes-trajets` | 🔒 | 4 | Mes trajets de conducteur + demandes reçues |
| GET | `/trajets/compatibles?date=&sens=&rayon=` | 🔒 | 4 | Trajets compatibles triés par distance |
| GET | `/salaries/compatibles?date=&sens=&rayon=` | 🔒 | 4 | Collègues compatibles sans trajet (pour les contacter) |
| POST | `/trajets/{id}/reservations` | 🔒 | 4 | Demander une place (avec message) |
| PUT | `/reservations/{id}` | 🔒 | 4 | Accepter / refuser (conducteur), annuler (passager) |
| GET | `/me/reservations` | 🔒 | 4 | Mes réservations de passager |
| POST | `/trajets/{id}/evaluations` | 🔒 | 5 | Évaluer un trajet passé |
| GET | `/me/evaluations-a-faire` | 🔒 | 5 | Trajets passés que je dois encore évaluer (proposé) |
| GET | `/classement?mois=AAAA-MM` | 🔒 | 5 | Classement mensuel des conducteurs |

Les DTOs de ces routes sont **déjà prêts** dans `core/.../dto/` : `TrajetDtos.kt`, `ReservationDtos.kt`, `EvaluationDtos.kt`, `ClassementDtos.kt` (à ajuster si besoin).

---

## 7. Écrans de l'app : faits et à faire

L'app imite un bureau Windows XP : fond d'écran, fenêtre « Explorateur », menu Démarrer, barre des tâches.

### ✅ Faits

| Écran | Fichier | Contenu |
|---|---|---|
| Démarrage | `DemarrageScreen.kt` | Écran de chargement, reprise de session |
| Connexion | `ConnexionScreen.kt` | Style « Bienvenue », choix du serveur |
| Inscription | `InscriptionScreen.kt` | Assistant en 4 étapes : identité → poste → adresse (GPS ou saisie) → véhicule facultatif |
| Bureau principal | `PrincipalScreen.kt` | Fenêtre Explorateur, menus, menu Démarrer, barre des tâches |
| Accueil | `AccueilScreen.kt` | Mon poste, mes horaires, raccourcis |
| Profil | `ProfilScreen.kt` | Infos, véhicule affiché, adresse, serveur, déconnexion |
| Modifier le profil | `ModifierProfilScreen.kt` | Onglets Général / Domicile / Poste |
| Mes véhicules | `MesVehiculesScreen.kt` | Liste, choix du véhicule affiché, suppression |
| Véhicule | `VehiculeScreen.kt` | Ajout / modification d'un véhicule |
| Serveur | `components/DialogueServeur.kt` | Changer l'adresse de l'API, test `GET /health` |

### ⏳ À faire

| Écran | Phase | Contenu attendu |
|---|---|---|
| Rechercher un covoiturage | 4 | Date + aller/retour + rayon → liste triée par distance ; onglet « Collègues compatibles » |
| Détail d'un trajet | 4 | Conducteur, véhicule, heure, places restantes, distance ; boutons Réserver / Appeler / Email |
| Proposer un trajet | 4 | Date, sens, véhicule (par défaut le véhicule affiché), places, commentaire ; heure déduite du poste |
| Mes trajets (conducteur) | 4 | Trajets à venir et passés, demandes à accepter ou refuser, annulation |
| Mes réservations (passager) | 4 | Statut de chaque demande, annulation |
| Évaluer un trajet | 5 | Trajet effectué oui/non, note de 1 à 5, commentaire |
| Classement | 5 | Podium + liste, sélecteur de mois, ma position mise en avant |
| Raccourcis | 4-5 | Entrées dans le menu Démarrer, icônes du bureau, liens de l'accueil |

---

## 8. Phases détaillées

Colonne **Responsable** : à remplir par l'équipe au moment de prendre une branche.

### ✅ Phase 1 — Socle

| # | Branche | Contenu | Responsable | État |
|---|---|---|---|---|
| 0 | `feature/setup` | Package `fr.cesi.covoiturage`, `.env.example`, `.gitignore`, versions | | ✅ |
| 1 | `feature/server-db` | Ktor sur `0.0.0.0:8080`, `application.conf` (variables d'environnement), HikariCP + MariaDB, Flyway au démarrage, message clair si MariaDB est éteint, `GET /health`, erreurs JSON | | ✅ |
| 2 | `feature/core-dtos` | DTOs, enums, constantes, validation, Haversine, compatibilité + tests | | ✅ |

### ✅ Phase 2 — API salariés / postes

| # | Branche | Contenu | Responsable | État |
|---|---|---|---|---|
| 3 | `feature/api-auth` | Tables Exposed, `/auth/register`, `/auth/login` (BCrypt + JWT), `/me` GET/PUT | | ✅ |
| 4 | `feature/api-referentiel` | `/entreprise`, `/services`, `/postes`, CRUD des postes réservé à l'admin (V4) | | ✅ |
| 5 | `feature/api-vehicule` | Véhicule du salarié, immatriculation normalisée et unique, contrôles de cohérence (V5) | | ✅ |

### ✅ Phase 3 — App : socle + inscription → 🏷 v0.1

| # | Branche | Contenu | Responsable | État |
|---|---|---|---|---|
| 6-8 | `feature/app-mobile` | Koin, client HTTP + JWT, session, URL du serveur modifiable, navigation, GPS, connexion, inscription, accueil, profil, véhicule | | ✅ |
| — | `feature/da-xp`, `feature/da-xp-v2` | Direction artistique Windows XP pixel (sans dégradés), portrait verrouillé, fond d'écran fourni, police et icônes pixel, barre des tâches et menu Démarrer animés | | ✅ |
| — | `feature/multi-vehicules` | Plusieurs véhicules par salarié, véhicule affiché au choix (V6), écran « Mes véhicules » | | ✅ |
| — | `feature/fix-connexion` | Écran de connexion : adresse de serveur longue et clavier | | ✅ (dans `dev`, pas encore dans `main`) |

### ⏳ Phase 4 — Covoiturages → 🏷 v0.2

**Étape 9 — `feature/api-trajets`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- **Fichiers** : `TrajetRepository.kt`, `TrajetService.kt`, `TrajetRoutes.kt` ; brancher dans `Services.kt` et `Routing.kt`.
- **Routes** : `POST /trajets`, `PUT /trajets/{id}`, `DELETE /trajets/{id}`, `GET /trajets/mes-trajets`, `GET /trajets/compatibles`, `GET /salaries/compatibles`.
- **Règles à la création** :
  - le conducteur doit avoir un véhicule ; si aucun véhicule n'est précisé, on prend le **véhicule affiché** ;
  - le véhicule doit appartenir au conducteur ;
  - `places_proposees` entre 1 et `nb_places − 1` ;
  - date du jour ou future ;
  - heure **déduite du poste** : heure de début pour un aller, heure de fin pour un retour (`Compatibilite.heureTrajet`) ;
  - un seul trajet par conducteur, par jour et par sens (contrainte SQL existante → renvoyer un 409 lisible).
- **Modification** : seulement par le conducteur et sur un trajet à venir ; on ne peut pas baisser les places sous le nombre de réservations acceptées.
- **Annulation** : statut `ANNULE` (pas de suppression physique) ; les réservations en attente ou acceptées passent à `ANNULEE`.
- **Recherche compatible** :
  - même date et même sens, heure identique (même début ou même fin de poste) ;
  - trajets `PLANIFIE`, places restantes > 0 ;
  - exclure mes propres trajets et ceux où j'ai déjà une réservation active ;
  - distance domicile ⇄ domicile (Haversine) ≤ rayon ;
  - tri par distance croissante ; renvoyer `TrajetCompatibleDto` (avec distance et places restantes).
- **Collègues compatibles** : salariés avec la même heure (début ou fin selon le sens), dans le rayon, sans moi, avec téléphone et email pour les contacter.
- **Codes d'erreur proposés** : `VEHICULE_REQUIS`, `VEHICULE_INTROUVABLE`, `PLACES_INVALIDES`, `DATE_PASSEE`, `TRAJET_DEJA_EXISTANT`, `TRAJET_INTROUVABLE`, `TRAJET_NON_MODIFIABLE`.
- **Tests** (`TrajetRoutesTest.kt`) : création OK, sans véhicule → refus, places trop nombreuses → 400, doublon même jour et même sens → 409, trajet d'un autre → 404, recherche triée par distance, exclusion de mes trajets, trajet complet exclu, annulation qui annule les réservations.

**Étape 10 — `feature/api-reservations`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- **Fichiers** : `ReservationRepository.kt`, `ReservationService.kt`, `ReservationRoutes.kt`.
- **Routes** : `POST /trajets/{id}/reservations`, `PUT /reservations/{id}`, `GET /me/reservations`.
- **Règles** :
  - pas de réservation sur son propre trajet, ni sur un trajet passé, annulé ou complet ;
  - le passager doit avoir un horaire compatible avec le trajet ;
  - une seule réservation par passager et par trajet (si une ancienne est annulée ou refusée, la réactiver plutôt que d'en créer une autre) ;
  - **transitions autorisées** : conducteur `EN_ATTENTE → ACCEPTEE | REFUSEE` ; passager `EN_ATTENTE | ACCEPTEE → ANNULEE` (avant la date du trajet) ;
  - accepter est impossible si le trajet est déjà complet (calculer les places restantes **dans la même transaction** pour éviter qu'on dépasse).
- **Codes d'erreur proposés** : `PROPRE_TRAJET`, `TRAJET_COMPLET`, `TRAJET_PASSE`, `DEJA_RESERVE`, `HORAIRES_INCOMPATIBLES`, `TRANSITION_INTERDITE`, `RESERVATION_INTROUVABLE`.
- **Tests** (`ReservationRoutesTest.kt`) : parcours complet demande → acceptation, trajet complet refusé, double demande → 409, refus par un non-conducteur → 404, annulation par le passager, places restantes recalculées.

**Étape 11 — `feature/app-trajets`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- **Data** : `TrajetRepository.kt`, `ReservationRepository.kt` (app) + entrées Koin dans `di/Modules.kt`.
- **ViewModels** : `RechercheViewModel`, `ProposerTrajetViewModel`, `MesTrajetsViewModel`, `MesReservationsViewModel`, `DetailTrajetViewModel`.
- **Écrans** : voir le [§7](#-à-faire-1), dans le style XP (fenêtres, `XpTuile`, `XpBoiteDialogue`, bulles d'information).
- **Navigation** : nouvelles routes dans `AppNavigation.kt` + entrées dans le menu Démarrer, la barre des tâches et le volet de l'Explorateur.
- **Contact** : boutons « Appeler » (`tel:`) et « Email » (`mailto:`) via `LocalUriHandler`.
- **États** : chargement (sablier), liste vide (« Aucun covoiturage compatible »), erreur réseau avec « Réessayer ».
- **À tester sur téléphone** : parcours conducteur ⇄ passager avec deux comptes de démo (proposer → réserver → accepter → voir le statut côté passager).

→ Merge `dev` → `main`, tag **v0.2**.

### ⏳ Phase 5 — Évaluation et classement

**Étape 12 — `feature/api-evaluations`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- **Route** : `POST /trajets/{id}/evaluations` (+ `GET /me/evaluations-a-faire`, proposé).
- **Règles** :
  - seulement un passager dont la réservation est `ACCEPTEE` ;
  - seulement après la date du trajet ;
  - une seule évaluation par passager et par trajet (contrainte SQL existante → 409) ;
  - `points_attribues = Points.calculer(trajetEffectue, note)` calculé **côté serveur** ;
  - note obligatoire si le trajet est effectué, ignorée sinon.
- **Statut des trajets** : passer les trajets passés de `PLANIFIE` à `TERMINE` (au moment de la lecture, ou par une tâche au démarrage de l'API).
- **Codes d'erreur proposés** : `NON_PASSAGER`, `TRAJET_PAS_ENCORE_PASSE`, `DEJA_EVALUE`.
- **Tests** : évaluation OK avec le bon nombre de points, double évaluation → 409, trajet futur → refus, passager refusé → refus, trajet non effectué → 0 point.

**Étape 13 — `feature/api-classement`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- **Route** : `GET /classement?mois=AAAA-MM` (par défaut le mois en cours, validé par `Validation.mois`).
- **Calcul en SQL** (agrégation côté serveur) : `SUM(points_attribues)` et nombre de trajets distincts par conducteur, sur les évaluations du mois, avec rang, nom, prénom, service.
- **Égalités** : même rang pour les mêmes points (puis tri par nombre de trajets, puis par nom).
- **Tests** : mois courant et mois précédent remplis (seed), mois vide → liste vide, mois invalide → 400, ordre et rangs corrects.

**Étape 14 — `feature/app-evaluation-classement`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- **Écran Évaluer** : liste des trajets à évaluer, formulaire (effectué oui/non, note de 1 à 5 en étoiles pixel, commentaire).
- **Écran Classement** : podium des 3 premiers, liste des suivants, sélecteur de mois (précédent / suivant), ma ligne mise en avant.
- **Accueil** : rappel « Vous avez N trajets à évaluer ».
- **À tester** : évaluer un trajet du seed puis voir les points dans le classement.

### ⏳ Phase 6 — Qualité et livraison → 🏷 v1.0

**Étape 15 — `feature/tests`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- Compléter les tests de routes (`testApplication`) sur la base `covoiturage_test` : trajets, réservations, évaluations, classement.
- Tests métier dans `core` : compatibilité, points, distance (déjà en partie faits).
- Vérification du seed : requêtes SQL de cohérence (aucune réservation sur son propre trajet, aucune évaluation sans réservation acceptée, points cohérents avec la règle…).

**Étape 16 — `feature/finitions-ui`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- États vides et de chargement partout, bulles d'information après chaque action.
- Validation des formulaires en direct.
- Cas d'erreur : API injoignable, base arrêtée, token expiré, GPS refusé, trajet complet, double évaluation.
- Mode sombre, accessibilité (libellés des boutons), petits écrans.
- Chasse aux bugs sur téléphone réel.

**Étape 17 — `feature/docs`**

| Responsable | État |
|---|---|
| | ⏳ À faire |

- **`README.md`** pour l'équipe (il contient encore le texte généré par le wizard) :
  - installer MariaDB, créer les bases `covoiturage` et `covoiturage_test` ;
  - remplir le `.env` à partir de `.env.example` ;
  - lancer l'API, lancer les tests ;
  - connecter un téléphone : émulateur (`10.0.2.2`), USB + `adb reverse`, Wi-Fi (IP du PC + règle de pare-feu), Tailscale (réseau privé ou Funnel public) ;
  - comptes de démo et mot de passe ;
  - captures d'écran.
- **`docs/MODELES.md`** : chaque entité, chaque propriété, son type, ses contraintes et **pourquoi** elle existe.
- **Workflow GitHub Actions** (lancement manuel) pour compiler l'app iOS, à installer ensuite avec Sideloadly.
- Retour d'expérience pour la soutenance.

→ Merge final `dev` → `main`, tag **v1.0** pour la soutenance.

---

## 9. Écarts volontaires par rapport à l'énoncé

| Énoncé | Ce qu'on a fait | Pourquoi |
|---|---|---|
| Thème Material 3 généré (MaterialKolor) | Direction artistique « bureau Windows XP » pixel, sans dégradés | Touche personnelle autorisée ; composants maison dans `ui/xp/` |
| 1 véhicule max par salarié, routes `/me/vehicule` | Jusqu'à 5 véhicules, routes `/me/vehicules`, véhicule affiché au choix | Demande de l'équipe ; le véhicule affiché sert de véhicule par défaut pour les trajets |
| CRUD des postes « si admin, optionnel » | Fait, avec un rôle `ADMIN` et un compte admin de démo | Gestion des postes demandée dans les livrables |
| Shimmer, Haze, Lottie (effets UI) | Non utilisés | Pas cohérents avec le style XP pixel (sablier XP à la place) |

---

## 10. Points de vigilance et dette connue

- **Dates du seed figées** : les dates de `V3__seed.sql` sont relatives (`NOW() - INTERVAL …`) mais calculées **une seule fois**, quand Flyway applique la migration. Plus la base est vieille, plus les « trajets à venir » deviennent passés. **À faire avant la démo** : recréer la base (ou ajouter une tâche Gradle `:server:resetDb`).
- **Mot de passe de démo public** : tous les comptes de démo partagent le même mot de passe. Si l'API est exposée sur Internet (Tailscale Funnel), ne l'activer que pendant les démos.
- **iOS jamais compilé sur Mac** : le code iOS doit rester minimal (`iosMain`) ; le workflow GitHub Actions de la Phase 6 le vérifiera.
- **README** : encore le texte par défaut du wizard (Phase 6).
- **Port 8080 déjà utilisé** au lancement de l'API : une ancienne instance tourne encore. L'arrêter avec Ctrl+C, ou :
  ```powershell
  Get-NetTCPConnection -LocalPort 8080 -State Listen | ForEach-Object { Stop-Process -Id $_.OwningProcess }
  ```

---

## 11. Lancer le projet en local

1. **MariaDB** démarré, avec les bases :
   ```sql
   CREATE DATABASE covoiturage CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE DATABASE covoiturage_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. **`.env`** à la racine, copié depuis `.env.example`, avec ses propres identifiants (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`). Ne jamais le commiter.
3. **API** : `.\gradlew :server:run` → schéma et données créés automatiquement ; vérifier sur `http://localhost:8080/health`.
4. **Tests** : `.\gradlew :core:allTests :server:test`.
5. **App Android** : `.\gradlew :app:androidApp:installDebug`, puis dans l'app, lien « Serveur » pour choisir l'adresse de l'API.
   - Téléphone en USB : `adb reverse tcp:8080 tcp:8080` et adresse `http://localhost:8080`.
   - Émulateur : `http://10.0.2.2:8080`.
   - Même Wi-Fi : `http://<IP du PC>:8080` + règle de pare-feu sur le port 8080.
   - Tailscale : `http://<IP 100.x du PC>:8080`, ou l'adresse `https://…ts.net` avec Funnel.

**Comptes de démo** (mot de passe commun indiqué en tête de `V3__seed.sql`) :

| Rôle | Email |
|---|---|
| Conducteur (Production matin) | `lucas.martin@entreprise.example` |
| Passager (Comptabilité) | `emma.leroy@entreprise.example` |
| Conducteur (Production après-midi) | `hugo.lefebvre@entreprise.example` |
| Administrateur (gestion des postes) | `admin@entreprise.example` |

---

## 12. Checklist des livrables

- [x] Présence d'une API
- [x] Gestion du salarié (inscription, véhicule, adresse par géolocalisation)
- [x] Gestion des postes (services, horaires, CRUD admin)
- [ ] Création d'un covoiturage (Phase 4)
- [ ] Validation (évaluation) d'un covoiturage (Phase 5)
- [ ] Classement mensuel des conducteurs (Phase 5)
- [x] Jeu de données cohérent (vérifié par requêtes SQL ; à revérifier après la Phase 5)
- [ ] Aucun bug (tests complets et chasse aux bugs, Phase 6)
- [ ] `README.md` pour l'équipe et `docs/MODELES.md` (Phase 6)
- [ ] Build iOS via GitHub Actions (Phase 6)
