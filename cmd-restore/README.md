# Script CMD de restauration des composants

Ce script Windows réactive les **258 composants uniques** modifiés dans le journal. Il cible **l’utilisateur Android 0** par défaut ; pour un autre profil, modifie `set "USER_ID=0"` dans le script.

## Utilisation

Place `adb.exe` dans ton `PATH` ou lance le script depuis `C:\platform-tools`.

Pour forcer l’activation :

```bat
restore-components.bat
```

Pour restaurer l’état par défaut du manifeste :

```bat
restore-components.bat default
```

Le script :

1. Vérifie qu’un appareil ADB autorisé et root sont disponibles.
2. Crée une sauvegarde `packages-before-*.txt` avec `dumpsys package`.
3. Demande confirmation avant toute modification.
4. Exécute `pm enable` ou `pm default-state` pour chaque composant.
5. Écrit les résultats dans `restore-*.log`.

## Attention

Le script cible uniquement les 258 composants du journal. Il ne désinstalle aucune application et ne supprime aucune donnée. Vérifie la confirmation avant de continuer.
