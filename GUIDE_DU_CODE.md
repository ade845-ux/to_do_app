# Guide de lecture du code - Mes tâches

Ce guide accompagne [`MainActivity.java`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java). Les liens vers le fichier ouvrent directement la zone à lire dans un éditeur compatible.

## Le chemin le plus facile pour comprendre l'application

Lis le code dans cet ordre :

1. [La classe `Task`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L57) : les données d'une tâche.
2. [`onCreate()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L68) : ce qui démarre quand l'écran s'ouvre.
3. [`showHome()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L82) : comment l'écran principal est construit.
4. [`renderTasks()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L129) : comment les tâches apparaissent et réagissent aux clics.
5. [`showTaskForm()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L186) : comment on ajoute ou modifie une tâche.
6. [`saveTasks()` et `loadTasks()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L210) : comment les données sont conservées.

## 1. Une tâche, c'est quoi dans le code ?

Dans la classe `Task`, les variables représentent les informations d'une ligne :

- `title` : son titre;
- `description` : son explication;
- `due` : sa date au format `année-mois-jour`;
- `startTime` et `endTime` : heures de début et de fin au format `HH:mm`;
- `status` : À faire, En cours ou Terminée;
- `done` : valeur vraie/faux qui dit si la tâche est cochée.

La classe `Task` est un **modèle** : elle garde les informations, mais ne dessine pas l'écran.

## 2. Comment l'écran démarre ?

Dans [`onCreate()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L68), Android appelle `loadTasks()` pour relire les données. Si aucune tâche n'existe encore, `addExamples()` en prépare quelques-unes. Puis `showHome()` affiche l'accueil.

Une `Activity` est un écran Android. [Documentation Android sur les Activity](https://developer.android.com/guide/components/activities/intro-activities).

## 3. Comment l'écran est construit ?

Dans [`showHome()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L82), on crée les vues en Java :

- `LinearLayout` aligne les éléments verticalement ou horizontalement;
- `TextView` affiche du texte;
- `MaterialButton` affiche un bouton;
- `MaterialCardView` sert de carte;
- `ScrollView` permet de faire défiler la liste.

Le bouton « Nouvelle » appelle `showTaskForm(null)`. Le `null` signifie qu'on crée une nouvelle tâche plutôt qu'en modifier une existante.

**Dans cette version, l'écran n'est pas dessiné par le XML.** `showHome()` appelle `setContentView(root)` pour afficher la vue Java construite. Le fichier [`activity_main.xml`](app/src/main/res/layout/activity_main.xml) est seulement le modèle initial « Hello World ».

Pour comparer avec la méthode XML d'Android : [Déclarer une interface avec des layouts](https://developer.android.com/develop/ui/views/layout/declaring-layout).

## 4. Comment une tâche arrive dans la liste ?

Dans [`showTaskForm()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L186), le formulaire demande le titre, la description, la date, les heures et le statut.

- Le sélecteur de date est un [`DatePickerDialog`](https://developer.android.com/reference/android/app/DatePickerDialog).
- Les sélecteurs d'heure sont des [`TimePickerDialog`](https://developer.android.com/reference/android/app/TimePickerDialog).
- Le titre ne peut pas être vide.
- L'heure de fin doit être après l'heure de début.
- `findConflict()` cherche une tâche qui chevauche le nouvel horaire le même jour. Il affiche un avertissement, mais laisse la personne choisir.
- Si tout va bien, le programme crée un objet `Task`, appelle `saveTasks()`, ferme le formulaire et rappelle `showHome()`.

Quand on modifie une tâche, `editing` contient déjà la tâche choisie. Le formulaire reprend ses valeurs et les remplace au moment de l'enregistrement.

## 5. Comment la case change le statut ?

Dans [`renderTasks()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L129), chaque ligne reçoit une case à cocher. Le code qui réagit à son clic est le listener de `cb` :

1. Il lit l'état de la case avec `cb.isChecked()`.
2. Il met à jour `task.done` et `task.status`.
3. Il appelle `saveTasks()` pour conserver le changement.
4. Il rappelle `showHome()` pour reconstruire l'écran avec la nouvelle valeur.

Dans Android, un listener est une fonction appelée en réponse à une action, comme un clic. L'écriture `v -> ...` est une **lambda** Java : une façon courte d'écrire cette fonction.

## 6. Comment les tâches restent après fermeture ?

[`saveTasks()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L216) transforme les tâches en texte JSON et le range dans `SharedPreferences`. [`loadTasks()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L210) fait l'opération inverse au prochain démarrage.

- [`SharedPreferences`](https://developer.android.com/training/data-storage/shared-preferences) : stockage local simple de petites données.
- [`JSONObject`](https://developer.android.com/reference/org/json/JSONObject) et [`JSONArray`](https://developer.android.com/reference/org/json/JSONArray) : objets et listes au format JSON.

Cette sauvegarde est locale au téléphone; elle ne synchronise pas les tâches avec Internet.

## 7. Les autres actions

- [`showDetails()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L157) ouvre la fiche détail.
- [`confirmDelete()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L166) demande confirmation, retire la tâche, sauvegarde et rafraîchit la liste.
- [`findConflict()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L225) vérifie si deux tâches non terminées se chevauchent à la même date.
- [`isOverdue()`](app/src/main/java/fr/iutlan/to_do_list/MainActivity.java#L230) détermine si une tâche a dépassé son horaire.

## Mots à retenir pour l'explication orale

**Modèle** = forme des données d'une tâche.  
**Vue** = ce qui s'affiche à l'écran.  
**Listener** = code déclenché par un clic ou une sélection.  
**Persistance** = conservation des données après fermeture.  
**JSON** = façon d'écrire les données dans un texte structuré.
