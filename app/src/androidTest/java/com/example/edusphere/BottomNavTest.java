/*
 * Projet : EduSphere
 * Fichier : BottomNavTest.java
 * Description : Vérifie que la barre du bas est présente sur tous les écrans après la
 *               connexion, avec le bon onglet mis en valeur, et absente avant.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.edusphere.auth.LoginActivity;
import com.example.edusphere.auth.RegisterActivity;
import com.example.edusphere.auth.SessionManager;
import com.example.edusphere.calendar.CalendarActivity;
import com.example.edusphere.calendar.TaskDetailActivity;
import com.example.edusphere.calendar.TaskFormActivity;
import com.example.edusphere.calendar.TaskRepository;
import com.example.edusphere.dashboard.DashboardActivity;
import com.example.edusphere.data.AppDataBase;
import com.example.edusphere.focus.FocusActivity;
import com.example.edusphere.notes.NoteDao;
import com.example.edusphere.notes.NoteDemo;
import com.example.edusphere.notes.NoteDetailActivity;
import com.example.edusphere.notes.NoteFormActivity;
import com.example.edusphere.notes.NotesActivity;
import com.example.edusphere.profile.ChangePasswordActivity;
import com.example.edusphere.profile.ProfileActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class BottomNavTest {

    private static final int[] TABS = {R.id.navHome, R.id.navCalendar, R.id.navFocus, R.id.navNotes};

    private final Context context =
            InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test
    public void barre_visible_sur_les_ecrans_principaux() {
        check(intent(DashboardActivity.class).putExtra(DashboardActivity.EXTRA_USERNAME, "demo"), R.id.navHome);
        check(intent(CalendarActivity.class), R.id.navCalendar);
        check(intent(FocusActivity.class), R.id.navFocus);
        check(intent(NotesActivity.class), R.id.navNotes);
    }

    @Test
    public void barre_visible_sur_les_ecrans_secondaires() {
        int task = TaskRepository.getInstance(context).getAll().get(0).getId();
        NoteDao noteDao = AppDataBase.getInstance(context).noteDao();
        NoteDemo.ajouterSiVide(noteDao);
        int note = noteDao.consulter().get(0).id;
        check(intent(TaskFormActivity.class), R.id.navCalendar);
        check(intent(TaskDetailActivity.class).putExtra(TaskDetailActivity.EXTRA_TASK_ID, task), R.id.navCalendar);
        check(intent(NoteFormActivity.class), R.id.navNotes);
        check(intent(NoteDetailActivity.class).putExtra("id_note", note), R.id.navNotes);
        check(intent(ProfileActivity.class).putExtra(ProfileActivity.EXTRA_USERNAME, "demo"), 0);
        check(intent(ChangePasswordActivity.class).putExtra(ChangePasswordActivity.EXTRA_USERNAME, "demo"), 0);
    }

    @Test
    public void barre_absente_avant_la_connexion() {
        new SessionManager(context).clear();
        for (Class<? extends Activity> screen : new Class[]{LoginActivity.class, RegisterActivity.class}) {
            try (ActivityScenario<Activity> scenario = ActivityScenario.launch(intent(screen))) {
                scenario.onActivity(a -> assertNull(a.findViewById(R.id.bottom_nav)));
            }
        }
    }

    private Intent intent(Class<? extends Activity> screen) {
        return new Intent(context, screen);
    }

    /** selected : identifiant de l'onglet mis en valeur, 0 si aucun. */
    private void check(Intent intent, int selected) {
        String name = intent.getComponent().getShortClassName();
        try (ActivityScenario<Activity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(a -> {
                View bar = a.findViewById(R.id.bottom_nav);
                assertNotNull(name, bar);
                assertEquals(name, View.VISIBLE, bar.getVisibility());
                for (int tab : TABS) {
                    View item = a.findViewById(tab);
                    assertTrue(name, item.hasOnClickListeners());
                    assertEquals(name, tab == selected, item.isSelected());
                }
            });
        }
    }
}
