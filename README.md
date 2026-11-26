![Le logo de OuiChat](/icon.png "Logo OuiChat. Toute ressemblance n'est pas fortuite !")

# OuiChat – Un mode de vie : par HAJJI Amine et VACCARO Mathieu

## Description

OuiChat est un chat codé en JAVA entièrement automatisé sur un réseau local. Un utilisateur a juste besoin d'un pseudonyme pour communiquer avec les autres utilisateurs du réseau.

## Fonctionnalités

* Découverte automatique des utilisateurs via UDP broadcast
* User Interface intuitif
* Base de données integré localement permettant de garder en mémoire les message 
* Compatibilité : Windows, Linux et macOS (testé sur Windows 11, Linux Mint, Machine virtuel Ubuntu, macOS)

## Installation & Compilation (avec Maven)

Pour compiler et lancer les tests :
```bash
mvn compile
mvn test
```

Pour exécuter le programme principal :
```bash
mvn exec:java -Dexec.mainClass="Main" # Pour macOS et Linux
mvn exec:java -"Dexec.mainClass=Main" # Pour Windows 11
```

## Utilisation

Une fois l'application lancée, renseigner votre nom d'utilisateur, et chattez avec les autres utilisateurs

## Architecture Réseau

L'architecture réseau est divisé en deux points
* La phase de détection se fait par UDP afin de réaliser un broadcast
* La phase d'échange de message se fait par TCP pour être garanti sans perte

## Structure du Projet

* `main/Main` : classe principale, utilitaires
* `main/java/Annuaire/` : gestionnaire d'annuaire et objets utilisateur
* `main/java/Network/` : réception, émission, et thread réseau
* `main/java/Utils` : Utilitaire de commandes
* `main/java/UI` : Classe d'interface graphique
