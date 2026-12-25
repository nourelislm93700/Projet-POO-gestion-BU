# Gestion de Bibliothèque - Paris Nanterre

[![Tests OK](https://github.com/nourelislm93700/Projet-POO-gestion-BU/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/nourelislm93700/Projet-POO-gestion-BU/actions/workflows/tests.yml)

[![Sonar & Coverage](https://github.com/nourelislm93700/Projet-POO-gestion-BU/actions/workflows/sonar.yml/badge.svg?branch=main)](https://github.com/nourelislm93700/Projet-POO-gestion-BU/actions/workflows/sonar.yml)

[![Maintenabilité](https://sonarcloud.io/api/project_badges/measure?project=nourelislm93700_Projet-POO-gestion-BU&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=nourelislm93700_Projet-POO-gestion-BU)
[![Lignes dupliquées](https://sonarcloud.io/api/project_badges/measure?project=nourelislm93700_Projet-POO-gestion-BU&metric=duplicated_lines_density)](https://sonarcloud.io/summary/new_code?id=nourelislm93700_Projet-POO-gestion-BU)
[![Fiabilité](https://sonarcloud.io/api/project_badges/measure?project=nourelislm93700_Projet-POO-gestion-BU&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=nourelislm93700_Projet-POO-gestion-BU)
[![Couverture](https://sonarcloud.io/api/project_badges/measure?project=nourelislm93700_Projet-POO-gestion-BU&metric=coverage)](https://sonarcloud.io/summary/new_code?id=nourelislm93700_Projet-POO-gestion-BU)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=nourelislm93700_Projet-POO-gestion-BU&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=nourelislm93700_Projet-POO-gestion-BU)
[![Lignes de code](https://sonarcloud.io/api/project_badges/measure?project=nourelislm93700_Projet-POO-gestion-BU&metric=ncloc)](https://sonarcloud.io/summary/new_code?id=nourelislm93700_Projet-POO-gestion-BU)
[![Version](https://img.shields.io/github/v/tag/nourelislm93700/Projet-POO-gestion-BU?label=Version&sort=semver)](https://github.com/nourelislm93700/Projet-POO-gestion-BU/tags)

[![Quality Gate](https://sonarcloud.io/api/project_badges/quality_gate?project=nourelislm93700_Projet-POO-gestion-BU)](https://sonarcloud.io/summary/new_code?id=nourelislm93700_Projet-POO-gestion-BU)
[![Analysé par SonarQube Cloud](https://sonarcloud.io/images/project_badges/sonarcloud-light.svg)](https://sonarcloud.io/summary/new_code?id=nourelislm93700_Projet-POO-gestion-BU)

Application de bureau en Java pour gérer une bibliothèque universitaire : livres, bandes dessinées, ordinateurs portables, adhérents et emprunts.

Projet de Programmation Orientée Objet réalisé en 2023 dans le cadre du module **L02 MIASHS (MIAGE) - TD08** par **Nour El Islam EL-HADJ MIMOUNE**, puis repris et modernisé en 2026.

![Accueil : chiffres du jour, retours à venir et emprunts par mois](documentation/captures/accueil.png)

| Livres et BD | Emprunts |
| --- | --- |
| ![Couvertures des livres avec leur état](documentation/captures/livres.png) | ![Emprunts en cours et en retard](documentation/captures/emprunts.png) |
| **Adhérents** | **Mode sombre** |
| ![Liste des adhérents](documentation/captures/adherents.png) | ![Accueil en mode sombre](documentation/captures/mode-sombre.png) |

*Les adhérents visibles sur les captures sont inventés.*

## Fonctionnalités

- **Accueil** : livres et ordinateurs libres, retards, prochains retours, emprunts par mois, documents les plus empruntés.
- **Livres et BD** : couvertures ou tableau, filtres, ajout, modification et suppression. Les BD se consultent sur place.
- **Ordinateurs** : système, état, signalement d'une panne ou d'une réparation.
- **Adhérents** : fiche avec les emprunts en cours et passés.
- **Emprunts** : date de retour, retards, prolongation, historique complet. 5 livres et 1 ordinateur au maximum par adhérent.
- **Recherche** partout avec `Ctrl+K`, sans se soucier des accents.
- **Import et export CSV** (compatibles Excel), copie de sauvegarde, mode sombre.
- **Sauvegarde automatique** dans un fichier SQLite (`bibliotheque.db`), sans serveur à installer.

## Lancer l'application

Il faut un JDK (Java 8 ou plus récent).

1. Télécharger [le projet](https://github.com/nourelislm93700/Projet-POO-gestion-BU/archive/refs/heads/main.zip) et l'extraire.
2. Sous Windows, double-cliquer sur `lancer.bat`. Sous Linux ou macOS, taper `sh lancer.sh`.

Le lanceur compile les fichiers de `src/`, puis ouvre l'application. Au premier lancement, une **bibliothèque de démonstration** est créée automatiquement : 200 étudiants, 30 enseignants, un catalogue de livres et de BD, 40 ordinateurs et six mois d'emprunts. Tous les adhérents sont inventés.

Pour commencer sa propre bibliothèque : **Réglages > Vider la bibliothèque**. Le bouton « Charger la démonstration » de l'accueil permet ensuite de la retrouver.

**Depuis la version 2.0** : copier son fichier `bibliotheque.db` à côté de `lancer.bat`. Il est mis à jour au lancement, et l'ancien est gardé sous le nom `bibliotheque.db.v2`.

### Raccourcis

| Touches | Action |
| --- | --- |
| `Ctrl+K` | Rechercher partout |
| `Ctrl+N` | Nouvel emprunt |
| `Ctrl+F` | Rechercher dans la page |
| `Ctrl+1` à `Ctrl+6` | Changer de page |
| `Entrée`, `Suppr` | Ouvrir ou supprimer la fiche choisie |

## Compiler à la main

Depuis la racine du projet :

```bash
mkdir build
javac -encoding UTF-8 -cp "lib/*" -d build src/*.java

# Windows
java -cp "build;lib/*" FenetrePrincipale

# Linux / macOS
java -cp "build:lib/*" FenetrePrincipale
```

Le programme de test en console se lance avec `java -cp build TestBiblo`.

### Tests

Les tests de `test/` vérifient les règles d'emprunt, la base de données et l'import CSV. GitHub Actions les relance à chaque modification.

```bash
javac -encoding UTF-8 -cp "lib/*" -d build src/*.java test/*.java
java -cp "build:lib/*" TestsAutomatiques   # Windows : "build;lib/*"
```

## Architecture

Les 15 classes du projet de 2023 sont toujours dans `src/`, sous le même nom : `Adherant`, `AdherantButton`, `BandeDessinee`, `Bibliotheque`, `Document`, `Empruntable`, `FenetrePrincipale`, `Livre`, `LivreButton`, `Materiel`, `OrdinateurButton`, `OrdinateurPortable`, `Os`, `Statut` et `TestBiblo`. Les autres ont été ajoutées pour la nouvelle interface et l'enregistrement des données.

| Partie | Classes |
| --- | --- |
| Modèle | `Document` (`Livre`, `BandeDessinee`), `Materiel` (`OrdinateurPortable`), `Empruntable`, `Adherant`, `Emprunt`, `Bibliotheque`, `Os`, `Statut` |
| Règles et données | `Gestion`, `BaseDeDonnees`, `Refus`, `Csv`, `Exemples` |
| Pages | `FenetrePrincipale`, `Page`, `PageTableau`, `PageAccueil`, `PageDocuments`, `PageOrdinateurs`, `PageAdherents`, `PageEmprunts`, `PageReglages` |
| Boutons « Ajouter » | `AdherantButton`, `LivreButton`, `OrdinateurButton` |
| Fenêtres et affichage | `FenetreEmprunt`, `Fiche`, `Formulaire`, `RechercheRapide`, `Toast`, `Theme`, `Ui`, `Icone`, `Pastille`, `Couverture` |

- `Livre` et `BandeDessinee` héritent de `Document` ; `Livre` et `OrdinateurPortable` implémentent `Empruntable`.
- Les pages passent toujours par `Gestion`, qui vérifie les règles, enregistre dans la base, puis met à jour la mémoire.
- `PageTableau<T>` contient la recherche, les filtres, le tri, les actions et l'export communs à quatre pages.

## Documentation

Le dossier `documentation/` contient les comptes rendus d'origine :

- `1 - Pojet de POO.pdf` : héritage et polymorphisme.
- `2 - Projet POO Partie 03.pdf` : interface graphique et base de données.

## Bibliothèques utilisées

[FlatLaf](https://github.com/JFormDesigner/FlatLaf) 3.5.4 (apparence) et [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) 3.41.2.2 (base de données), sous licence Apache 2.0.
