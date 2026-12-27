/*
 * Projet : EduSphere
 * Fichier : AppDataBase.java
 * Description : Base de données Room de l'application (fichier « edusphere.db »).
 *               Contient pour l'instant la table des tâches du planning ; les
 *               autres modules ajoutent leur entité dans « entities » et leur DAO.
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.edusphere.calendar.Task;
import com.example.edusphere.calendar.TaskDao;

@Database(
        entities = {Task.class},
        version = 1,
        exportSchema = false)
public abstract class AppDataBase extends RoomDatabase {

    private static AppDataBase instance;

    /** Room génère le code de cette méthode. */
    public abstract TaskDao taskDao();

    /** Une seule instance de la base pour toute l'application. */
    public static AppDataBase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDataBase.class,
                    "edusphere.db"
            ).allowMainThreadQueries().build();
        }
        return instance;
    }
}
