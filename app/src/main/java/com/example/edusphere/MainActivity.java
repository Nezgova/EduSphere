/*
 * Projet : EduSphere
 * Fichier : MainActivity.java
 * Description : Activité principale (temporaire). Ouvre pour l'instant le
 *               module Planning, le Mode Focus et les Notes ; le Dashboard et la navigation commune
 *               seront ajoutés ici (coordination Mohamed / Abdelouafi).
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 * - Mohamed Nezhari (accès au Calendrier)
 * - Nouhaila MARSI (accès au Mode Focus)
 * - AIT OUCHN Soufiane (accès aux Notes)
 */
package com.example.edusphere;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.calendar.CalendarActivity;
import com.example.edusphere.focus.FocusActivity;
import com.example.edusphere.notes.NotesActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Navigation vers le Planning avec une donnée transmise par putExtra().
        findViewById(R.id.button_open_calendar).setOnClickListener(v -> {
            Intent intent = new Intent(this, CalendarActivity.class);
            intent.putExtra(CalendarActivity.EXTRA_SOURCE, getString(R.string.calendar_opened_from_home));
            startActivity(intent);
        });

        // Navigation vers le Mode Focus (Nouhaila MARSI)
        findViewById(R.id.button_open_focus).setOnClickListener(v ->
                startActivity(new Intent(this, FocusActivity.class)));

        // Navigation vers les Notes (AIT OUCHN Soufiane)
        findViewById(R.id.button_open_notes).setOnClickListener(v ->
                startActivity(new Intent(this, NotesActivity.class)));
    }
}