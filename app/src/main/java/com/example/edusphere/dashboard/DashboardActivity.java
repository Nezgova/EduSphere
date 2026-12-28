/*
 * Projet : EduSphere
 * Fichier : DashboardActivity.java
 * Description : Tableau de bord (vue d'ensemble). Reçoit le nom d'utilisateur de
 *               l'écran de connexion, affiche les compteurs et la prochaine
 *               échéance du module Calendrier, l'accès rapide aux modules, et un
 *               Options Menu (profil, déconnexion avec boîte de confirmation).
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.dashboard;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.core.view.MenuItemCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.BaseActivity;
import com.example.edusphere.R;
import com.example.edusphere.navigation.BottomNav;
import com.example.edusphere.auth.LoginActivity;
import com.example.edusphere.auth.SessionManager;
import com.example.edusphere.auth.User;
import com.example.edusphere.auth.UserRepository;
import com.example.edusphere.calendar.CalendarActivity;
import com.example.edusphere.calendar.DateFormats;
import com.example.edusphere.calendar.Task;
import com.example.edusphere.calendar.TaskDetailActivity;
import com.example.edusphere.calendar.TaskRepository;
import com.example.edusphere.calendar.TaskType;
import com.example.edusphere.data.AppDataBase;
import com.example.edusphere.notes.NoteDao;
import com.example.edusphere.notes.NoteDemo;
import com.example.edusphere.profile.ProfileActivity;
import com.example.edusphere.profile.ProfilePhotoStore;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class DashboardActivity extends BaseActivity {

    /** Clé de la donnée transmise par LoginActivity (nom d'utilisateur connecté). */
    public static final String EXTRA_USERNAME = "com.example.edusphere.dashboard.EXTRA_USERNAME";

    private String username;
    private TextView countTasks;
    private TextView countExams;
    private TextView countNotes;
    private TextView nextTitle;
    private TextView nextDate;

    /** Tâche affichée dans la carte « Prochaine échéance » (null s'il n'y en a pas). */
    private Task nextTask;

    /** Photo de profil affichée dans la Toolbar (null : icône par défaut). */
    private Bitmap profilePhoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboard_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Donnée reçue de la Connexion : getIntent() + getStringExtra().
        username = getIntent().getStringExtra(EXTRA_USERNAME);
        if (username == null) {
            // Sécurité : écran ouvert sans utilisateur connecté.
            goToLogin();
            return;
        }

        // La Toolbar devient l'ActionBar de l'activité : elle affichera l'Options Menu.
        MaterialToolbar toolbar = findViewById(R.id.dashboard_toolbar);
        setSupportActionBar(toolbar);
        BottomNav.setup(this, BottomNav.Tab.HOME);

        countTasks = findViewById(R.id.dashboard_count_tasks);
        countExams = findViewById(R.id.dashboard_count_exams);
        countNotes = findViewById(R.id.dashboard_count_notes);
        nextTitle = findViewById(R.id.dashboard_next_title);
        nextDate = findViewById(R.id.dashboard_next_date);

        findViewById(R.id.dashboard_next_card).setOnClickListener(v -> openNextTask());

        // Accès rapide : un Intent explicite par module.
        findViewById(R.id.dashboard_tile_calendar).setOnClickListener(v -> openCalendar());
        findViewById(R.id.dashboard_tile_profile).setOnClickListener(v -> openProfile());
        // Mode Focus (module de Nouhaila MARSI).
        findViewById(R.id.dashboard_tile_focus).setOnClickListener(v ->
                BottomNav.open(this, BottomNav.Tab.FOCUS));
        // Notes (module de AIT OUCHN Soufiane).
        findViewById(R.id.dashboard_tile_notes).setOnClickListener(v ->
                BottomNav.open(this, BottomNav.Tab.NOTES));

        // « Retour » sur l'accueil quitte l'application sans détruire l'écran : les autres
        // onglets restent ouverts (une session Focus continue).
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                moveTaskToBack(true);
            }
        });
    }

    /**
     * Appelée à chaque retour au premier plan (après le Calendrier ou le Profil),
     * pas seulement à la création : les compteurs et le nom restent à jour.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (username == null) {
            return;
        }
        User user = UserRepository.getInstance(this).findByUsername(username);
        if (user == null) {
            // Le compte a été supprimé depuis le Profil.
            goToLogin();
            return;
        }
        // setTitle() de l'activité met à jour le titre de la Toolbar (devenue ActionBar).
        setTitle(getString(R.string.dashboard_greeting, user.getDisplayName()));
        refreshCounters();
        refreshNextDeadline();
        loadProfilePhoto();
    }

    /** Relue à chaque retour : la photo a pu être changée dans le Profil. */
    private void loadProfilePhoto() {
        ProfilePhotoStore.load(this, username, photo -> {
            if (!isDestroyed()) {
                profilePhoto = photo;
                invalidateOptionsMenu(); // redemande à Android d'appeler onCreateOptionsMenu()
            }
        });
    }

    /** Compteurs calculés à partir des données du module Calendrier (TaskRepository). */
    private void refreshCounters() {
        List<Task> tasks = TaskRepository.getInstance(this).getAll();
        int exams = 0;
        for (Task task : tasks) {
            if (task.getType() == TaskType.EXAMEN) {
                exams++;
            }
        }
        countTasks.setText(String.valueOf(tasks.size()));
        countExams.setText(String.valueOf(exams));
        // Nombre de notes du module Notes (table « note »).
        NoteDao noteDao = AppDataBase.getInstance(this).noteDao();
        NoteDemo.ajouterSiVide(noteDao);
        countNotes.setText(String.valueOf(noteDao.compter()));
    }

    private void refreshNextDeadline() {
        List<Task> upcoming = TaskRepository.getInstance(this).getUpcoming(1);
        if (upcoming.isEmpty()) {
            nextTask = null;
            nextTitle.setText(R.string.dashboard_no_deadline);
            nextDate.setText(R.string.dashboard_no_deadline_hint);
            return;
        }
        nextTask = upcoming.get(0);
        // Même référence de date que getUpcoming() : l'échéance si elle existe, sinon la date de la tâche.
        long when = nextTask.hasDeadline() ? nextTask.getDeadlineMillis() : nextTask.getDateTimeMillis();
        nextTitle.setText(nextTask.getTitle());
        nextDate.setText(DateFormats.dateTime(when));
    }

    // ------------------------------------------------------------------ navigation

    private void openNextTask() {
        if (nextTask == null) {
            openCalendar(); // aucune tâche : on propose d'en ajouter une
            return;
        }
        Intent intent = new Intent(this, TaskDetailActivity.class);
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, nextTask.getId());
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_TITLE, nextTask.getTitle());
        startActivity(intent);
    }

    private void openCalendar() {
        Intent intent = new Intent(this, CalendarActivity.class);
        intent.putExtra(CalendarActivity.EXTRA_SOURCE, getString(R.string.dashboard_opened_from));
        intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // réutilise le Calendrier déjà ouvert
        startActivity(intent);
    }

    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra(ProfileActivity.EXTRA_USERNAME, username);
        intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
    }

    // ---------------------------------------------------------------- Options Menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        if (profilePhoto != null) {
            showPhotoIcon(menu.findItem(R.id.action_profile));
        }
        return true;
    }

    /** Remplace l'icône du profil par la photo, réduite à 32 dp et découpée en cercle. */
    private void showPhotoIcon(MenuItem item) {
        int size = Math.round(32 * getResources().getDisplayMetrics().density);
        Bitmap small = Bitmap.createScaledBitmap(profilePhoto, size, size, true);
        RoundedBitmapDrawable round = RoundedBitmapDrawableFactory.create(getResources(), small);
        round.setCircular(true);
        MenuItemCompat.setIconTintList(item, null); // sans la teinte violette de l'icône
        item.setIcon(round);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_profile) {
            openProfile();
            return true;
        }
        if (id == R.id.action_logout) {
            confirmLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Boîte de dialogue de confirmation avant la déconnexion. */
    private void confirmLogout() {
        showSafeDialog(new AlertDialog.Builder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.logout_confirm, (dialog, which) -> {
                    // Oublie l'utilisateur, sinon la Connexion rouvrirait le Tableau de bord.
                    new SessionManager(this).clear();
                    goToLogin();
                })
                .setNegativeButton(R.string.dialog_cancel, (dialog, which) -> dialog.dismiss()));
    }

    /**
     * Retour à la Connexion. Les flags NEW_TASK + CLEAR_TASK (hors programme du cours)
     * vident la pile d'activités : « Retour » ne peut plus revenir au Tableau de bord.
     */
    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
