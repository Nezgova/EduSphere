/*
 * Projet : EduSphere
 * Fichier : Task.java
 * Description : Modèle d'une tâche / d'un événement du planning
 *               (titre, description, type, date/heure, échéance et rappel).
 *               Entité Room : chaque objet Task est une ligne de la table « tache ».
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Calendar;

@Entity(tableName = "tache")
public class Task {

    /** Valeur de reminderIndex quand aucun rappel n'est demandé. */
    public static final int NO_REMINDER = -1;
    /** Valeur de deadlineMillis quand aucune échéance n'est définie. */
    public static final long NO_DEADLINE = 0L;

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "titre")
    private String title;

    @ColumnInfo(name = "description")
    private String description;

    /** Room enregistre l'enum sous forme de texte (DEVOIR, PROJET, ...). */
    @ColumnInfo(name = "type")
    private TaskType type;

    @ColumnInfo(name = "date_heure")
    private long dateTimeMillis;

    @ColumnInfo(name = "echeance")
    private long deadlineMillis;

    @ColumnInfo(name = "rappel")
    private int reminderIndex;

    /** L'id est généré automatiquement par Room lors de l'insertion. */
    public Task(String title, String description, TaskType type,
                long dateTimeMillis, long deadlineMillis, int reminderIndex) {
        this.title = title;
        this.description = description;
        this.type = type;
        this.dateTimeMillis = dateTimeMillis;
        this.deadlineMillis = deadlineMillis;
        this.reminderIndex = reminderIndex;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TaskType getType() { return type; }
    public void setType(TaskType type) { this.type = type; }

    public long getDateTimeMillis() { return dateTimeMillis; }
    public void setDateTimeMillis(long dateTimeMillis) { this.dateTimeMillis = dateTimeMillis; }

    public long getDeadlineMillis() { return deadlineMillis; }
    public void setDeadlineMillis(long deadlineMillis) { this.deadlineMillis = deadlineMillis; }
    public boolean hasDeadline() { return deadlineMillis != NO_DEADLINE; }

    public int getReminderIndex() { return reminderIndex; }
    public void setReminderIndex(int reminderIndex) { this.reminderIndex = reminderIndex; }
    public boolean hasReminder() { return reminderIndex != NO_REMINDER; }

    /** Vrai si la tâche a lieu le jour donné (comparaison année / jour de l'année). */
    public boolean isOnDay(Calendar day) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dateTimeMillis);
        return c.get(Calendar.YEAR) == day.get(Calendar.YEAR)
                && c.get(Calendar.DAY_OF_YEAR) == day.get(Calendar.DAY_OF_YEAR);
    }

    /** Utilisé par ArrayAdapter si aucune vue personnalisée n'est fournie. */
    @Override
    public String toString() {
        return title;
    }
}
