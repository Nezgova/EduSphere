/*
 * Projet : EduSphere
 * Fichier : NoteFormActivity.java
 * Description : Formulaire pour créer ou modifier une note (titre, contenu, images).
 *               Reçoit l'id de la note à modifier avec getIntExtra(), ou rien
 *               pour une nouvelle note.
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

public class NoteFormActivity extends AppCompatActivity {

    private NoteDao dao;
    private Note note;
    private EditText edtTitre;
    private EditText edtContenu;
    private LinearLayout zoneImages;
    private ArrayList<String> images = new ArrayList<>(); // liens des images choisies

    // Sélecteur d'images : Android nous donne la liste des images choisies
    private final ActivityResultLauncher<String[]> selecteurImages = registerForActivityResult(
            new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
                for (Uri uri : uris) {
                    // Garder le droit de lire l'image après la fermeture de l'application
                    getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    if (!images.contains(uri.toString())) {
                        images.add(uri.toString());
                    }
                }
                afficherImages();
            });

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

        // Toolbar avec la flèche retour
        Toolbar toolbar = findViewById(R.id.note_form_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        BottomNav.setup(this, BottomNav.Tab.NOTES, this::confirmerQuitter);

        edtTitre = findViewById(R.id.note_form_title);
        edtContenu = findViewById(R.id.note_form_content);
        zoneImages = findViewById(R.id.note_form_images);

        // Chercher la note à modifier (id = 0 : nouvelle note)
        dao = AppDataBase.getInstance(this).noteDao();
        int id = getIntent().getIntExtra("id_note", 0);
        note = dao.trouverParId(id);
        if (note == null) {
            note = new Note("", "", 0);
        } else {
            getSupportActionBar().setTitle(R.string.notes_edit);
        }

        if (savedInstanceState == null) {
            // Première ouverture : remplir le formulaire
            edtTitre.setText(note.titre);
            edtContenu.setText(note.contenu);
            images = note.listeImages();
        } else {
            // Après une rotation : reprendre les images déjà choisies
            images = savedInstanceState.getStringArrayList("images");
        }
        afficherImages();

        findViewById(R.id.note_form_add_images).setOnClickListener(v ->
                selecteurImages.launch(new String[]{"image/*"}));
        findViewById(R.id.note_form_save).setOnClickListener(v -> enregistrer());
    }

    /** La rotation détruit l'Activity : on garde les images choisies. */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList("images", images);
    }

    private void afficherImages() {
        zoneImages.removeAllViews();
        for (String lien : images) {
            ImageView image = NoteImages.ajouter(this, zoneImages, lien);
            image.setOnClickListener(v -> confirmerRetrait(lien));
        }
    }

    private void confirmerRetrait(String lien) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.notes_remove_image_title)
                .setPositiveButton(R.string.notes_remove, (dialog, which) -> {
                    images.remove(lien);
                    afficherImages();
                })
                .setNegativeButton(R.string.notes_cancel, (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    private void enregistrer() {
        String titre = edtTitre.getText().toString().trim();
        String contenu = edtContenu.getText().toString().trim();

        if (titre.isEmpty()) {
            Toast.makeText(this, R.string.notes_error_title_required, Toast.LENGTH_SHORT).show();
            return;
        }

        note.titre = titre;
        note.contenu = contenu;
        note.dateModification = System.currentTimeMillis();
        note.images = "";
        for (String lien : images) {
            note.images = note.images + lien + "\n";
        }

        if (note.id == 0) {
            dao.ajouter(note);
        } else {
            dao.modifier(note);
        }
        Toast.makeText(this, R.string.notes_saved, Toast.LENGTH_SHORT).show();
        finish(); // retour à l'écran précédent
    }

    /** Barre du bas : demander confirmation si le formulaire a été modifié. */
    private void confirmerQuitter(Runnable quitter) {
        boolean pasModifie = edtTitre.getText().toString().trim().equals(note.titre)
                && edtContenu.getText().toString().trim().equals(note.contenu)
                && images.equals(note.listeImages());
        if (pasModifie) {
            quitter.run();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.form_discard_title)
                .setMessage(R.string.form_discard_message)
                .setPositiveButton(R.string.form_discard_yes, (dialog, which) -> quitter.run())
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
