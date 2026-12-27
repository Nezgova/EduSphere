/*
 * Projet : EduSphere
 * Fichier : TaskRepository.java
 * Description : Accès aux tâches du planning pour les écrans (Calendrier,
 *               Formulaire, Détails, Dashboard). Utilise le DAO Room : les
 *               tâches sont enregistrées dans la base et restent après la
 *               fermeture de l'application. Données de démonstration ajoutées
 *               au premier lancement.
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import android.content.Context;

import com.example.edusphere.data.AppDataBase;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public final class TaskRepository {

    private static TaskRepository instance;

    private final TaskDao dao;

    private TaskRepository(Context context) {
        dao = AppDataBase.getInstance(context).taskDao();
        // Premier lancement : la table est vide, on ajoute les données de démonstration.
        if (dao.compter() == 0) {
            seedDemoData();
        }
    }

    /** Une seule instance partagée par tous les écrans. */
    public static TaskRepository getInstance(Context context) {
        if (instance == null) {
            instance = new TaskRepository(context);
        }
        return instance;
    }

    // ---------------------------------------------------------------- lecture

    /** Toutes les tâches, triées par date. */
    public List<Task> getAll() {
        return dao.consulter();
    }

    /** Tâches d'un jour précis (de minuit à minuit), triées par heure. */
    public List<Task> getForDay(Calendar day) {
        return dao.consulterEntre(startOf(day), startOfNextDay(day));
    }

    public boolean hasTasksOn(Calendar day) {
        return dao.compterEntre(startOf(day), startOfNextDay(day)) > 0;
    }

    /** Tâches à venir (à partir de maintenant), limitées à {@code max} éléments. */
    public List<Task> getUpcoming(int max) {
        long now = System.currentTimeMillis();
        List<Task> result = new ArrayList<>();
        for (Task t : getAll()) {
            long ref = t.hasDeadline() ? t.getDeadlineMillis() : t.getDateTimeMillis();
            if (ref >= now) {
                result.add(t);
            }
            if (result.size() == max) {
                break;
            }
        }
        return result;
    }

    public Task findById(int id) {
        return dao.trouverParId(id);
    }

    // ---------------------------------------------------------- modification

    public Task add(String title, String description, TaskType type,
                    long dateTimeMillis, long deadlineMillis, int reminderIndex) {
        Task task = new Task(title, description, type,
                dateTimeMillis, deadlineMillis, reminderIndex);
        long id = dao.ajouter(task);
        task.setId((int) id);
        return task;
    }

    public boolean update(Task task) {
        return dao.modifier(task) > 0;
    }

    public boolean delete(int id) {
        Task task = dao.trouverParId(id);
        return task != null && dao.supprimer(task) > 0;
    }

    // ------------------------------------------------------------- utilitaires

    /** Minuit du jour donné, en millisecondes. */
    private static long startOf(Calendar day) {
        return DateFormats.startOfDay(day).getTimeInMillis();
    }

    /** Minuit du lendemain (fin exclue de l'intervalle). */
    private static long startOfNextDay(Calendar day) {
        Calendar next = DateFormats.startOfDay(day);
        next.add(Calendar.DAY_OF_MONTH, 1);
        return next.getTimeInMillis();
    }

    /** Construit une date relative à aujourd'hui : décalage en jours + heure:minute. */
    private static long at(int dayOffset, int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, dayOffset);
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /**
     * Données de démonstration (exigées par la répartition) placées autour
     * de la date du jour pour qu'elles soient toujours visibles.
     */
    private void seedDemoData() {
        add("TP Android", "Terminer les interfaces XML du module Planning.",
                TaskType.DEVOIR, at(0, 10, 0), at(0, 23, 59), 2);
        add("Réviser SQL", "Jointures, GROUP BY et sous-requêtes (chapitre 4).",
                TaskType.SEANCE, at(0, 14, 0), Task.NO_DEADLINE, 1);
        add("Séance : Android", "Cours en salle B12 — Intents et cycle de vie.",
                TaskType.SEANCE, at(1, 14, 0), Task.NO_DEADLINE, Task.NO_REMINDER);
        add("Devoir : Base de données", "Exercices 1 à 5 sur la normalisation.",
                TaskType.DEVOIR, at(2, 12, 0), at(2, 23, 59), 0);
        add("Examen Java", "Héritage, interfaces, exceptions et collections.",
                TaskType.EXAMEN, at(4, 9, 0), Task.NO_DEADLINE, 3);
        add("Projet à rendre", "Rendu du projet EduSphere (code GitHub + APK).",
                TaskType.PROJET, at(7, 8, 30), at(7, 23, 59), 3);
        add("Réunion de groupe", "Point d'avancement avec l'équipe.",
                TaskType.AUTRE, at(-2, 17, 0), Task.NO_DEADLINE, Task.NO_REMINDER);
    }
}
