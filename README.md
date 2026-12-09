# MesDevoirs 📚

Application Android native de gestion des devoirs, réalisée dans le cadre du mini-projet final du module de développement mobile (L3 GLSI, ISIM Médenine, 2026-2027).

**Vision :** aider l'étudiant à ne plus oublier aucun devoir en les organisant par matière et par urgence.

## Fonctionnalités
- Gestion des matières (ajout, modification, suppression)
- Gestion des devoirs de chaque matière avec date limite
- Calcul des jours restants et tri par urgence (en retard, urgent, à venir)
- Pourcentage de devoirs terminés par matière
- Intents implicites : ajout au calendrier, partage, e-mail à l'enseignant
- Réglages mémorisés : thème sombre, ordre de tri, prénom
- Interface en français et en anglais, mode paysage

## Technique
Java 17 · Android Studio · minSdk 24 · ViewBinding · Room (relation 1–N, CASCADE) · ViewModel + LiveData · RecyclerView + ListAdapter + DiffUtil · SharedPreferences

Architecture : `Activity → ViewModel → Repository → DAO → Room`

## Auteur
Alaa KROUNA — L3 GLSI, Groupe 2 — Enseignant : M. Ali CHOUIKHI


## Installation et test
1. Télécharger le fichier `MiniProjet_KROUNA_Alaa_GLSI_3.apk` (déposé sur Classroom).
2. Sur un téléphone Android 7.0 ou plus récent, ouvrir le fichier et autoriser l'installation.
3. Ou bien : ouvrir le projet dans Android Studio, puis lancer **Run ▶** sur un émulateur ou un téléphone.

## Organisation du projet
- `ui` : les 6 écrans (Splash, matières, formulaires, devoirs, réglages) et les adaptateurs
- `data` : entités Room, DAO, base de données et Repository
- `viewmodel` : MatiereViewModel, DevoirViewModel
- `util` : DateUtils (calcul des jours restants), IntentUtils (intents implicites), PrefsManager (réglages)
