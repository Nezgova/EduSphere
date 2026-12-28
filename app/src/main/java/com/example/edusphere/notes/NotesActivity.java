/*
 * Projet : EduSphere
 * Fichier : NotesActivity.java
 * Description : Liste des notes (ListView + ArrayAdapter) avec recherche, bouton
 *               d'ajout et PopupMenu (Modifier / Supprimer) sur chaque note.
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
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

import java.util.ArrayList;

public class NotesActivity extends AppCompatActivity {

    private NoteDao dao;
    private ArrayList<Note> notes = new ArrayList<>();
    private ArrayAdapter<Note> adapter;
    private EditText edtRecherche;
    private TextView txtVide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.notes_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Toolbar avec la flèche retour
        Toolbar toolbar = findViewById(R.id.notes_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        BottomNav.setup(this, BottomNav.Tab.NOTES);

        // Base de données
        dao = AppDataBase.getInstance(this).noteDao();
        NoteDemo.ajouterSiVide(dao);

        edtRecherche = findViewById(R.id.notes_search);
        txtVide = findViewById(R.id.notes_empty);
        ListView listNotes = findViewById(R.id.notes_list);

        // L'adapter écrit le titre dans note_title, getView() remplit le reste de la ligne
        adapter = new ArrayAdapter<Note>(this, R.layout.item_note, R.id.note_title, notes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent);
                Note note = notes.get(position);

                TextView txtInfo = ligne.findViewById(R.id.note_subtitle);
                txtInfo.setText(getString(R.string.notes_subtitle,
                        note.dateTexte(), note.listeImages().size()));

                ImageButton btnMenu = ligne.findViewById(R.id.note_more);
                btnMenu.setOnClickListener(v -> afficherMenu(btnMenu, note));
                return ligne;
            }
        };
        listNotes.setAdapter(adapter);

        // Clic sur une note : ouvrir ses détails
        listNotes.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(NotesActivity.this, NoteDetailActivity.class);
            intent.putExtra("id_note", notes.get(position).id);
            startActivity(intent);
        });

        // Bouton + : ouvrir un formulaire vide
        findViewById(R.id.notes_fab_add).setOnClickListener(v -> {
            Intent intent = new Intent(NotesActivity.this, NoteFormActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.notes_btn_search).setOnClickListener(v -> actualiserListe());
    }

    /** Appelée à chaque retour sur l'écran, par exemple après l'ajout d'une note. */
    @Override
    protected void onResume() {
        super.onResume();
        actualiserListe();
    }

    /** Relit les notes dans la base et met à jour la ListView. */
    private void actualiserListe() {
        String texte = edtRecherche.getText().toString().trim();
        notes.clear();
        if (texte.isEmpty()) {
            notes.addAll(dao.consulter());
        } else {
            notes.addAll(dao.rechercher("%" + texte + "%"));
        }
        adapter.notifyDataSetChanged();

        if (notes.isEmpty()) {
            txtVide.setVisibility(View.VISIBLE);
        } else {
            txtVide.setVisibility(View.GONE);
        }
    }

    /** PopupMenu du bouton ⋮ : Modifier ou Supprimer. */
    private void afficherMenu(View bouton, Note note) {
        PopupMenu popup = new PopupMenu(this, bouton);
        popup.getMenuInflater().inflate(R.menu.menu_note_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.note_popup_edit) {
                Intent intent = new Intent(NotesActivity.this, NoteFormActivity.class);
                intent.putExtra("id_note", note.id);
                startActivity(intent);
                return true;
            } else if (id == R.id.note_popup_delete) {
                confirmerSuppression(note);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void confirmerSuppression(Note note) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.notes_delete_title)
                .setMessage(getString(R.string.notes_delete_message, note.titre))
                .setPositiveButton(R.string.notes_menu_delete, (dialog, which) -> {
                    dao.supprimer(note);
                    actualiserListe();
                    Toast.makeText(this, R.string.notes_deleted, Toast.LENGTH_SHORT).show();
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
