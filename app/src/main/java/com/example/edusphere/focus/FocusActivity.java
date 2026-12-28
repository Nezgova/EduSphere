/*
 * Projet      : EduSphere
 * Fichier     : FocusActivity.java
 * Description : Mode Focus - minuteur de concentration
 *               et historique des sessions avec Room
 * Responsable(s) :
 *  - Nouhaila MARSI
 *  - Er-raqui Abdelouafi (session conservée après une rotation)
 */
package com.example.edusphere.focus;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.example.edusphere.R;
import com.example.edusphere.calendar.CalendarActivity;
import com.example.edusphere.notes.NotesActivity;
import com.example.edusphere.data.AppDataBase;

import java.util.Locale;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FocusActivity extends AppCompatActivity {

    private static final int STEP_MINUTES = 5;
    private static final int MIN_MINUTES = 5;
    private static final int MAX_MINUTES = 120;

    // Clés de l'état sauvegardé avant une rotation (Er-raqui Abdelouafi)
    private static final String STATE_DURATION = "focus_duration";
    private static final String STATE_IN_SESSION = "focus_in_session";
    private static final String STATE_RUNNING = "focus_running";
    private static final String STATE_TIME_LEFT = "focus_time_left";
    private static final String STATE_SAVED_AT = "focus_saved_at";

    private int durationMinutes = 25;
    private long totalMillis;
    private long timeLeftMillis;
    private boolean isRunning = false;
    private int sessionsToday = 0;
    private int minutesToday = 0;

    private CountDownTimer timer;

    // Base de données Room
    private FocusSessionDao focusSessionDao;

    private static final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    // Écran config
    private LinearLayout layoutConfig;
    private TextView tvDuration;
    private ImageButton btnMinus, btnPlus;
    private TextView chip25, chip45, chip60;
    private Button btnStart;

    // Écran session
    private LinearLayout layoutSession;
    private TextView tvTimer, tvStatus, tvSessionInfo;
    private ProgressBar progressCircle;
    private ImageButton btnPauseResume, btnStop;

    // Barre de navigation
    private View navHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus);

        // Initialisation de Room
        focusSessionDao = AppDataBase
                .getInstance(getApplicationContext())
                .focusSessionDao();

        if (savedInstanceState != null) {
            durationMinutes = savedInstanceState.getInt(STATE_DURATION, durationMinutes);
        }

        bindViews();
        updateDurationText();
        updateSessionInfo();
        setupListeners();
        showConfig();

        if (savedInstanceState != null
                && savedInstanceState.getBoolean(STATE_IN_SESSION)) {
            restoreSession(savedInstanceState);
        }
    }

    /**
     * Sauvegarde de la session avant que l'écran soit détruit (rotation, ou
     * application arrêtée par Android en arrière-plan).
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putInt(STATE_DURATION, durationMinutes);
        outState.putBoolean(STATE_IN_SESSION,
                layoutSession.getVisibility() == View.VISIBLE);
        outState.putBoolean(STATE_RUNNING, isRunning);
        outState.putLong(STATE_TIME_LEFT, timeLeftMillis);
        // elapsedRealtime() : horloge qui ne change pas si l'utilisateur modifie l'heure
        outState.putLong(STATE_SAVED_AT, SystemClock.elapsedRealtime());
    }

    /** Reprend la session (en cours ou en pause) là où elle en était. */
    private void restoreSession(Bundle state) {
        totalMillis = durationMinutes * 60L * 1000L;
        timeLeftMillis = state.getLong(STATE_TIME_LEFT);

        boolean wasRunning = state.getBoolean(STATE_RUNNING);
        if (wasRunning) {
            // Le temps a continué de passer pendant que l'écran était détruit.
            // Minimum 1 ms : si la session est finie, onFinish() l'enregistre aussitôt.
            long elapsed = SystemClock.elapsedRealtime() - state.getLong(STATE_SAVED_AT);
            timeLeftMillis = Math.max(1, timeLeftMillis - elapsed);
        }

        progressCircle.setMax(1000);
        progressCircle.setProgress((int) (timeLeftMillis * 1000 / totalMillis));
        updateTimerText();
        showSession();

        if (wasRunning) {
            resumeTimer();
        } else {
            pauseTimer();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSessionInfo();
    }

    private void bindViews() {
        layoutConfig = findViewById(R.id.layoutConfig);
        tvDuration = findViewById(R.id.tvDuration);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        chip25 = findViewById(R.id.chip25);
        chip45 = findViewById(R.id.chip45);
        chip60 = findViewById(R.id.chip60);
        btnStart = findViewById(R.id.btnStart);

        layoutSession = findViewById(R.id.layoutSession);
        tvTimer = findViewById(R.id.tvTimer);
        tvStatus = findViewById(R.id.tvStatus);
        tvSessionInfo = findViewById(R.id.tvSessionInfo);
        progressCircle = findViewById(R.id.progressCircle);
        btnPauseResume = findViewById(R.id.btnPauseResume);
        btnStop = findViewById(R.id.btnStop);

        navHome = findViewById(R.id.navHome);
    }

    private void setupListeners() {
        btnMinus.setOnClickListener(v -> {
            if (durationMinutes > MIN_MINUTES) {
                durationMinutes -= STEP_MINUTES;
                updateDurationText();
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (durationMinutes < MAX_MINUTES) {
                durationMinutes += STEP_MINUTES;
                updateDurationText();
            }
        });

        chip25.setOnClickListener(v -> setDuration(25));
        chip45.setOnClickListener(v -> setDuration(45));
        chip60.setOnClickListener(v -> setDuration(60));

        btnStart.setOnClickListener(v -> startSession());

        btnPauseResume.setOnClickListener(v -> {
            if (isRunning) {
                pauseTimer();
            } else {
                resumeTimer();
            }
        });

        // Confirmation avant l'arrêt de la session
        btnStop.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.focus_stop_title)
                        .setMessage(R.string.focus_stop_message)
                        .setPositiveButton(R.string.oui,
                                (dialog, which) -> stopSession())
                        .setNegativeButton(R.string.non, null)
                        .show()
        );

        // Retour à l'accueil
        navHome.setOnClickListener(v -> finish());

        // Intégration (Er-raqui Abdelouafi)
        findViewById(R.id.navCalendar).setOnClickListener(v ->
                startActivity(new Intent(this, CalendarActivity.class)));

        findViewById(R.id.navNotes).setOnClickListener(v ->
                startActivity(new Intent(this, NotesActivity.class)));
    }

    private void setDuration(int minutes) {
        durationMinutes = minutes;
        updateDurationText();
    }

    private void updateDurationText() {
        tvDuration.setText(String.format(
                Locale.getDefault(),
                "%02d : 00",
                durationMinutes
        ));

        updateChips();
    }

    private void updateChips() {
        chip25.setBackgroundResource(durationMinutes == 25
                ? R.drawable.bg_segment_selected
                : R.drawable.bg_segment_option);

        chip45.setBackgroundResource(durationMinutes == 45
                ? R.drawable.bg_segment_selected
                : R.drawable.bg_segment_option);

        chip60.setBackgroundResource(durationMinutes == 60
                ? R.drawable.bg_segment_selected
                : R.drawable.bg_segment_option);
    }

    private void showConfig() {
        layoutConfig.setVisibility(View.VISIBLE);
        layoutSession.setVisibility(View.GONE);
    }

    private void showSession() {
        layoutConfig.setVisibility(View.GONE);
        layoutSession.setVisibility(View.VISIBLE);
    }

    private void startSession() {
        totalMillis = durationMinutes * 60L * 1000L;
        timeLeftMillis = totalMillis;

        progressCircle.setMax(1000);
        progressCircle.setProgress(1000);

        showSession();

        tvStatus.setText(R.string.focus_running);

        updateTimerText();
        startTimer();
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLeftMillis, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;

                updateTimerText();

                int progress = (int)
                        (millisUntilFinished * 1000 / totalMillis);

                progressCircle.setProgress(progress);
            }

            @Override
            public void onFinish() {
                timeLeftMillis = 0;
                isRunning = false;

                updateTimerText();
                progressCircle.setProgress(0);

                // Enregistrement de la session terminée dans Room
                saveCompletedSession();

                Toast.makeText(
                        FocusActivity.this,
                        R.string.focus_done,
                        Toast.LENGTH_LONG
                ).show();

                showConfig();
            }
        }.start();

        isRunning = true;
        btnPauseResume.setImageResource(R.drawable.ic_pause);
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();

        isRunning = false;

        tvStatus.setText(R.string.focus_paused);

        btnPauseResume.setImageResource(R.drawable.ic_play);
    }

    private void resumeTimer() {
        tvStatus.setText(R.string.focus_running);
        startTimer();
    }

    private void stopSession() {
        if (timer != null) timer.cancel();

        isRunning = false;

        showConfig();
    }

    // Enregistrement d'une session terminée dans Room
    private void saveCompletedSession() {
        FocusSession session = new FocusSession(
                durationMinutes,
                System.currentTimeMillis()
        );

        databaseExecutor.execute(() -> {
            try {
                focusSessionDao.insert(session);
                readTodaySessions();
            } catch (Exception e) {
                Log.e("FocusActivity",
                        "Erreur pendant la sauvegarde de la session", e);
            }
        });
    }

    // Chargement des statistiques du jour
    private void loadSessionInfo() {
        databaseExecutor.execute(this::readTodaySessions);
    }

    private void readTodaySessions() {
        try {
            Calendar start = Calendar.getInstance();

            start.set(Calendar.HOUR_OF_DAY, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
            start.set(Calendar.MILLISECOND, 0);

            Calendar end = (Calendar) start.clone();
            end.add(Calendar.DAY_OF_YEAR, 1);

            List<FocusSession> sessions =
                    focusSessionDao.getSessionsOfDay(
                            start.getTimeInMillis(),
                            end.getTimeInMillis()
                    );

            int totalMinutes = 0;

            for (FocusSession session : sessions) {
                totalMinutes += session.durationMinutes;
            }

            final int count = sessions.size();
            final int minutes = totalMinutes;

            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    sessionsToday = count;
                    minutesToday = minutes;
                    updateSessionInfo();
                }
            });

        } catch (Exception e) {
            Log.e("FocusActivity",
                    "Erreur pendant le chargement des sessions", e);
        }
    }

    private void updateTimerText() {
        long totalSeconds = timeLeftMillis / 1000;
        long min = totalSeconds / 60;
        long sec = totalSeconds % 60;

        tvTimer.setText(String.format(
                Locale.getDefault(),
                "%02d : %02d",
                min,
                sec
        ));
    }

    private void updateSessionInfo() {
        String word = sessionsToday > 1 ? "sessions" : "session";

        tvSessionInfo.setText(String.format(
                Locale.getDefault(),
                "%d %s · %d min",
                sessionsToday,
                word,
                minutesToday
        ));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (timer != null) timer.cancel();
    }
}