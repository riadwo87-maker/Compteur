# Diagnostic téléphone

Application Android de **scan en lecture seule** pour examiner l’état du smartphone sans le modifier.

## Éléments analysés

- Modèle et version Android.
- Présence et autorisation de root.
- Applications désactivées avec `pm list packages -d`.
- Modules Magisk dans `/data/adb/modules`.
- Scripts root dans `/data/adb/service.d`.
- État de Facebook (`com.facebook.katana`) et Tasker (`net.dinglisch.android.taskerm`).

Le rapport peut être exporté via le menu de partage Android. Il contient uniquement des informations techniques et des noms de paquets.

## Prérequis

- Téléphone Android 8.0 ou supérieur.
- Root avec `su` pour le scan détaillé.
- Android SDK 34 pour compiler.

## Compilation

```bash
./gradlew assembleDebug
```

APK généré :

```text
app/build/outputs/apk/debug/app-debug.apk
```

Installation avec ADB :

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Utilisation

1. Ouvrir l’application.
2. Toucher **Lancer le scan** et autoriser root si demandé.
3. Consulter le rapport affiché.
4. Toucher **Exporter le rapport** pour le partager ou l’enregistrer.

## Attention

Cette application ne désactive, ne réactive et ne supprime aucun composant, aucune application et aucun fichier.
