/*
 * Projet : EduSphere
 * Fichier : TaskRepository.java
 * Description : Stockage en mémoire (données fictives) des tâches du planning.
 *               Remplacé plus tard par la base de données ; pour le TP UI les
 *               données vivent tant que l'application est ouverte.
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class TaskRepository {

    private static TaskRepository instance;

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    private TaskRepository() {
        seedDemoData();
    }

    /** Une seule liste partagée par tous les écrans (Calendrier, Formulaire, Détails). */
    public static synchronized TaskRepository getInstance() {
        if (instance == null) {
            instance = new TaskRepository();
        }
        return instance;
    }

    // ---------------------------------------------------------------- lecture

    public List<Task> getAll() {
        List<Task> copy = new ArrayList<>(tasks);
        sortByDate(copy);
        return copy;
    }

    /** Tâches d'un jour précis, triées par heure. */
    public List<Task> getForDay(Calendar day) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.isOnDay(day)) {
                result.add(t);
            }
        }
        sortByDate(result);
        return result;
    }

    public boolean hasTasksOn(Calendar day) {
        for (Task t : tasks) {
            if (t.isOnDay(day)) {
                return true;
            }
        }
        return false;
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
        for (Task t : tasks) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    // ---------------------------------------------------------- modification

    public Task add(String title, String description, TaskType type,
                    long dateTimeMillis, long deadlineMillis, int reminderIndex) {
        Task task = new Task(nextId++, title, description, type,
                dateTimeMillis, deadlineMillis, reminderIndex);
        tasks.add(task);
        return task;
    }

    public boolean delete(int id) {
        Task t = findById(id);
        return t != null && tasks.remove(t);
    }

    // ------------------------------------------------------------- utilitaires

    private static void sortByDate(List<Task> list) {
        Collections.sort(list, Comparator.comparingLong(Task::getDateTimeMillis));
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
