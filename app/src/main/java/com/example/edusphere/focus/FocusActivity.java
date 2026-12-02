/*
 * Projet      : EduSphere
 * Fichier     : FocusActivity.java
 * Description : Mode Focus - minuteur de concentration
 * Responsable(s) :
 *  - Nouhaila MARSI
 */
package com.example.edusphere.focus;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.edusphere.R;
import com.example.edusphere.calendar.CalendarActivity;
import com.example.edusphere.notes.NotesActivity;

import java.util.Locale;

public class FocusActivity extends AppCompatActivity {

    private static final int STEP_MINUTES = 5;
    private static final int MIN_MINUTES = 5;
    private static final int MAX_MINUTES = 120;

    private int durationMinutes = 25;
    private long totalMillis;
    private long timeLeftMillis;
    private boolean isRunning = false;
    private int sessionsToday = 0;
    private int minutesToday = 0;

    private CountDownTimer timer;

    // Écran config
    private LinearLayout layoutConfig;
    private TextView tvDuration;
    private ImageButton btnMinus, btnPlus;
    private TextView chip25, chip45, chip60;   // TextView (plus Button)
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

        bindViews();
        updateDurationText();
        updateSessionInfo();
        setupListeners();
        showConfig();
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

        btnStop.setOnClickListener(v -> stopSession());

        // Retour à l'accueil
        navHome.setOnClickListener(v -> finish());

        // Intégration (Er-raqui Abdelouafi) : onglets Calendrier et Notes de la barre de navigation.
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
        tvDuration.setText(String.format(Locale.getDefault(), "%02d : 00", durationMinutes));
        updateChips();
    }

    // Met en évidence le chip correspondant à la durée choisie
    private void updateChips() {
        chip25.setBackgroundResource(durationMinutes == 25
                ? R.drawable.bg_segment_selected : R.drawable.bg_segment_option);
        chip45.setBackgroundResource(durationMinutes == 45
                ? R.drawable.bg_segment_selected : R.drawable.bg_segment_option);
        chip60.setBackgroundResource(durationMinutes == 60
                ? R.drawable.bg_segment_selected : R.drawable.bg_segment_option);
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
        tvStatus.setText("Focus en cours...");
        updateTimerText();
        startTimer();
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLeftMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                updateTimerText();
                int progress = (int) (millisUntilFinished * 1000 / totalMillis);
                progressCircle.setProgress(progress);
            }

            @Override
            public void onFinish() {
                timeLeftMillis = 0;
                isRunning = false;
                updateTimerText();
                progressCircle.setProgress(0);
                sessionsToday++;
                minutesToday += durationMinutes;
                updateSessionInfo();
                Toast.makeText(FocusActivity.this,
                        "Session terminée, bravo !", Toast.LENGTH_LONG).show();
                showConfig();
            }
        }.start();
        isRunning = true;
        btnPauseResume.setImageResource(R.drawable.ic_pause);
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        isRunning = false;
        tvStatus.setText("En pause");
        btnPauseResume.setImageResource(R.drawable.ic_play);
    }

    private void resumeTimer() {
        tvStatus.setText("Focus en cours...");
        startTimer();
    }

    private void stopSession() {
        if (timer != null) timer.cancel();
        isRunning = false;
        showConfig();
    }

    private void updateTimerText() {
        long totalSeconds = timeLeftMillis / 1000;
        long min = totalSeconds / 60;
        long sec = totalSeconds % 60;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d : %02d", min, sec));
    }

    private void updateSessionInfo() {
        String word = sessionsToday > 1 ? "sessions" : "session";
        tvSessionInfo.setText(String.format(Locale.getDefault(),
                "%d %s · %d min", sessionsToday, word, minutesToday));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}
