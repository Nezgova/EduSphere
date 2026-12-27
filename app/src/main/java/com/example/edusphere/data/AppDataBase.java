/*
 * Projet : EduSphere
 * Fichier : AppDataBase.java
 * Description : Base de données Room de l'application (fichier « edusphere.db »).
 *               Contient les tables des tâches du planning et des notes ; les
 *               autres modules ajoutent leur entité dans « entities » et leur DAO.
 * Responsable(s) :
 * - Mohamed Nezhari
 * - AIT OUCHN Soufiane (table des notes)
 */
package com.example.edusphere.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.edusphere.calendar.Task;
import com.example.edusphere.calendar.TaskDao;
import com.example.edusphere.notes.Note;
import com.example.edusphere.notes.NoteDao;

@Database(
        entities = {Task.class, Note.class},
        version = 2,
        exportSchema = false)
public abstract class AppDataBase extends RoomDatabase {

    private static AppDataBase instance;

    /** Room génère le code de cette méthode. */
    public abstract TaskDao taskDao();

    public abstract NoteDao noteDao();

    /** Une seule instance de la base pour toute l'application. */
    public static AppDataBase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDataBase.class,
                    "edusphere.db"
            ).allowMainThreadQueries()
                    // Si la version change, la base est recréée (les anciennes données sont effacées)
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }
}
