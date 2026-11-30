# MyRéservation — application Android de gestion des réservations

Application **Android hors ligne** de gestion des réservations et prestations,
personnalisable par chaque professionnel : chambres, transports, bateaux,
menus, location de matériel, soins, etc.

> **Une installation = un responsable = un établissement.** Les données restent
> sur le téléphone. Aucune permission `INTERNET` n'est demandée, aucun serveur
> n'est utilisé, aucune synchronisation automatique n'existe dans la version 1.

## Fonctionnalités (version 1 — MVP)

- **Configuration locale** : nom de l'activité, devise, fuseau horaire — sans
  inscription en ligne.
- **Catégories personnalisables** : créer, renommer, réordonner, archiver.
- **Services et tarifs** : prix, unité (nuit, trajet, personne, heure, jour,
  unité, forfait), capacité, contrôle de disponibilité, actif/inactif.
- **Réservations** : client, téléphone, e-mail, statut, acompte, solde, notes,
  **plusieurs prestations par réservation**.
- **Prix historisés** : le tarif est copié dans la ligne de réservation au
  moment de l'enregistrement ; une modification ultérieure du service ne
  change pas l'historique.
- **Calendrier** (mois + jour) et **liste** avec recherche (client, référence)
  et filtres par statut.
- **Contrôle de conflits atomique sur l'appareil** : écriture + vérification
  dans la même transaction Room. Règle hébergement **arrivée incluse, départ
  exclu** ; capacité illimitée = jamais bloqué artificiellement.
- **Tableau de bord** : arrivées, départs, en attente, montant prévu du jour
  (chaque indicateur explique ce qu'il calcule).
- **Sauvegarde / restauration** : export JSON complet, **optionnellement
  chiffré** (AES-256-GCM + mot de passe, clé dérivée PBKDF2-SHA256 —
  120 000 itérations), avec empreinte SHA-256 et vérification de version ;
  la restauration remplace les données après confirmation explicite et
  s'exécute en une transaction (interruption = base inchangée).
- **Interface bilingue français / anglais**, commutable dans les Réglages.

## Construire l'APK

### Sur GitHub (recommandé — pas besoin d'installer Java)

Chaque push sur la branche `arena/1c9cc3d8-my-r-servation` déclenche le
workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml)
qui compile l'APK et :

1. le dépose dans **Actions → artefact `MyReservation-APK`** (téléchargement
   depuis l'onglet Artifacts de la page d'exécution) ;
2. le commit dans le dépôt : [`artifacts/MyReservation-v1.1.1.apk`](artifacts/).

### Sur votre ordinateur

Prérequis : JDK 17, Android Studio (ou SDK Android 34).

```bash
./gradlew assembleRelease
# APK : app/build/outputs/apk/release/app-release.apk
```

> L'APK est signé avec la **clé fixe de démonstration** du dépôt
> (`keystore/release.p12`) : toutes les versions futures s'installent par-dessus
> sans désinstaller. Pour une distribution sérieuse ou le Play Store, remplacer
> par une clé de production stockée hors du dépôt (voir `app/build.gradle.kts`).

Installation sur le téléphone : copier l'APK, autoriser « Installer des
applications inconnues » pour le gestionnaire de fichiers/navigateur, ouvrir
le fichier.

## Architecture

```text
app/src/main/java/mg/alphaprod/mreservation/
├── MainActivity.kt            Navigation Compose + barre d'onglets
├── data/                      Room (SQLite) : entités, DAO, base, préférences
├── domain/                    Règles métier : disponibilité, formatage, sauvegarde
├── i18n/Strings.kt            Textes FR / EN
└── ui/                        Écrans Compose + MainViewModel
```

- **Base locale** : SQLite via Room, version 1, schéma exporté (`app/schemas`).
  Toute évolution de schéma devra ajouter une `Migration(n, n+1)` conservant
  les données.
- **Écritures importantes** (réservation, restauration) : `withTransaction`
  → contrôle et écriture atomiques.
- **Dates** : `epochDay` (LocalDate), intervalles semi-ouverts
  `[début, fin)` ; nuits = `fin - début` (min. 1).
- **Aucune permission réseau** dans le manifeste.

## Sécurité et limites (à connaître)

- Les données ne sont protégées que par la sécurité du téléphone ; un appareil
  partagé ou compromis n'est pas automatiquement protégé.
- Une sauvegarde **non chiffrée** contient les données en clair : la copier
  sur un support sûr.
- Si le mot de passe d'une sauvegarde chiffrée est perdu, elle ne peut plus
  être restaurée (avertissement affiché dans l'application).
- L'export manuel n'est pas une sauvegarde automatique : penser à l'exporter
  régulièrement et à tester une restauration.
- Aucune synchronisation : deux téléphones ne se voient pas et peuvent créer
  des réservations contradictoires.

## Tests avant utilisation réelle

Checklist complète dans le cahier des charges
([`docs/README-projet-reservations.md`](docs/README-projet-reservations.md)) :
fonctionnement hors ligne, migrations, conflits de réservation, export /
restauration sur un second appareil, fichiers corrompus, mot de passe oublié,
interruption de restauration.

## Feuille de route (hors version 1)

- Ressources physiques distinctes des services (bateau n° 1, véhicule…)
- Paiements détaillés (acomptes multiples, historique)
- Export CSV lisible (complément, pas une restauration)
- Comptes, employés, synchronisation en ligne (nécessite serveur, permissions
  et contrôle de conflits côté serveur)
- iPhone / web / ordinateur
