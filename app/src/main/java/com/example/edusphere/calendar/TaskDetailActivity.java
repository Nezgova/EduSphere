/*
 * Projet : EduSphere
 * Fichier : TaskDetailActivity.java
 * Description : Affiche les détails d'une tâche sélectionnée dans le calendrier.
 *               Reçoit l'id et le titre par Intent (getIntExtra / getStringExtra)
 *               et permet de modifier ou supprimer la tâche (AlertDialog).
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.example.edusphere.navigation.BottomNav;

public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "com.example.edusphere.calendar.EXTRA_DETAIL_TASK_ID";
    public static final String EXTRA_TASK_TITLE = "com.example.edusphere.calendar.EXTRA_DETAIL_TASK_TITLE";

    private TaskRepository repository;
    private int taskId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repository = TaskRepository.getInstance(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_task_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detail_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Données reçues de l'écran Calendrier.
        taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        String titleFromIntent = getIntent().getStringExtra(EXTRA_TASK_TITLE);

        // Toolbar utilisée comme ActionBar, avec bouton retour.
        Toolbar toolbar = findViewById(R.id.detail_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        BottomNav.setup(this, BottomNav.Tab.CALENDAR);
        TextView titleView = findViewById(R.id.detail_title);
        titleView.setText(titleFromIntent);

        findViewById(R.id.detail_edit).setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskFormActivity.class);
            intent.putExtra(TaskFormActivity.EXTRA_TASK_ID, taskId);
            startActivity(intent);
        });
        findViewById(R.id.detail_delete).setOnClickListener(v -> confirmDelete());
    }

    /** Flèche retour de la Toolbar : ferme l'écran. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /** Rechargé à chaque retour, pour afficher les modifications faites dans le formulaire. */
    @Override
    protected void onResume() {
        super.onResume();
        Task task = repository.findById(taskId);
        if (task == null) {
            Toast.makeText(this, R.string.details_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        bind(task);
    }

    private void bind(Task task) {
        String[] types = getResources().getStringArray(R.array.task_types);
        String[] reminders = getResources().getStringArray(R.array.reminder_options);

        ((TextView) findViewById(R.id.detail_title)).setText(task.getTitle());
        ((TextView) findViewById(R.id.detail_type)).setText(types[task.getType().ordinal()]);
        ((TextView) findViewById(R.id.detail_date)).setText(DateFormats.dateTime(task.getDateTimeMillis()));
        ((TextView) findViewById(R.id.detail_deadline)).setText(task.hasDeadline()
                ? DateFormats.dateTime(task.getDeadlineMillis()) : getString(R.string.details_none));
        ((TextView) findViewById(R.id.detail_reminder)).setText(task.hasReminder()
                ? reminders[task.getReminderIndex()] : getString(R.string.details_no_reminder));
        ((TextView) findViewById(R.id.detail_description)).setText(
                TextUtils.isEmpty(task.getDescription())
                        ? getString(R.string.details_no_description) : task.getDescription());

        View bar = findViewById(R.id.detail_type_bar);
        bar.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, task.getType().colorRes)));
    }

    private void confirmDelete() {
        Task task = repository.findById(taskId);
        if (task == null) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.task_delete_title)
                .setMessage(getString(R.string.task_delete_message, task.getTitle()))
                .setIcon(R.drawable.ic_delete)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.task_action_delete, (d, w) -> {
                    repository.delete(taskId);
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }
}
