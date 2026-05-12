# MindBattle Arena

MindBattle Arena est une application mobile de mini-jeux développée en Kotlin dans le cadre d’un projet universitaire.  
Le projet combine réflexion, rapidité, capteurs mobiles et communication Bluetooth entre appareils.

## Fonctionnalités

L’application propose 3 modes de jeu :

- Mode solo
- Mode duo
- Mode entraînement

Le mode duo utilise une communication Bluetooth basée sur des sockets Java afin de connecter deux appareils mobiles et permettre des interactions en temps réel.

## Technologies utilisées

- Kotlin (développement Android)
- Java Sockets (Bluetooth communication)
- Android Sensors API
- Git / GitHub

## Fonctionnalités Bluetooth

Le projet implémente une communication Bluetooth entre deux téléphones Android :

- découverte et connexion des appareils
- échange de données via sockets Java
- synchronisation des parties multijoueurs
- communication temps réel entre joueurs

## Mini-jeux

### Devine l’image
Une image floue est affichée et le joueur doit deviner le bon élément.

- score basé sur la rapidité et la précision
- catégorie : Question/Réponse

### Angle Master
Le joueur doit incliner son téléphone pour atteindre un angle précis.

- utilisation des capteurs du téléphone
- score basé sur le temps et la précision
- catégorie : Capteurs

### Dessin de précision
Le joueur doit reproduire une image affichée brièvement.

- comparaison avec l’image originale
- catégorie : Mouvement sur écran

### Anagramme
Reconstitution d’un mot caché à partir de lettres mélangées.

- score basé sur le temps et la longueur du mot
- catégorie : Question/Réponse

### Chef d’orchestre
Le joueur doit produire un son dans une zone d’intensité définie.

- utilisation du microphone
- score basé sur le temps
- catégorie : Capteurs

### Séquence rythmique
Le joueur doit reproduire une séquence lumineuse affichée à l’écran.

- score basé sur la longueur de la séquence et le temps
- catégorie : Mémoire / Interaction écran

## Architecture du projet

Le projet suit une architecture Android modulaire avec :

- gestion des activités et fragments
- communication Bluetooth via sockets
- gestion des capteurs Android
- système de score et de progression

## Compétences développées

- Développement Android avec Kotlin
- Communication Bluetooth en Java
- Gestion des capteurs mobiles
- Synchronisation temps réel entre appareils
- UX/UI mobile
- Gestion de mini-jeux interactifs

