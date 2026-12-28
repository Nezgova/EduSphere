/*
 * Projet : EduSphere
 * Fichier : NoteDetailActivity.java
 * Description : Affiche les détails d'une note. Options Menu de la Toolbar :
 *               Modifier (ouvre le formulaire) et Supprimer (avec AlertDialog).
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.ImageView;
import android.widget.LinearLayout;

import com.example.edusphere.R;
import com.example.edusphere.navigation.BottomNav;
import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoteDetailActivity extends AppCompatActivity {

    private int noteId;
    private Note note;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_note_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.note_detail_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.note_detail_toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        BottomNav.setup(this, BottomNav.Tab.NOTES);

        // Donnée transmise par la liste : l'identifiant de la note à afficher
        noteId = getIntent().getIntExtra(NoteFormActivity.EXTRA_NOTE_ID, -1);
    }

    /** Recharger à chaque retour (ex. après une modification dans le formulaire). */
    @Override
    protected void onResume() {
        super.onResume();
        note = NoteRepository.getInstance(this).getById(noteId);
        if (note == null) {
            finish(); // la note n'existe plus
            return;
        }
        showNote();
    }

    private void showNote() {
        TextView title = findViewById(R.id.note_detail_title);
        TextView date = findViewById(R.id.note_detail_date);
        TextView content = findViewById(R.id.note_detail_content);

        title.setText(note.getTitle());

        String when = new SimpleDateFormat("d MMMM yyyy 'à' HH:mm", Locale.FRENCH)
                .format(new Date(note.getUpdatedAt()));
        date.setText(getString(R.string.notes_detail_updated, when));

        content.setText(note.getContent().isEmpty()
                ? getString(R.string.notes_no_content)
                : note.getContent());

        showImages();
    }

    /** Affiche les images de la note en grand, l'une sous l'autre. */
    private void showImages() {
        LinearLayout container = findViewById(R.id.note_detail_images);
        container.removeAllViews();
        for (String uri : note.getImageUris()) {
            ImageView image = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(200));
            params.topMargin = dp(8);
            image.setLayoutParams(params);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setContentDescription(getString(R.string.notes_image_desc));
            NoteFormActivity.loadImage(image, uri);
            container.addView(image);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------ Options Menu (Toolbar)

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_note_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.note_action_edit) {
            Intent intent = new Intent(this, NoteFormActivity.class);
            intent.putExtra(NoteFormActivity.EXTRA_NOTE_ID, note.getId());
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.note_action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.notes_delete_title)
                .setMessage(getString(R.string.notes_delete_message, note.getTitle()))
                .setNegativeButton(R.string.notes_cancel, null)
                .setPositiveButton(R.string.notes_menu_delete, (dialog, which) -> {
                    NoteRepository.getInstance(this).delete(note);
                    Toast.makeText(this, R.string.notes_deleted, Toast.LENGTH_SHORT).show();
                    finish(); // retour à la liste
                })
                .show();
    }
}