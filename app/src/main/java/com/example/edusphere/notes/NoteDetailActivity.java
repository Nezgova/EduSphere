/*
 * Projet : EduSphere
 * Fichier : NoteDetailActivity.java
 * Description : Détails d'une note, avec un Options Menu (Modifier / Supprimer).
 *               Reçoit l'id de la note avec getIntExtra().
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.example.edusphere.data.AppDataBase;
import com.example.edusphere.navigation.BottomNav;

public class NoteDetailActivity extends AppCompatActivity {

    private NoteDao dao;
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

        // Toolbar avec la flèche retour
        Toolbar toolbar = findViewById(R.id.note_detail_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        BottomNav.setup(this, BottomNav.Tab.NOTES);

        dao = AppDataBase.getInstance(this).noteDao();
    }

    /** Relit la note à chaque retour sur l'écran, par exemple après une modification. */
    @Override
    protected void onResume() {
        super.onResume();
        int id = getIntent().getIntExtra("id_note", 0);
        note = dao.trouverParId(id);
        if (note == null) {
            finish(); // la note n'existe plus
        } else {
            afficherNote();
        }
    }

    private void afficherNote() {
        TextView txtTitre = findViewById(R.id.note_detail_title);
        TextView txtDate = findViewById(R.id.note_detail_date);
        TextView txtContenu = findViewById(R.id.note_detail_content);
        LinearLayout zoneImages = findViewById(R.id.note_detail_images);

        txtTitre.setText(note.titre);
        txtDate.setText(getString(R.string.notes_detail_updated, note.dateTexte()));
        if (note.contenu.isEmpty()) {
            txtContenu.setText(R.string.notes_no_content);
        } else {
            txtContenu.setText(note.contenu);
        }

        zoneImages.removeAllViews();
        for (String lien : note.listeImages()) {
            NoteImages.ajouter(this, zoneImages, lien);
        }
    }

    // Options Menu de la Toolbar

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_note_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.note_action_edit) {
            Intent intent = new Intent(NoteDetailActivity.this, NoteFormActivity.class);
            intent.putExtra("id_note", note.id);
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.note_action_delete) {
            confirmerSuppression();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.notes_delete_title)
                .setMessage(getString(R.string.notes_delete_message, note.titre))
                .setPositiveButton(R.string.notes_menu_delete, (dialog, which) -> {
                    dao.supprimer(note);
                    Toast.makeText(this, R.string.notes_deleted, Toast.LENGTH_SHORT).show();
                    finish(); // retour à la liste
                })
                .setNegativeButton(R.string.notes_cancel, (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    /** Clic sur la flèche retour de la Toolbar. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
