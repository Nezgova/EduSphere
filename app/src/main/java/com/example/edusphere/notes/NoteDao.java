/*
 * Projet : EduSphere
 * Fichier : NoteDao.java
 * Description : DAO Room : les opérations sur la table « note ».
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

    @Insert
    long ajouter(Note note);

    @Update
    int modifier(Note note);

    @Delete
    int supprimer(Note note);

    // Toutes les notes, la plus récente en premier
    @Query("SELECT * FROM note ORDER BY date_modification DESC")
    List<Note> consulter();

    // Exemple : texte = "%java%" trouve les notes qui contiennent « java »
    @Query("SELECT * FROM note WHERE titre LIKE :texte OR contenu LIKE :texte ORDER BY date_modification DESC")
    List<Note> rechercher(String texte);

    @Query("SELECT * FROM note WHERE id = :id")
    Note trouverParId(int id);

    @Query("SELECT COUNT(*) FROM note")
    int compter();
}
