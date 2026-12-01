/*
 * Projet : EduSphere
 * Fichier : ProfileActivity.java
 * Description : Écran « Mon profil » : affiche les informations de l'utilisateur
 *               reçu par Intent, permet de modifier le nom complet et l'email
 *               (avec confirmation) et de supprimer le compte (avec confirmation).
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.profile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.example.edusphere.auth.LoginActivity;
import com.example.edusphere.auth.User;
import com.example.edusphere.auth.UserRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileActivity extends AppCompatActivity {

    /** Clé de la donnée transmise par le Tableau de bord (nom d'utilisateur). */
    public static final String EXTRA_USERNAME = "com.example.edusphere.profile.EXTRA_USERNAME";

    private final UserRepository repository = UserRepository.getInstance();
    private String username;

    private TextView displayName;
    private TextInputLayout fullNameLayout;
    private TextInputLayout emailLayout;
    private TextInputEditText fullNameInput;
    private TextInputEditText emailInput;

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

        displayName = findViewById(R.id.profile_display_name);
        fullNameLayout = findViewById(R.id.profile_full_name_layout);
        emailLayout = findViewById(R.id.profile_email_layout);
        fullNameInput = findViewById(R.id.profile_full_name);
        emailInput = findViewById(R.id.profile_email);
        TextInputEditText usernameInput = findViewById(R.id.profile_username);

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

        // Choisir une photo utilise la caméra / galerie : prévu avec l'étape « API native ».
        findViewById(R.id.profile_change_photo).setOnClickListener(v ->
                Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show());
    }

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

        new AlertDialog.Builder(this)
                .setTitle(R.string.profile_save_title)
                .setMessage(R.string.profile_save_message)
                .setPositiveButton(R.string.profile_save_confirm, (dialog, which) -> {
                    repository.update(username, fullName, email);
                    Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
                    // Le Tableau de bord relit les données dans onResume() : rien à renvoyer.
                    finish();
                })
                .setNegativeButton(R.string.dialog_cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /** Suppression du compte (le « D » du CRUD), après confirmation. */
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.profile_delete_title)
                .setMessage(getString(R.string.profile_delete_message, username))
                .setPositiveButton(R.string.task_action_delete, (dialog, which) -> {
                    repository.delete(username);
                    Toast.makeText(this, R.string.profile_deleted, Toast.LENGTH_SHORT).show();
                    // Retour à la Connexion en vidant la pile (le Tableau de bord ne doit plus être accessible).
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.dialog_cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
