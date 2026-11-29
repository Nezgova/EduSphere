/*
 * Projet : EduSphere
 * Fichier : NoteFormActivity.java
 * Description : Formulaire de création et de modification d'une note.
 *               Reçoit l'identifiant de la note à modifier par putExtra().
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.google.android.material.appbar.MaterialToolbar;

public class NoteFormActivity extends AppCompatActivity {

    /** Clé de la donnée transmise : l'identifiant de la note à modifier. */
    public static final String EXTRA_NOTE_ID = "com.example.edusphere.notes.EXTRA_NOTE_ID";

    private EditText titleField;
    private EditText contentField;
    private Note noteToEdit; // null = nouvelle note

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_note_form);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.note_form_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime()); // ime = clavier
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.note_form_toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        titleField = findViewById(R.id.note_form_title);
        contentField = findViewById(R.id.note_form_content);

        // Récupérer la donnée envoyée par la liste (-1 si aucune = nouvelle note)
        int noteId = getIntent().getIntExtra(EXTRA_NOTE_ID, -1);
        noteToEdit = NoteRepository.getInstance().getById(noteId);

        if (noteToEdit != null) {
            toolbar.setTitle(R.string.notes_edit);
            // Remplir les champs une seule fois (après une rotation, Android garde le texte tapé)
            if (savedInstanceState == null) {
                titleField.setText(noteToEdit.getTitle());
                contentField.setText(noteToEdit.getContent());
            }
        }

        // Images : on les ajoutera à une prochaine étape
        findViewById(R.id.note_form_add_images).setOnClickListener(v ->
                Toast.makeText(this, R.string.notes_coming_soon, Toast.LENGTH_SHORT).show());

        findViewById(R.id.note_form_save).setOnClickListener(v -> saveNote());
    }

    private void saveNote() {
        String title = titleField.getText().toString().trim();
        String content = contentField.getText().toString().trim();

        // Validation simple : le titre ne doit pas être vide
        if (title.isEmpty()) {
            titleField.setError(getString(R.string.notes_error_title_required));
            titleField.requestFocus();
            return;
        }

        NoteRepository repo = NoteRepository.getInstance();
        if (noteToEdit == null) {
            repo.add(title, content);
        } else {
            repo.update(noteToEdit, title, content);
        }

        Toast.makeText(this, R.string.notes_saved, Toast.LENGTH_SHORT).show();
        finish(); // retour à la liste, qui se met à jour dans onResume()
    }
}