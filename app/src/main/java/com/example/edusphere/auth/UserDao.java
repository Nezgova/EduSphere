/*
 * Projet : EduSphere
 * Fichier : UserDao.java
 * Description : DAO Room des comptes utilisateurs : requêtes d'ajout, de
 *               modification, de suppression et de consultation (table « users »).
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface UserDao {

    @Insert
    void ajouter(User user);

    /** Modifie le compte ayant le même nom d'utilisateur ; retourne le nombre de lignes modifiées. */
    @Update
    int modifier(User user);

    /** Supprime le compte ayant le même nom d'utilisateur ; retourne le nombre de lignes supprimées. */
    @Delete
    int supprimer(User user);

    @Query("SELECT * FROM users")
    List<User> consulter();

    @Query("SELECT COUNT(*) FROM users")
    int compter();
}
