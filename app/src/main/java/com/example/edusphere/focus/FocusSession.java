/*
 * Projet : EduSphere
 * Fichier : FocusSession.java
 * Description : Entité Room des sessions Focus terminées
 * Responsable : Nouhaila MARSI
 */
package com.example.edusphere.focus;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "focus_sessions")
public class FocusSession {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public int durationMinutes;

    public long completedAtMillis;

    public FocusSession(int durationMinutes, long completedAtMillis) {
        this.durationMinutes = durationMinutes;
        this.completedAtMillis = completedAtMillis;
    }
}
