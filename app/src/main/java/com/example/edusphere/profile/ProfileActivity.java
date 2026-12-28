/*
 * Projet : EduSphere
 * Fichier : ProfileActivity.java
 * Description : Écran « Mon profil » : affiche les informations de l'utilisateur
 *               reçu par Intent, permet de modifier le nom complet et l'email
 *               (avec confirmation), de choisir ou changer la photo de profil, d'ouvrir
 *               le changement de mot de passe et de supprimer le compte (avec confirmation).
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.profile;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.edusphere.BaseActivity;
import com.example.edusphere.R;
import com.example.edusphere.navigation.BottomNav;
import com.example.edusphere.auth.LoginActivity;
import com.example.edusphere.auth.SessionManager;
import com.example.edusphere.auth.User;
import com.example.edusphere.auth.UserRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileActivity extends BaseActivity {

    /** Clé de la donnée transmise par le Tableau de bord (nom d'utilisateur). */
    public static final String EXTRA_USERNAME = "com.example.edusphere.profile.EXTRA_USERNAME";

    private UserRepository repository;
    private String username;

    private ImageView avatar;
    private TextView displayName;
    private TextInputLayout fullNameLayout;
    private TextInputLayout emailLayout;
    private TextInputEditText fullNameInput;
    private TextInputEditText emailInput;

    /**
     * Sélecteur de photos d'Android (même principe que dans les Notes). Il ne donne accès
     * qu'à l'image choisie : aucune permission à demander. L'enregistrement se fait ici,
     * avant onStart(), pour que le résultat soit reçu même si l'écran a été recréé.
     */
    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhoto =
            registerForActivityResult(
                    new ActivityResultContracts.PickVisualMedia(), this::onPhotoPicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.profile_toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        BottomNav.setup(this, null);

        avatar = findViewById(R.id.profile_avatar);
        displayName = findViewById(R.id.profile_display_name);
        fullNameLayout = findViewById(R.id.profile_full_name_layout);
        emailLayout = findViewById(R.id.profile_email_layout);
        fullNameInput = findViewById(R.id.profile_full_name);
        emailInput = findViewById(R.id.profile_email);
        TextInputEditText usernameInput = findViewById(R.id.profile_username);

        repository = UserRepository.getInstance(this);
        // Donnée reçue du Tableau de bord, puis lecture du compte dans le dépôt partagé.
        username = getIntent().getStringExtra(EXTRA_USERNAME);
        User user = username == null ? null : repository.findByUsername(username);
        if (user == null) {
            Toast.makeText(this, R.string.profile_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Pré-remplissage du formulaire (seulement à la création, pour ne pas
        // écraser une saisie en cours si l'écran est recréé après une rotation).
        usernameInput.setText(user.getUsername());
        if (savedInstanceState == null) {
            fullNameInput.setText(user.getFullName());
            emailInput.setText(user.getEmail());
        }
        displayName.setText(user.getDisplayName());

        findViewById(R.id.profile_save).setOnClickListener(v -> attemptSave());
        findViewById(R.id.profile_delete).setOnClickListener(v -> confirmDelete());

        // Intent explicite vers l'écran du mot de passe, avec le nom d'utilisateur.
        findViewById(R.id.profile_change_password).setOnClickListener(v -> {
            Intent intent = new Intent(this, ChangePasswordActivity.class);
            intent.putExtra(ChangePasswordActivity.EXTRA_USERNAME, username);
            startActivity(intent);
        });

        // Ouvrir le sélecteur de photos (images uniquement).
        findViewById(R.id.profile_change_photo).setOnClickListener(v ->
                pickPhoto.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
    }

    /**
     * L'écran devient visible (ouverture, retour d'une autre application, rotation) :
     * on relit la photo enregistrée.
     */
    @Override
    protected void onStart() {
        super.onStart();
        if (!isFinishing()) { // utilisateur introuvable : finish() déjà appelé dans onCreate()
            showSavedPhoto();
        }
    }

    // ------------------------------------------------------------ photo de profil

    /** Reçoit l'image choisie ; uri vaut null si l'utilisateur a annulé. */
    private void onPhotoPicked(@Nullable Uri uri) {
        if (uri == null || isFinishing()) {
            return;
        }
        ProfilePhotoStore.save(this, uri, username, saved -> {
            // getApplicationContext() : l'écran a pu être détruit par une rotation entre-temps.
            Toast.makeText(getApplicationContext(),
                    saved ? R.string.profile_photo_saved : R.string.profile_photo_error,
                    Toast.LENGTH_SHORT).show();
            if (saved && !isDestroyed()) {
                showSavedPhoto();
            }
        });
    }

    private void showSavedPhoto() {
        ProfilePhotoStore.load(this, username, photo -> {
            if (photo != null && !isDestroyed()) {
                showPhoto(photo);
            }
        });
    }

    /** Remplace l'icône par défaut par la photo, découpée en cercle. */
    private void showPhoto(Bitmap photo) {
        RoundedBitmapDrawable round = RoundedBitmapDrawableFactory.create(getResources(), photo);
        round.setCircular(true);
        ImageViewCompat.setImageTintList(avatar, null); // la teinte violette ne concerne que l'icône
        avatar.setPadding(0, 0, 0, 0);
        avatar.setImageDrawable(round);
    }

    // ---------------------------------------------------------------- formulaire

    /** Valide les champs puis demande confirmation avant d'enregistrer. */
    private void attemptSave() {
        fullNameLayout.setError(null);
        emailLayout.setError(null);

        String fullName = textOf(fullNameInput);
        String email = textOf(emailInput);

        if (fullName.isEmpty()) {
            fullNameLayout.setError(getString(R.string.error_required));
            fullNameInput.requestFocus();
            return;
        }
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_email_invalid));
            emailInput.requestFocus();
            return;
        }

        showSafeDialog(new AlertDialog.Builder(this)
                .setTitle(R.string.profile_save_title)
                .setMessage(R.string.profile_save_message)
                .setPositiveButton(R.string.profile_save_confirm, (dialog, which) -> {
                    repository.update(username, fullName, email);
                    Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
                    // Le Tableau de bord relit les données dans onResume() : rien à renvoyer.
                    finish();
                })
                .setNegativeButton(R.string.dialog_cancel, (dialog, which) -> dialog.dismiss()));
    }

    /** Suppression du compte (le « D » du CRUD), après confirmation. */
    private void confirmDelete() {
        showSafeDialog(new AlertDialog.Builder(this)
                .setTitle(R.string.profile_delete_title)
                .setMessage(getString(R.string.profile_delete_message, username))
                .setPositiveButton(R.string.task_action_delete, (dialog, which) -> {
                    repository.delete(username);
                    ProfilePhotoStore.delete(this, username);
                    new SessionManager(this).clear();
                    Toast.makeText(this, R.string.profile_deleted, Toast.LENGTH_SHORT).show();
                    // Retour à la Connexion en vidant la pile (le Tableau de bord ne doit plus être accessible).
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.dialog_cancel, (dialog, which) -> dialog.dismiss()));
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
