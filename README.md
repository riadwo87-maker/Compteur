# Compteur

## Luminosité

Application Android 16 (API 36) avec un tile Quick Settings pour régler la luminosité à 50 %, 75 % ou 100 %.

Le tile affiche le pourcentage actuel directement dans son icône. Un clic dessus fait défiler les niveaux **50 % → 75 % → 100 % → 50 %**.

### Installation

1. Installer `artifacts/luminosite-android16-debug.apk` sur le téléphone.
2. Ouvrir l’application **Luminosité** et autoriser la modification des réglages système.
3. Ajouter le tile **Luminosité** depuis les paramètres rapides Android.

### Compilation

```bash
./gradlew assembleDebug
```

L’APK de test se trouve ensuite dans `app/build/outputs/apk/debug/`.