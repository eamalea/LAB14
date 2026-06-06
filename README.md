# SecureStorageLabJava – Stockage sécurisé Android

Application de démonstration des bonnes pratiques de stockage de données sensibles sur Android : SharedPreferences (claires), EncryptedSharedPreferences, fichiers internes (UTF‑8 / JSON), cache temporaire, et stockage externe app‑specific.

## Fonctionnalités

- Sauvegarde / chargement de préférences utilisateur (nom, langue, thème)
- Stockage chiffré d’un token avec `EncryptedSharedPreferences`
- Écriture / lecture de fichier texte UTF‑8
- Sauvegarde / chargement d’une liste d’étudiants au format JSON
- Utilisation du cache temporaire + purge
- Export d’un fichier vers le stockage externe app‑specific
- Nettoyage complet des données (préférences, fichiers, cache)
- Aucun secret n’apparaît dans Logcat

## Sécurité

- `MODE_PRIVATE` pour tous les fichiers internes
- `EncryptedSharedPreferences` (AES‑256) pour le token
- Mot de passe masqué à l’écran (`inputType="textPassword"`)
- Logs limités aux informations non sensibles (longueur du token)
- Gestion centralisée des exceptions

## Installation

1. Cloner le dépôt
2. Ouvrir dans Android Studio
3. Synchroniser Gradle (les dépendances `security-crypto` seront chargées)
4. Lancer sur un émulateur ou un téléphone (API 24+)

## Utilisation

- Saisir un nom, choisir une langue, activer/désactiver le thème sombre
- Entrer un token (il sera stocké chiffré)
- Cliquer sur *Sauvegarder prefs* → le token est chiffré, les autres préférences sont sauvegardées en clair
- *Charger prefs* → restitue les valeurs et la longueur du token
- *Sauvegarder fichier JSON* → crée `students.json` et `note.txt` dans le stockage interne
- *Charger fichier JSON* → lit et affiche les données
- *Nettoyer tout* → supprime préférences, fichiers, cache

## Vérification avec Device File Explorer

Ouvrir **Device File Explorer** (Android Studio) :
- `/data/data/com.example.securestoragejava/files/` → contient `students.json`, `note.txt`
- `/data/data/com.example.securestoragejava/shared_prefs/` → `app_prefs.xml` (lisible), `secure_prefs.xml` (chiffré)
- `/data/data/com.example.securestoragejava/cache/` → fichiers temporaires

