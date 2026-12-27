/*
 * Projet : EduSphere
 * Fichier : TaskDao.java
 * Description : DAO Room des tâches du planning : requêtes d'ajout, de
 *               modification, de suppression et de consultation (table « tache »).
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {

    /** Ajoute une tâche et retourne l'id de la ligne insérée. */
    @Insert
    long ajouter(Task task);

    /** Modifie la tâche ayant le même id ; retourne le nombre de lignes modifiées. */
    @Update
    int modifier(Task task);

    /** Supprime la tâche ayant le même id ; retourne le nombre de lignes supprimées. */
    @Delete
    int supprimer(Task task);

    /** Toutes les tâches, triées par date. */
    @Query("SELECT * FROM tache ORDER BY date_heure")
    List<Task> consulter();

    @Query("SELECT * FROM tache WHERE id = :id")
    Task trouverParId(int id);

    /** Tâches entre deux instants (ex. : un jour, de minuit à minuit). */
    @Query("SELECT * FROM tache WHERE date_heure >= :debut AND date_heure < :fin ORDER BY date_heure")
    List<Task> consulterEntre(long debut, long fin);

    @Query("SELECT COUNT(*) FROM tache WHERE date_heure >= :debut AND date_heure < :fin")
    int compterEntre(long debut, long fin);

    @Query("SELECT COUNT(*) FROM tache")
    int compter();
}
