/*
 * Projet : EduSphere
 * Fichier : AppDataBase.java
 * Description : Base de données Room de l'application (edusphere.db).
 *               Contient les tâches, les notes, les sessions Focus et les comptes.
 * Responsable(s) :
 * - Mohamed Nezhari
 * - AIT OUCHN Soufiane (table des notes)
 * - Nouhaila MARSI (table des sessions Focus)
 * - Er-raqui Abdelouafi (table des comptes)
 */
package com.example.edusphere.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.edusphere.auth.User;
import com.example.edusphere.auth.UserDao;
import com.example.edusphere.calendar.Task;
import com.example.edusphere.calendar.TaskDao;
import com.example.edusphere.notes.Note;
import com.example.edusphere.notes.NoteDao;
import com.example.edusphere.focus.FocusSession;
import com.example.edusphere.focus.FocusSessionDao;

@Database(
        entities = {Task.class, Note.class, FocusSession.class, User.class},
        version = 4,
        exportSchema = false)
public abstract class AppDataBase extends RoomDatabase {

    private static AppDataBase instance;

    /** Room génère le code de ces méthodes. */
    public abstract TaskDao taskDao();

    public abstract NoteDao noteDao();

    public abstract FocusSessionDao focusSessionDao();

    public abstract UserDao userDao();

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

    // Migration de la version 3 vers la version 4 : ajoute la table des comptes,
    // sans toucher aux tâches, aux notes ni aux sessions Focus.
    private static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "username TEXT NOT NULL, " +
                            "fullName TEXT NOT NULL, " +
                            "email TEXT NOT NULL, " +
                            "passwordHash TEXT NOT NULL, " +
                            "PRIMARY KEY(username))"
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
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }
}