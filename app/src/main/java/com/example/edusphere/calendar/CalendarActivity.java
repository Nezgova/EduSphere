/*
 * Projet : EduSphere
 * Fichier : CalendarActivity.java
 * Description : Activité hôte du Planning : installe la Toolbar (titre, retour,
 *               Options Menu fourni par le fragment) et affiche CalendarFragment.
 *               Le fragment pourra aussi être placé directement dans la
 *               navigation principale de MainActivity.
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.google.android.material.appbar.MaterialToolbar;

public class CalendarActivity extends AppCompatActivity {

    /** Donnée transmise par l'écran appelant (ex. « Dashboard »), affichée en sous-titre. */
    public static final String EXTRA_SOURCE = "com.example.edusphere.calendar.EXTRA_SOURCE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calendar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.calendar_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.calendar_toolbar);
        setSupportActionBar(toolbar);
        // Bouton retour de la Toolbar : même comportement que le bouton Retour système.
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        String source = getIntent().getStringExtra(EXTRA_SOURCE);
        if (source != null) {
            toolbar.setSubtitle(source);
        }

        // Ajout du fragment une seule fois (il est recréé automatiquement après rotation).
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.calendar_fragment_container, new CalendarFragment())
                    .commit();
        }
    }
}
