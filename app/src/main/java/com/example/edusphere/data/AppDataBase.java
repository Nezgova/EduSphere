/*
 * Projet : EduSphere
 * Fichier : AppDataBase.java
 * Description : Base de données Room de l'application (edusphere.db).
 *               Contient les tâches, les notes et les sessions Focus.
 * Responsable(s) :
 * - Mohamed Nezhari
 * - AIT OUCHN Soufiane (table des notes)
 * - Nouhaila MARSI (table des sessions Focus)
 */
package com.example.edusphere.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.edusphere.calendar.Task;
import com.example.edusphere.calendar.TaskDao;
import com.example.edusphere.notes.Note;
import com.example.edusphere.notes.NoteDao;
import com.example.edusphere.focus.FocusSession;
import com.example.edusphere.focus.FocusSessionDao;

@Database(
        entities = {Task.class, Note.class, FocusSession.class},
        version = 3,
        exportSchema = false)
public abstract class AppDataBase extends RoomDatabase {

    private static AppDataBase instance;

    /** Room génère le code de ces méthodes. */
    public abstract TaskDao taskDao();

    public abstract NoteDao noteDao();

    public abstract FocusSessionDao focusSessionDao();

    // Migration de la version 2 vers la version 3
    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS focus_sessions (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "durationMinutes INTEGER NOT NULL, " +
                            "completedAtMillis INTEGER NOT NULL)"
            );
        }
    };

    /** Une seule instance de la base pour toute l'application. */
    public static synchronized AppDataBase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDataBase.class,
                            "edusphere.db"
                    ).allowMainThreadQueries()
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }
}