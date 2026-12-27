/*
 * Projet : EduSphere
 * Fichier : NoteDao.java
 * Description : DAO Room des notes : requêtes d'ajout, de modification,
 *               de suppression et de consultation (table « note »).
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface NoteDao {

    /** Ajoute une note et retourne l'id de la ligne insérée. */
    @Insert
    long ajouter(Note note);

    /** Modifie la note ayant le même id ; retourne le nombre de lignes modifiées. */
    @Update
    int modifier(Note note);

    /** Supprime la note ayant le même id ; retourne le nombre de lignes supprimées. */
    @Delete
    int supprimer(Note note);

    /** Toutes les notes, la plus récente en haut. */
    @Query("SELECT * FROM note ORDER BY date_modification DESC")
    List<Note> consulter();

    @Query("SELECT * FROM note WHERE id = :id")
    Note trouverParId(int id);

    @Query("SELECT COUNT(*) FROM note")
    int compter();
}
