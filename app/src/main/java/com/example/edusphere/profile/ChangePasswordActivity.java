/*
 * Projet : EduSphere
 * Fichier : ChangePasswordActivity.java
 * Description : Écran « Changer le mot de passe », ouvert depuis le Profil. Vérifie
 *               le mot de passe actuel, puis la longueur et la confirmation du nouveau.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.profile;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.BaseActivity;
import com.example.edusphere.R;
import com.example.edusphere.navigation.BottomNav;
import com.example.edusphere.auth.User;
import com.example.edusphere.auth.UserRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ChangePasswordActivity extends BaseActivity {

    /** Clé de la donnée transmise par le Profil (nom d'utilisateur). */
    public static final String EXTRA_USERNAME = "com.example.edusphere.profile.PASSWORD_USERNAME";

    private String username;
    private TextInputLayout currentLayout;
    private TextInputLayout newLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText currentInput;
    private TextInputEditText newInput;
    private TextInputEditText confirmInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_change_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.password_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime()); // ime = clavier
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.password_toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        BottomNav.setup(this, null);

        username = getIntent().getStringExtra(EXTRA_USERNAME);
        currentLayout = findViewById(R.id.password_current_layout);
        newLayout = findViewById(R.id.password_new_layout);
        confirmLayout = findViewById(R.id.password_confirm_layout);
        currentInput = findViewById(R.id.password_current);
        newInput = findViewById(R.id.password_new);
        confirmInput = findViewById(R.id.password_confirm);

        findViewById(R.id.password_save).setOnClickListener(v -> attemptChange());
    }

    /** Valide les trois champs, s'arrête au premier problème, puis enregistre. */
    private void attemptChange() {
        currentLayout.setError(null);
        newLayout.setError(null);
        confirmLayout.setError(null);

        String current = textOf(currentInput);
        String password = textOf(newInput);
        String confirm = textOf(confirmInput);
        UserRepository repository = UserRepository.getInstance(this);

        // 1. L'utilisateur doit prouver qu'il connaît le mot de passe actuel.
        if (current.isEmpty()) {
            showError(currentLayout, currentInput, getString(R.string.error_required));
            return;
        }
        if (repository.checkLogin(username, current) == null) {
            showError(currentLayout, currentInput, getString(R.string.error_password_current));
            return;
        }

        // 2. Nouveau mot de passe : même règle de longueur que l'inscription, et différent de l'ancien.
        if (password.length() < User.MIN_PASSWORD_LENGTH) {
            showError(newLayout, newInput,
                    getString(R.string.error_password_short, User.MIN_PASSWORD_LENGTH));
            return;
        }
        if (password.equals(current)) {
            showError(newLayout, newInput, getString(R.string.error_password_same));
            return;
        }

        // 3. Confirmation.
        if (!password.equals(confirm)) {
            showError(confirmLayout, confirmInput, getString(R.string.error_password_mismatch));
            return;
        }

        repository.changePassword(username, password);
        Toast.makeText(this, R.string.password_changed, Toast.LENGTH_SHORT).show();
        finish(); // retour au Profil
    }

    /** Affiche le message sous le champ concerné et y place le curseur. */
    private static void showError(TextInputLayout layout, TextInputEditText input, String message) {
        layout.setError(message);
        input.requestFocus();
    }

    /** trim() comme à la Connexion et à l'Inscription, pour comparer les mêmes textes. */
    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
