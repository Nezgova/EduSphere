/*
 * Projet : EduSphere
 * Fichier : TaskFormActivity.java
 * Description : Formulaire d'ajout et de modification d'une tâche du planning.
 *               Saisie manuelle ou « Voix (IA) » simulée qui préremplit les
 *               champs à vérifier. Utilise DatePickerDialog / TimePickerDialog,
 *               Spinner (type, rappel), CheckBox et AlertDialog.
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.example.edusphere.navigation.BottomNav;
import com.google.android.material.button.MaterialButton;

import java.util.Calendar;

public class TaskFormActivity extends AppCompatActivity {

    /** Id de la tâche à modifier (absent = nouvelle tâche). */
    public static final String EXTRA_TASK_ID = "com.example.edusphere.calendar.EXTRA_TASK_ID";
    /** Jour présélectionné dans le calendrier (millisecondes). */
    public static final String EXTRA_DATE_MILLIS = "com.example.edusphere.calendar.EXTRA_DATE_MILLIS";

    private static final String STATE_DATE = "state_date";
    private static final String STATE_DEADLINE = "state_deadline";
    private static final long FAKE_LISTENING_MS = 1600L;

    private TaskRepository repository;
    private final Handler handler = new Handler(Looper.getMainLooper());

    /** Tâche en cours de modification, ou null pour un ajout. */
    private Task editingTask;

    /** Date + heure de la tâche. */
    private final Calendar dateTime = Calendar.getInstance();
    /** Échéance (utilisée seulement si la case est cochée). */
    private final Calendar deadline = Calendar.getInstance();

    private EditText titleInput;
    private EditText descriptionInput;
    private Spinner typeSpinner;
    private TextView dateField;
    private TextView timeField;
    private CheckBox deadlineCheck;
    private TextView deadlineField;
    private CheckBox reminderCheck;
    private Spinner reminderSpinner;

    private View voicePanel;
    private ProgressBar voiceProgress;
    private TextView voiceHint;
    private TextView voiceTranscriptLabel;
    private TextView voiceTranscript;

    /** Valeurs initiales pour savoir si l'utilisateur a modifié quelque chose. */
    private String initialTitle = "";
    private String initialDescription = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repository = TaskRepository.getInstance(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_task_form);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.form_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Toolbar utilisée comme ActionBar, avec bouton retour.
        Toolbar toolbar = findViewById(R.id.form_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        BottomNav.setup(this, BottomNav.Tab.CALENDAR, this::confirmLeave);

        bindViews();
        setupSpinners();
        loadInitialValues(savedInstanceState);
        setupListeners();
        updateDateFields();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // EditText, Spinner et CheckBox se restaurent seuls ; on garde les dates.
        outState.putLong(STATE_DATE, dateTime.getTimeInMillis());
        outState.putLong(STATE_DEADLINE, deadline.getTimeInMillis());
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    // ------------------------------------------------------------ initialisation

    private void bindViews() {
        titleInput = findViewById(R.id.form_title);
        descriptionInput = findViewById(R.id.form_description);
        typeSpinner = findViewById(R.id.form_type);
        dateField = findViewById(R.id.form_date);
        timeField = findViewById(R.id.form_time);
        deadlineCheck = findViewById(R.id.form_deadline_check);
        deadlineField = findViewById(R.id.form_deadline);
        reminderCheck = findViewById(R.id.form_reminder_check);
        reminderSpinner = findViewById(R.id.form_reminder);
        voicePanel = findViewById(R.id.form_voice_panel);
        voiceProgress = findViewById(R.id.form_voice_progress);
        voiceHint = findViewById(R.id.form_voice_hint);
        voiceTranscriptLabel = findViewById(R.id.form_voice_transcript_label);
        voiceTranscript = findViewById(R.id.form_voice_transcript);
    }

    /** Spinners alimentés par ArrayAdapter à partir de strings.xml. */
    private void setupSpinners() {
        ArrayAdapter<CharSequence> types = ArrayAdapter.createFromResource(this,
                R.array.task_types, android.R.layout.simple_spinner_item);
        types.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(types);

        ArrayAdapter<CharSequence> reminders = ArrayAdapter.createFromResource(this,
                R.array.reminder_options, android.R.layout.simple_spinner_item);
        reminders.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reminderSpinner.setAdapter(reminders);
        reminderSpinner.setSelection(1); // 30 minutes avant par défaut
    }

    private void loadInitialValues(Bundle savedInstanceState) {
        MaterialButton submit = findViewById(R.id.form_submit);

        int taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        editingTask = taskId == -1 ? null : repository.findById(taskId);

        if (editingTask != null) {
            // Mode modification : on remplit le formulaire avec la tâche existante.
            getSupportActionBar().setTitle(R.string.form_title_edit);
            submit.setText(R.string.form_save);
            if (savedInstanceState == null) {
                titleInput.setText(editingTask.getTitle());
                descriptionInput.setText(editingTask.getDescription());
                typeSpinner.setSelection(editingTask.getType().ordinal());
                dateTime.setTimeInMillis(editingTask.getDateTimeMillis());
                if (editingTask.hasDeadline()) {
                    deadlineCheck.setChecked(true);
                    deadline.setTimeInMillis(editingTask.getDeadlineMillis());
                } else {
                    deadline.setTimeInMillis(defaultDeadline(dateTime));
                }
                if (editingTask.hasReminder()) {
                    reminderCheck.setChecked(true);
                    reminderSpinner.setSelection(editingTask.getReminderIndex());
                }
            }
            initialTitle = editingTask.getTitle();
            initialDescription = editingTask.getDescription();
        } else if (savedInstanceState == null) {
            // Mode ajout : jour choisi dans le calendrier, à la prochaine heure pleine.
            long day = getIntent().getLongExtra(EXTRA_DATE_MILLIS, System.currentTimeMillis());
            Calendar now = Calendar.getInstance();
            dateTime.setTimeInMillis(day);
            dateTime.set(Calendar.HOUR_OF_DAY, Math.min(now.get(Calendar.HOUR_OF_DAY) + 1, 23));
            dateTime.set(Calendar.MINUTE, 0);
            deadline.setTimeInMillis(defaultDeadline(dateTime));
        }

        if (savedInstanceState != null) {
            dateTime.setTimeInMillis(savedInstanceState.getLong(STATE_DATE));
            deadline.setTimeInMillis(savedInstanceState.getLong(STATE_DEADLINE));
        }
        deadlineField.setEnabled(deadlineCheck.isChecked());
        reminderSpinner.setEnabled(reminderCheck.isChecked());
        // Après rotation : réafficher le panneau vocal si le mode Voix était choisi.
        RadioGroup modeGroup = findViewById(R.id.form_mode_group);
        voicePanel.setVisibility(modeGroup.getCheckedRadioButtonId() == R.id.form_mode_voice
                ? View.VISIBLE : View.GONE);
    }

    private void setupListeners() {
        // Bouton Retour du téléphone : même confirmation que la flèche et « Annuler ».
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmLeave(TaskFormActivity.this::finish);
            }
        });
        findViewById(R.id.form_cancel).setOnClickListener(v -> confirmLeave(this::finish));
        findViewById(R.id.form_submit).setOnClickListener(v -> save());

        RadioGroup modeGroup = findViewById(R.id.form_mode_group);
        modeGroup.setOnCheckedChangeListener((group, checkedId) ->
                voicePanel.setVisibility(checkedId == R.id.form_mode_voice ? View.VISIBLE : View.GONE));

        ImageButton mic = findViewById(R.id.form_mic_button);
        mic.setOnClickListener(v -> simulateVoiceInput());

        dateField.setOnClickListener(v -> pickDate());
        timeField.setOnClickListener(v -> pickTime());
        deadlineField.setOnClickListener(v -> pickDeadline());

        deadlineCheck.setOnCheckedChangeListener((b, checked) -> {
            deadlineField.setEnabled(checked);
            updateDateFields();
        });
        reminderCheck.setOnCheckedChangeListener((b, checked) -> reminderSpinner.setEnabled(checked));
    }

    // ------------------------------------------------------------ dates

    private void pickDate() {
        new DatePickerDialog(this, (picker, year, month, day) -> {
            dateTime.set(year, month, day);
            updateDateFields();
        }, dateTime.get(Calendar.YEAR), dateTime.get(Calendar.MONTH),
                dateTime.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void pickTime() {
        new TimePickerDialog(this, (picker, hour, minute) -> {
            dateTime.set(Calendar.HOUR_OF_DAY, hour);
            dateTime.set(Calendar.MINUTE, minute);
            updateDateFields();
        }, dateTime.get(Calendar.HOUR_OF_DAY), dateTime.get(Calendar.MINUTE), true).show();
    }

    /** Échéance : d'abord la date, puis l'heure. */
    private void pickDeadline() {
        new DatePickerDialog(this, (picker, year, month, day) -> {
            deadline.set(year, month, day);
            new TimePickerDialog(this, (tp, hour, minute) -> {
                deadline.set(Calendar.HOUR_OF_DAY, hour);
                deadline.set(Calendar.MINUTE, minute);
                updateDateFields();
            }, deadline.get(Calendar.HOUR_OF_DAY), deadline.get(Calendar.MINUTE), true).show();
        }, deadline.get(Calendar.YEAR), deadline.get(Calendar.MONTH),
                deadline.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateFields() {
        dateField.setText(DateFormats.shortDate(dateTime.getTimeInMillis()));
        timeField.setText(DateFormats.time(dateTime.getTimeInMillis()));
        deadlineField.setText(DateFormats.dateTime(deadline.getTimeInMillis()));
        deadlineField.setAlpha(deadlineCheck.isChecked() ? 1f : 0.5f);
    }

    /** Échéance proposée par défaut : le jour de la tâche à 23:59. */
    private static long defaultDeadline(Calendar from) {
        Calendar c = (Calendar) from.clone();
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        return c.getTimeInMillis();
    }

    // ------------------------------------------------------------ voix / IA (simulée)

    /**
     * Simulation du mode « Ajouter avec l'IA » : affiche une écoute, une
     * transcription, puis préremplit les champs que l'utilisateur doit vérifier.
     * L'intégration réelle (SpeechRecognizer + Gemini) viendra plus tard.
     */
    private void simulateVoiceInput() {
        voiceHint.setText(R.string.voice_listening);
        voiceProgress.setVisibility(View.VISIBLE);
        voiceTranscriptLabel.setVisibility(View.GONE);
        voiceTranscript.setVisibility(View.GONE);

        handler.postDelayed(() -> {
            voiceProgress.setVisibility(View.GONE);
            voiceHint.setText(R.string.voice_hint);
            voiceTranscriptLabel.setVisibility(View.VISIBLE);
            voiceTranscript.setVisibility(View.VISIBLE);
            voiceTranscript.setText(R.string.voice_sample_transcript);

            // Champs « compris » par l'IA à partir de la phrase dictée.
            Calendar tomorrow = Calendar.getInstance();
            tomorrow.add(Calendar.DAY_OF_MONTH, 1);
            tomorrow.set(Calendar.HOUR_OF_DAY, 12);
            tomorrow.set(Calendar.MINUTE, 0);

            titleInput.setText(R.string.voice_sample_title);
            typeSpinner.setSelection(TaskType.DEVOIR.ordinal());
            descriptionInput.setText(R.string.voice_sample_description);
            dateTime.setTimeInMillis(tomorrow.getTimeInMillis());
            deadline.setTimeInMillis(defaultDeadline(tomorrow));
            deadlineCheck.setChecked(true);
            updateDateFields();

            Toast.makeText(this, R.string.voice_prefilled, Toast.LENGTH_LONG).show();
        }, FAKE_LISTENING_MS);
    }

    // ------------------------------------------------------------ enregistrement

    private void save() {
        String title = titleInput.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            titleInput.setError(getString(R.string.form_error_title));
            titleInput.requestFocus();
            return;
        }
        String description = descriptionInput.getText().toString().trim();
        TaskType type = TaskType.fromPosition(typeSpinner.getSelectedItemPosition());
        long when = dateTime.getTimeInMillis();
        long due = deadlineCheck.isChecked() ? deadline.getTimeInMillis() : Task.NO_DEADLINE;
        int reminder = reminderCheck.isChecked()
                ? reminderSpinner.getSelectedItemPosition() : Task.NO_REMINDER;

        String message;
        if (editingTask == null) {
            repository.add(title, description, type, when, due, reminder);
            message = getString(R.string.form_added);
        } else {
            editingTask.setTitle(title);
            editingTask.setDescription(description);
            editingTask.setType(type);
            editingTask.setDateTimeMillis(when);
            editingTask.setDeadlineMillis(due);
            editingTask.setReminderIndex(reminder);
            // Enregistre les modifications dans la base (@Update).
            repository.update(editingTask);
            message = getString(R.string.form_updated);
        }
        if (reminder != Task.NO_REMINDER) {
            String label = getResources().getStringArray(R.array.reminder_options)[reminder];
            message += "\n" + getString(R.string.form_reminder_set, label.toLowerCase());
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        // Le calendrier se rafraîchit dans son onResume().
        finish();
    }

    /** Flèche retour de la Toolbar : confirmation avant de quitter. */
    @Override
    public boolean onSupportNavigateUp() {
        confirmLeave(this::finish);
        return true;
    }

    /** AlertDialog de confirmation avant de quitter si des données ont été saisies. */
    private void confirmLeave(Runnable leave) {
        boolean changed = !titleInput.getText().toString().trim().equals(initialTitle)
                || !descriptionInput.getText().toString().trim().equals(initialDescription);
        if (!changed) {
            leave.run();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.form_discard_title)
                .setMessage(R.string.form_discard_message)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.form_discard_yes, (d, w) -> leave.run())
                .show();
    }
}
