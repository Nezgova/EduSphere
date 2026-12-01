/*
 * Projet : EduSphere
 * Fichier : LoginActivity.java
 * Description : Écran de connexion (premier écran de l'application). Valide la
 *               saisie, vérifie l'identifiant et le mot de passe dans
 *               UserRepository, puis ouvre le Tableau de bord avec un Intent
 *               explicite en transmettant le nom d'utilisateur (putExtra).
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.example.edusphere.dashboard.DashboardActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    // Vues récupérées une seule fois dans onCreate() avec findViewById().
    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        // Marges pour ne pas passer sous la barre d'état / de navigation (comme les autres écrans).
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // 1. Récupération des composants grâce à leurs identifiants de la classe R.
        usernameLayout = findViewById(R.id.login_username_layout);
        passwordLayout = findViewById(R.id.login_password_layout);
        usernameInput = findViewById(R.id.login_username);
        passwordInput = findViewById(R.id.login_password);

        // 2. Gestion des clics.
        findViewById(R.id.login_button).setOnClickListener(v -> attemptLogin());

        // Intent explicite vers l'inscription. Pas de finish() : « Retour » revient ici.
        findViewById(R.id.login_go_register).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        findViewById(R.id.login_forgot).setOnClickListener(v -> showForgotPasswordDialog());

        // La connexion Google demande Firebase : prévue plus tard, seulement l'interface pour l'instant.
        findViewById(R.id.login_google).setOnClickListener(v ->
                Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show());
    }

    /** Valide les champs puis vérifie le compte. S'arrête au premier problème trouvé. */
    private void attemptLogin() {
        // Efface les erreurs d'une tentative précédente.
        usernameLayout.setError(null);
        passwordLayout.setError(null);

        // getText().toString().trim() : texte saisi, sans espaces autour.
        String username = textOf(usernameInput);
        String password = textOf(passwordInput);

        if (username.isEmpty()) {
            usernameLayout.setError(getString(R.string.error_required));
            usernameInput.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_required));
            passwordInput.requestFocus();
            return;
        }
        if (password.length() < User.MIN_PASSWORD_LENGTH) {
            passwordLayout.setError(getString(R.string.error_password_short, User.MIN_PASSWORD_LENGTH));
            passwordInput.requestFocus();
            return;
        }

        User user = UserRepository.getInstance().checkLogin(username, password);
        if (user == null) {
            Toast.makeText(this, R.string.login_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Connexion réussie : Intent explicite + transmission du nom d'utilisateur.
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        intent.putExtra(DashboardActivity.EXTRA_USERNAME, user.getUsername());
        startActivity(intent);
        // finish() retire la Connexion de la pile : « Retour » depuis le Tableau de bord ne revient pas ici.
        finish();
    }

    /** Boîte de dialogue d'information (pas encore de serveur pour réinitialiser le mot de passe). */
    private void showForgotPasswordDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.login_forgot_title)
                .setMessage(R.string.login_forgot_message)
                .setPositiveButton(R.string.dialog_ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /** Petit utilitaire : texte d'un champ, jamais null, sans espaces autour. */
    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
