# Réparation des composants Android

Application Android de diagnostic et de réparation pour les **258 composants uniques** passés à l’état désactivé dans le journal fourni, répartis dans **107 paquets**. Elle ne modifie aucune autre liste de composants.

## Fonctionnalités

- Affiche les 258 composants avec l’état actuel du composant et de son paquet.
- Liste les paquets désactivés avec `pm list packages -d`.
- Permet de sélectionner les composants à réparer.
- Crée une sauvegarde JSON horodatée avant chaque modification.
- Exécute les commandes root uniquement après confirmation.
- Propose deux actions :
  - **Activer** : `pm enable --user 0 PACKAGE/COMPONENT` ;
  - **État par défaut** : `pm default-state --user 0 PACKAGE/COMPONENT`.
- Permet aussi d’activer les paquets désactivés sélectionnés.

## Prérequis

- Téléphone Android 8.0 ou supérieur, rooté avec `su`.
- Android SDK 34 pour compiler.
- Autoriser l’application à exécuter `su` lorsque Android le demande.

## Compilation

Ouvrir ce dossier dans Android Studio, ou depuis un terminal avec le SDK configuré :

```bash
./gradlew assembleDebug
```

L’APK de debug est généré dans :

```text
app/build/outputs/apk/debug/app-debug.apk
```

Installation avec ADB :

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Utilisation

1. Ouvrir l’application : la liste des composants s’affiche sans root.
2. Cocher les éléments à réparer, puis toucher **Autoriser root** et accepter la demande.
3. Choisir **Activer les cochés** ou **Rendre par défaut**, puis confirmer.
4. Pour les paquets désactivés, ouvrir **Applications désactivées**, cocher les paquets, puis confirmer.

## Sauvegardes

Les sauvegardes JSON sont créées dans :

```text
Android/data/com.example.reparation/files/backups/
```

Si le stockage externe est indisponible, elles sont créées dans le stockage interne de l’application. Chaque fichier contient les états des composants et des paquets avant modification.

## Attention

Cette application modifie l’état activé/désactivé d’autres applications. Elle ne désinstalle aucun APK et ne supprime aucune donnée. Vérifier la sélection et la confirmation avant toute action de masse.
