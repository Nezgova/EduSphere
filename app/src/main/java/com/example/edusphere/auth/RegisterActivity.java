/*
 * Projet : EduSphere
 * Fichier : RegisterActivity.java
 * Description : Écran d'inscription. Valide les champs (obligatoires, email,
 *               longueur et confirmation du mot de passe, nom déjà pris), crée le
 *               compte dans UserRepository puis revient à l'écran de connexion.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.BaseActivity;
import com.example.edusphere.R;
import com.example.edusphere.profile.ProfilePhotoStore;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends BaseActivity {

    private TextInputLayout usernameLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.register_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        usernameLayout = findViewById(R.id.register_username_layout);
        emailLayout = findViewById(R.id.register_email_layout);
        passwordLayout = findViewById(R.id.register_password_layout);
        confirmLayout = findViewById(R.id.register_confirm_layout);
        usernameInput = findViewById(R.id.register_username);
        emailInput = findViewById(R.id.register_email);
        passwordInput = findViewById(R.id.register_password);
        confirmInput = findViewById(R.id.register_confirm);

        findViewById(R.id.register_button).setOnClickListener(v -> attemptRegister());

        // L'écran de connexion est toujours en dessous dans la pile : il suffit de fermer celui-ci.
        findViewById(R.id.register_go_login).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        clearErrors();

        String username = textOf(usernameInput);
        String email = textOf(emailInput);
        String password = textOf(passwordInput);
        String confirm = textOf(confirmInput);
        UserRepository repository = UserRepository.getInstance(this);

        // 1. Nom d'utilisateur : obligatoire, sans espace, pas déjà utilisé.
        if (username.isEmpty()) {
            showError(usernameLayout, usernameInput, getString(R.string.error_required));
            return;
        }
        if (username.contains(" ")) {
            showError(usernameLayout, usernameInput, getString(R.string.error_username_spaces));
            return;
        }
        if (repository.findByUsername(username) != null) {
            showError(usernameLayout, usernameInput, getString(R.string.error_username_taken));
            return;
        }

        // 2. Email : optionnel, mais s'il est rempli il doit avoir un format valide.
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(emailLayout, emailInput, getString(R.string.error_email_invalid));
            return;
        }

        // 3. Mot de passe : même règle de longueur que l'écran de connexion.
        if (password.length() < User.MIN_PASSWORD_LENGTH) {
            showError(passwordLayout, passwordInput,
                    getString(R.string.error_password_short, User.MIN_PASSWORD_LENGTH));
            return;
        }

        // 4. Confirmation : on compare le TEXTE avec equals(), jamais avec ==.
        if (!password.equals(confirm)) {
            showError(confirmLayout, confirmInput, getString(R.string.error_password_mismatch));
            return;
        }

        // Tout est valide : création du compte (le nom complet pourra être ajouté dans le Profil).
        repository.register(username, "", email, password);
        // Un nouveau compte ne doit pas hériter de la photo d'un ancien compte du même nom.
        ProfilePhotoStore.delete(this, username);
        Toast.makeText(this, R.string.register_success, Toast.LENGTH_LONG).show();
        finish(); // retour à l'écran de connexion
    }

    private void clearErrors() {
        usernameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);
    }

    /** Affiche le message sous le champ concerné et y place le curseur. */
    private static void showError(TextInputLayout layout, TextInputEditText input, String message) {
        layout.setError(message);
        input.requestFocus();
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
