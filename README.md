# Les ateliers de Chavignon

Application Android native en Kotlin et Jetpack Compose, destinée aux activités périscolaires de la petite section au CM2.

## Ouvrir le projet dans Android Studio

1. Téléchargez et décompressez l'archive.
2. Dans Android Studio, choisissez **Open** puis sélectionnez le dossier `AteliersDeChavignon`.
3. Acceptez la synchronisation Gradle et installez les composants du SDK Android proposés.
4. Lancez l'application sur un émulateur ou un appareil Android.

## Fonctionnalités du prototype

- Accueil et navigation entre les rubriques.
- Écran du coloriage du jour avec date, citation et mention « Périscolaire de CHAVIGNON ».
- Génération locale de premiers jeux : mots codés, mots mêlés et sudoku 4 × 4.
- Historique local des activités.
- Formulaire de diplôme.
- Export PDF et partage Android.

## État du développement

Ce dépôt contient une première base de travail et **n'est pas encore une version prête à distribuer**.

À développer et tester :
- vrais coloriages vectoriels adaptés à chaque tranche d'âge ;
- génération et validation robustes des grilles de mots mêlés et des sudokus ;
- mise en page complète des diplômes ;
- génération quotidienne planifiée avec WorkManager ;
- stockage Room, paramètres et gestion de l'historique ;
- connexion à un service IA sécurisé, avec repli local en cas d'absence de réseau ;
- tests automatisés, accessibilité et tests sur plusieurs appareils.


## Sécurité réseau et confidentialité

- L'application ne déclare aucun service, récepteur ou point d'entrée réseau serveur.
- Aucun serveur local ni socket en écoute n'est créé par le code de l'application.
- `INTERNET` est conservée uniquement pour permettre de futures requêtes sortantes vers le service IA.
- Le trafic HTTP en clair est interdit par la configuration Android ; seules les connexions TLS avec les autorités de certification système sont acceptées.
- Le composant de partage PDF (`FileProvider`) est non exporté et accorde un accès temporaire uniquement au destinataire choisi dans le partage Android.
- La sauvegarde automatique Android est désactivée (`allowBackup=false`).
- Aucun compte enfant ni profil nominatif n'est prévu. Éviter de saisir des informations identifiantes dans les activités.
- La connexion IA devra être exclusivement initiée par l'application vers un backend HTTPS ; aucune commande distante ni connexion entrante ne sera mise en place.
- La clé du fournisseur IA devra rester côté backend, jamais dans l'APK.

**Limite importante :** une application Android ne peut pas garantir à elle seule l'absence de toute connexion entrante au niveau de l'appareil ou du système. Cette version ne met toutefois en place aucun serveur réseau entrant et ne déclare aucun composant réseau récepteur. Les connexions sortantes futures devront être limitées au strict nécessaire et documentées.

## Génération IA et sécurité

Aucune clé d'API IA ne doit être intégrée à l'application Android. La future génération en ligne devra passer par un backend HTTPS qui conserve les secrets côté serveur. Les activités de base devront rester utilisables hors connexion.

## Configuration

- Android Gradle Plugin : 8.7.3
- Kotlin : 2.0.21
- Compile SDK : 35
- Minimum SDK : 26
- Java : 17

## Importer ce projet sur GitHub

1. Créez un dépôt GitHub vide.
2. Décompressez cette archive sur votre ordinateur.
3. Ouvrez le dépôt GitHub et choisissez **Add file → Upload files**.
4. Faites glisser le contenu du dossier `AteliersDeChavignon` (y compris les dossiers `app`, les fichiers Gradle et `.gitignore`) dans la zone de dépôt.
5. Validez avec **Commit changes**.

Vous pouvez aussi créer un dépôt local avec Git et le pousser vers GitHub depuis Android Studio ou un terminal.
