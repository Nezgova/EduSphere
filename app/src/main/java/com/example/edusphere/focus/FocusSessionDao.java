/*
 * Projet : EduSphere
 * Fichier : FocusSessionDao.java
 * Description : Accès aux sessions Focus dans Room
 * Responsable : Nouhaila MARSI
 */
package com.example.edusphere.focus;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FocusSessionDao {

    @Insert
    void insert(FocusSession session);

    @Query("SELECT * FROM focus_sessions ORDER BY completedAtMillis DESC")
    List<FocusSession> getAllSessions();

    @Query("SELECT * FROM focus_sessions " +
            "WHERE completedAtMillis >= :start " +
            "AND completedAtMillis < :end " +
            "ORDER BY completedAtMillis DESC")
    List<FocusSession> getSessionsOfDay(long start, long end);
}