# INSTALL.md

## Naval Battle – Guide d’installation et de lancement

Ce document explique comment **compiler**, **installer** et **lancer** l’application *Naval Battle* (jeu de bataille navale en Java avec interface Swing).

---

## 1. Prérequis

Avant de commencer, assure-toi d’avoir installé :

- **Java JDK 17 ou supérieur**
  - Vérifier avec :
    ```bash
    java -version
    ```
- Un **système d’exploitation compatible**
  - Windows
  - Linux
  - macOS
- (Optionnel mais recommandé)
  - **IDE Java** : IntelliJ IDEA, Eclipse ou VS Code

---

## 2. Récupération du projet

### Depuis une archive ZIP
1. Télécharger l’archive du projet
2. Extraire le dossier dans un emplacement de votre choix

### Depuis Git
```bash
git clone https://git.unistra.fr/adjei-giese/a31-bataille-navale.git
cd a31-bataille-navale
```

## 3. Compilation du projet
Depuis la racine du projet:
```bash
javac -d out src/Main.java
```
