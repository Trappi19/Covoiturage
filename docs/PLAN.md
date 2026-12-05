# Plan — Covoiturage (CESI INFETPC1)

## Workflow Git

```
main ──────────────●────────────────●──────   (versions : v0.1, v0.2, v1.0 — tag à chaque merge)
                   ↑                ↑
dev  ──●──●──●─────●──●──●──●───────●──────   (intégration)
       ↑  ↑  ↑        ↑  ↑  ↑
feature/xxx  (une branche par étape, créée depuis dev, mergée dans dev)
```

- Chaque étape ci-dessous = une branche `feature/<nom>` depuis `dev`, mergée dans `dev` quand elle compile et passe les tests.
- `dev` → `main` aux jalons de version (tag `v0.1`, `v0.2`, `v1.0`).
- Commits en français, à ton nom, sans mention de l'IA. Jamais de `.env` / secrets.

## État actuel

- ✅ Projet KMP généré (`:app:androidApp`, `:app:shared`, `app/iosApp`, `:core`, `:server`).
- ✅ Migrations SQL écrites : `V1__init.sql` (schéma), `V2__referentiel.sql` (entreprise, services, postes), `V3__seed.sql` (~80 salariés, trajets, réservations, évaluations).
- ✅ Package : `fr.cesi.covoiturage`.
- ⚠️ Seed en dates relatives (`NOW() - INTERVAL`) : figées au jour où Flyway applique la migration. Prévoir une tâche Gradle `:server:resetDb` pour régénérer avant la démo.

---

## Étapes

### Phase 1 — Socle (J1)

| # | Branche | Contenu | À tester |
|---|---|---|---|
| 0 | `feature/setup` | Renommer le package, `.env.example`, `.gitignore` (`.env`) ; dépendances ajoutées dans `libs.versions.toml` au fil des étapes | `./gradlew build` OK |
| 1 | `feature/server-db` | Ktor (`0.0.0.0:8080`), `application.conf` (env vars), HikariCP + MariaDB, Flyway au démarrage, message clair si MariaDB éteint, `GET /health`, StatusPages (erreurs JSON) | `:server:run` → base créée + seed, `/health` = OK |
| 2 | `feature/core-dtos` | `core` : DTOs, enums (`Sens`, `StatutTrajet`, `StatutReservation`), constantes (points, rayon), règles de validation, Haversine + tests unitaires | `:core:allTests` |

### Phase 2 — API salariés / postes (J2)

| # | Branche | Contenu | À tester |
|---|---|---|---|
| 3 | `feature/api-auth` | Tables Exposed, `/auth/register`, `/auth/login` (BCrypt + JWT), `/me` GET/PUT | Login avec un compte de démo |
| 4 | `feature/api-referentiel` | `/entreprise`, `/services`, `/postes` (+ CRUD admin optionnel) | Liste des 4 postes |
| 5 | `feature/api-vehicule` | `/me/vehicule` GET/PUT/DELETE (immat unique, 1 max) | Ajouter / supprimer un véhicule |

### Phase 3 — App : socle + inscription (J2-J3) → **🏷 v0.1 (mi-parcours)**

| # | Branche | Contenu | À tester |
|---|---|---|---|
| 6 | `feature/app-socle` | Koin, Ktor Client (JWT auto), stockage token, URL API configurable, network security config / ATS, thème M3 (MaterialKolor, sombre), navigation, `UiState` | App démarre, erreur propre si API injoignable |
| 7 | `feature/app-auth` | Connexion + inscription multi-étapes (identité → poste → adresse GPS via Compass → véhicule) | Inscription sur téléphone réel |
| 8 | `feature/app-accueil-profil` | Accueil (poste, horaires), Profil (infos, véhicule, adresse, déconnexion) | Modifier son profil |

→ Merge `dev` → `main`, tag **v0.1** = démo du point d'étape.

### Phase 4 — Covoiturages (J4-J5)

| # | Branche | Contenu | À tester |
|---|---|---|---|
| 9 | `feature/api-trajets` | Trajets CRUD, `/trajets/compatibles`, `/salaries/compatibles` (horaires + Haversine + rayon), `/trajets/mes-trajets` | Recherche triée par distance |
| 10 | `feature/api-reservations` | Réservation, accepter/refuser/annuler, places restantes, `/me/reservations` | Trajet complet refusé |
| 11 | `feature/app-trajets` | Écrans Rechercher, Proposer, Mes trajets / Mes réservations, Appeler / Email | Parcours conducteur ↔ passager |

→ Tag **v0.2**.

### Phase 5 — Évaluation et classement (J6)

| # | Branche | Contenu | À tester |
|---|---|---|---|
| 12 | `feature/api-evaluations` | `/trajets/{id}/evaluations` (trajet passé, passager accepté, unique), calcul des points | Double évaluation → 409 |
| 13 | `feature/api-classement` | `/classement?mois=` (agrégation SQL) | Mois courant + précédent remplis |
| 14 | `feature/app-evaluation-classement` | Écran Évaluer, Classement (podium + liste + sélecteur de mois) | Les points apparaissent dans le classement |

### Phase 6 — Qualité et livraison (J7) → **🏷 v1.0**

| # | Branche | Contenu |
|---|---|---|
| 15 | `feature/tests` | Tests des routes (`testApplication`) sur `covoiturage_test`, tests métier |
| 16 | `feature/finitions-ui` | États vides, shimmer, snackbars, validations en direct, chasse aux bugs |
| 17 | `feature/docs` | `README.md` (installation équipe, pare-feu, IP, `adb reverse`, comptes de démo), `docs/MODELES.md`, workflow GitHub Actions iOS |

→ Merge final `dev` → `main`, tag **v1.0** pour la soutenance (J8).

---

## Valeurs par défaut (à confirmer)

| Sujet | Valeur proposée |
|---|---|
| Package | `fr.cesi.covoiturage` |
| Adresse entreprise | Rue Alfred Kastler, 14000 Caen (49.2119, -0.3668) — déjà dans `V2` |
| Fins de poste | 17h / 13h / 21h / 21h — déjà dans `V2` |
| Points | +10 / passager validant, +2 si note ≥ 4, 0 si non effectué |
| Rayon de recherche | 15 km |
| Durée du JWT | 7 jours |
| Mot de passe démo | celui du seed (`V3`) |
