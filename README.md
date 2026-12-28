# EduSphere

EduSphere est une application Android de productivité et de gestion des études pour les étudiants. Ce dépôt contient le projet Android Studio initial ainsi qu'une petite structure de packages afin que chaque membre puisse commencer son travail de manière indépendante.

## Technologies et configuration actuelle du projet

- Android Studio
- Java et interfaces Android en XML
- Android Gradle Plugin 9.4.1 avec Gradle 9.6 (via le Gradle Wrapper inclus)
- Package et identifiant de l'application : `com.example.edusphere`
- Compile SDK / Target SDK : 37
- SDK minimum : 24 (Android 7.0)
- Compatibilité du code source Java : Java 11
- Outil Java du démon Gradle configuré par le projet : JDK 25
- AndroidX AppCompat, Material Components, ConstraintLayout et Activity

Utilisez le JDK Gradle sélectionné dans Android Studio pour ce projet (JDK 25 est indiqué dans `gradle/gradle-daemon-jvm.properties`). Java 11 correspond au niveau du langage utilisé pour compiler le code de l'application ; ce n'est pas le même paramètre que le JDK qui exécute Gradle.

## Équipe et responsabilités

| Membre | Responsabilité | Branche suggérée |
| --- | --- | --- |
| Mohamed Nezhari | Calendrier / planning : vue calendrier, création, modification et suppression de tâches, dates et échéances | `feature/calendar-planning` |
| AIT OUCHEN Soufiane | Notes : interface et fonctionnalités liées aux notes | `feature/notes` |
| Er-raqui Abdelouafi | Connexion / inscription, profil et tableau de bord | `feature/auth-profile-dashboard` |
| MARSI Nouhaila | Minuteur Focus | `feature/focus-timer` |
| **[Nom du cinquième membre - à confirmer]** | **[Rôle de coordination/intégration - à confirmer]** | **[branche - à confirmer]** |

Le cinquième membre reste volontairement non attribué jusqu'à la confirmation de son nom et de son rôle par l'équipe.

## Première installation

### 1. Cloner le dépôt

Après avoir envoyé le projet sur GitHub, remplacez l'adresse fictive par l'URL réelle du dépôt :

```bash
git clone https://github.com/PROPRIETAIRE/DEPOT.git
cd DEPOT
```

### 2. Ouvrir le projet dans Android Studio

1. Lancez Android Studio et choisissez **Open**.
2. Sélectionnez le dossier cloné `EduSphere` (celui qui contient `settings.gradle.kts`).
3. Si Android Studio demande de faire confiance au projet ou d'exécuter la synchronisation Gradle, acceptez.
4. Laissez Gradle télécharger les dépendances. Conservez les fichiers `gradlew`, `gradlew.bat` et `gradle/wrapper/` inclus : ils garantissent que toute l'équipe utilise la version de Gradle du projet.

### 3. Installer le SDK et choisir un JDK

1. Ouvrez **Tools > SDK Manager** et installez Android SDK Platform 37 ainsi que les Build Tools correspondants si Android Studio indique qu'ils sont manquants.
2. Ouvrez **File > Settings > Build, Execution, Deployment > Build Tools > Gradle**, puis sélectionnez un JDK Gradle compatible avec le projet. Ce projet indique JDK 25 pour le démon Gradle.
3. Android Studio crée le fichier `local.properties` avec l'emplacement du SDK sur chaque ordinateur. Ne committez jamais ce fichier : son chemin est spécifique à chaque machine.

### 4. Créer ou sélectionner un émulateur

1. Ouvrez **Tools > Device Manager**.
2. Créez un appareil virtuel, choisissez une image système téléchargée et terminez la configuration ; vous pouvez aussi sélectionner un appareil Android connecté avec le débogage USB activé.
3. Sélectionnez l'appareil dans la barre d'outils, puis cliquez sur **Run**.

## Lancer l'application

Après la synchronisation Gradle, choisissez la configuration d'exécution `app`, sélectionnez un émulateur ou un appareil, puis cliquez sur le bouton vert **Run**. Android Studio compilera et installera la version de débogage de l'application.

## Dépannage

- **SDK incompatible ou introuvable :** installez SDK Platform 37 dans SDK Manager, puis utilisez **File > Sync Project with Gradle Files**. Ne copiez pas le fichier `local.properties` d'un autre membre.
- **Échec de la synchronisation Gradle :** vérifiez votre connexion internet lors de la première synchronisation, utilisez le Gradle Wrapper inclus, puis essayez **File > Invalidate Caches / Restart** seulement si une synchronisation normale échoue toujours.
- **Erreur JDK / `JAVA_HOME` :** sélectionnez le JDK Gradle du projet dans Android Studio. En ligne de commande, corrigez `JAVA_HOME` pour qu'il pointe vers un JDK installé ; un ancien chemin ou un JDK supprimé empêchera Gradle de démarrer.
- **Composants SDK manquants :** retournez dans SDK Manager, installez la plateforme ou les Build Tools demandés dans le message d'erreur, puis synchronisez de nouveau.
- **L'émulateur ne démarre pas :** ouvrez Device Manager, vérifiez que l'image système est installée, faites un démarrage à froid de l'appareil et activez la virtualisation matérielle si Android Studio le demande.

## Workflow Git recommandé pour l'équipe

1. Clonez le dépôt, ouvrez-le dans Android Studio et autorisez la synchronisation Gradle.
2. Avant de commencer, mettez à jour votre branche locale `main` :

   ```bash
   git switch main
   git pull origin main
   ```

3. Créez une branche pour votre module, par exemple `git switch -c feature/notes`.
4. Travaillez, autant que possible, uniquement dans les fichiers et ressources de votre module attribué.
5. Créez des commits clairs et ciblés, par exemple `feat: add notes screen skeleton`.
6. Envoyez la branche : `git push -u origin feature/notes`.
7. Ouvrez une Pull Request vers `main`.
8. Relisez les changements, résolvez les conflits et fusionnez seulement si le projet compile encore.

Évitez de modifier `AndroidManifest.xml`, `BaseActivity`, les couleurs/thèmes globaux ou la navigation commune en même temps qu'un autre membre sans vous coordonner. Chaque fichier Java et XML ajouté pour le cours doit contenir un commentaire d'en-tête avec le projet, le nom du fichier, sa description et le membre responsable.

## Structure actuelle des modules

Les packages suivants sont volontairement de simples placeholders. Ils établissent la répartition sans choisir prématurément les Activities, Fragments, la navigation, le stockage ou l'interface :

- `calendar` - Mohamed Nezhari
- `notes` - AIT OUCHEN Soufiane
- `auth`, `profile` et `dashboard` - Er-raqui Abdelouafi
- `focus` - MARSI Nouhaila

Aucune fonctionnalité, navigation, backend, base de données, authentification, logique de minuteur ou intégration IA/voix n'a été ajoutée à cette étape de mise en place.
