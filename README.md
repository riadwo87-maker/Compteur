# Compteur

## Luminosité

Application Android 16 (API 36) avec un tile Quick Settings pour régler la luminosité à 50 %, 75 % ou 100 %.

Le tile affiche le pourcentage actuel directement dans son icône. Un clic dessus fait défiler les niveaux **50 % → 75 % → 100 % → 50 %**.

### Autres tuiles

- **Réseau** : affiche 5G ou 4G et bascule entre les deux avec root.
- **Fréquence** : affiche la fréquence actuelle et alterne entre 60 et 120 Hz avec root.
- **FPS** : active ou désactive avec root l’option développeur d’affichage de la fréquence d’actualisation.

### Installation

1. Installer `artifacts/luminosite-android16-v1.3.apk` sur le téléphone.
2. Ouvrir l’application **Luminosité** et autoriser la modification des réglages système.
3. Ajouter le tile **Luminosité** depuis les paramètres rapides Android.

### Compilation

```bash
./gradlew assembleDebug
```

L’APK de test se trouve ensuite dans `app/build/outputs/apk/debug/`.