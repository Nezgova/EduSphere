/*
 * Projet : EduSphere
 * Fichier : NoteFormActivity.java
 * Description : Formulaire de création et de modification d'une note
 *               (titre, contenu, images choisies avec le sélecteur de photos).
 *               Reçoit l'identifiant de la note à modifier par putExtra().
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
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.example.edusphere.navigation.BottomNav;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class NoteFormActivity extends AppCompatActivity {

    /** Clé de la donnée transmise : l'identifiant de la note à modifier. */
    public static final String EXTRA_NOTE_ID = "com.example.edusphere.notes.EXTRA_NOTE_ID";
    private static final String STATE_IMAGES = "state_images";
    private static final int MAX_IMAGES = 5;

    private EditText titleField;
    private EditText contentField;
    private LinearLayout imagesContainer;
    private Note noteToEdit; // null = nouvelle note

    /** Images choisies dans ce formulaire (pas encore enregistrées). */
    private ArrayList<String> selectedImages = new ArrayList<>();

    /** Sélecteur de photos d'Android : renvoie la liste des images choisies. */
    private final ActivityResultLauncher<PickVisualMediaRequest> pickImages =
            registerForActivityResult(
                    new ActivityResultContracts.PickMultipleVisualMedia(MAX_IMAGES),
                    this::onImagesPicked);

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
        BottomNav.setup(this, BottomNav.Tab.NOTES, this::confirmLeave);

        titleField = findViewById(R.id.note_form_title);
        contentField = findViewById(R.id.note_form_content);
        imagesContainer = findViewById(R.id.note_form_images);

        // Récupérer la donnée envoyée par la liste (-1 si aucune = nouvelle note)
        int noteId = getIntent().getIntExtra(EXTRA_NOTE_ID, -1);
        noteToEdit = NoteRepository.getInstance(this).getById(noteId);

        if (noteToEdit != null) {
            toolbar.setTitle(R.string.notes_edit);
        }

        if (savedInstanceState != null) {
            // Après une rotation : récupérer les images déjà choisies
            ArrayList<String> saved = savedInstanceState.getStringArrayList(STATE_IMAGES);
            if (saved != null) {
                selectedImages = saved;
            }
        } else if (noteToEdit != null) {
            // Première ouverture en modification : remplir les champs
            titleField.setText(noteToEdit.getTitle());
            contentField.setText(noteToEdit.getContent());
            selectedImages.addAll(noteToEdit.getImageUris());
        }
        showImages();

        // Ouvrir le sélecteur de photos (images uniquement)
        findViewById(R.id.note_form_add_images).setOnClickListener(v ->
                pickImages.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        findViewById(R.id.note_form_save).setOnClickListener(v -> saveNote());
    }

    /** Garder les images choisies si l'écran tourne. */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(STATE_IMAGES, selectedImages);
    }

    private void onImagesPicked(List<Uri> uris) {
        for (Uri uri : uris) {
            // Demander à garder l'accès à l'image (sinon elle peut disparaître plus tard)
            try {
                getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) {
                // Certaines images ne le permettent pas : on les affiche quand même
            }
            if (!selectedImages.contains(uri.toString())) {
                selectedImages.add(uri.toString());
            }
        }
        showImages();
    }

    /** Affiche les images choisies en miniatures (96 dp). */
    private void showImages() {
        imagesContainer.removeAllViews();
        int size = dp(96);
        for (String uri : selectedImages) {
            ImageView image = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMarginEnd(dp(8));
            image.setLayoutParams(params);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackgroundResource(R.drawable.bg_input);
            image.setContentDescription(getString(R.string.notes_image_desc));
            loadImage(image, uri);
            image.setOnClickListener(v -> confirmRemoveImage(uri));
            imagesContainer.addView(image);
        }
    }

    /** AlertDialog : retirer une image de la note. */
    private void confirmRemoveImage(String uri) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.notes_remove_image_title)
                .setNegativeButton(R.string.notes_cancel, null)
                .setPositiveButton(R.string.notes_remove, (dialog, which) -> {
                    selectedImages.remove(uri);
                    showImages();
                })
                .show();
    }

    /** Barre du bas : confirmation avant de quitter si la note a été modifiée. */
    private void confirmLeave(Runnable leave) {
        boolean isNew = noteToEdit == null;
        boolean changed = !titleField.getText().toString().trim().equals(isNew ? "" : noteToEdit.getTitle())
                || !contentField.getText().toString().trim().equals(isNew ? "" : noteToEdit.getContent())
                || !selectedImages.equals(isNew ? new ArrayList<>() : noteToEdit.getImageUris());
        if (!changed) {
            leave.run();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.form_discard_title)
                .setMessage(R.string.form_discard_message)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.form_discard_yes, (dialog, which) -> leave.run())
                .show();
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

        // Enregistrer la note et ses images dans la base de données
        NoteRepository repo = NoteRepository.getInstance(this);
        if (noteToEdit == null) {
            repo.add(title, content, selectedImages);
        } else {
            repo.update(noteToEdit, title, content, selectedImages);
        }

        Toast.makeText(this, R.string.notes_saved, Toast.LENGTH_SHORT).show();
        finish(); // retour à l'écran précédent, qui se met à jour dans onResume()
    }

    /** Affiche une image ; laisse le cadre vide si elle n'est plus accessible. */
    static void loadImage(ImageView view, String uri) {
        try {
            view.setImageURI(Uri.parse(uri));
        } catch (SecurityException e) {
            view.setImageDrawable(null);
        }
    }

    /** Convertit des dp en pixels (taille identique sur tous les écrans). */
    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}