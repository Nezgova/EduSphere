/*
 * Projet : EduSphere
 * Fichier : AccountTest.java
 * Description : Tests des comptes : changement du mot de passe et option « Rester
 *               connecté ». À lancer sur un émulateur ou un téléphone.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.Intent;
import android.widget.EditText;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.edusphere.auth.LoginActivity;
import com.example.edusphere.auth.SessionManager;
import com.example.edusphere.auth.UserRepository;
import com.example.edusphere.profile.ChangePasswordActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AccountTest {

    private static final String USER = "compte_test";

    private final Context context =
            InstrumentationRegistry.getInstrumentation().getTargetContext();
    private final UserRepository repository = UserRepository.getInstance(context);
    private final SessionManager session = new SessionManager(context);

    @Before
    public void creer_le_compte() {
        session.clear();
        repository.delete(USER);
        repository.register(USER, "", "", "ancien1");
    }

    @After
    public void nettoyer() {
        session.clear();
        repository.delete(USER);
    }

    @Test
    public void changer_le_mot_de_passe_depuis_l_ecran() {
        // Mot de passe actuel faux : rien ne change.
        submit("faux123", "nouveau1", "nouveau1", Lifecycle.State.RESUMED);
        assertNotNull(repository.checkLogin(USER, "ancien1"));
        // Confirmation différente : rien ne change.
        submit("ancien1", "nouveau1", "nouveau2", Lifecycle.State.RESUMED);
        assertNotNull(repository.checkLogin(USER, "ancien1"));
        // Tout est correct : l'écran se ferme, seul le nouveau mot de passe fonctionne.
        submit("ancien1", "nouveau1", "nouveau1", Lifecycle.State.DESTROYED);
        assertNull(repository.checkLogin(USER, "ancien1"));
        assertNotNull(repository.checkLogin(USER, "nouveau1"));
    }

    @Test
    public void le_mot_de_passe_n_est_pas_stocke_en_clair() {
        assertFalse(repository.findByUsername(USER).getPasswordHash().contains("ancien1"));
    }

    @Test
    public void la_connexion_est_sautee_si_l_utilisateur_est_reste_connecte() {
        session.remember(USER);
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void la_session_d_un_compte_supprime_est_oubliee() {
        session.remember(USER);
        repository.delete(USER);
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            assertEquals(Lifecycle.State.RESUMED, scenario.getState());
        }
        assertNull(session.getUsername());
    }

    /** Remplit l'écran, valide, puis vérifie s'il est resté ouvert (RESUMED) ou fermé (DESTROYED). */
    private void submit(String current, String password, String confirm, Lifecycle.State expected) {
        Intent intent = new Intent(context, ChangePasswordActivity.class)
                .putExtra(ChangePasswordActivity.EXTRA_USERNAME, USER);
        try (ActivityScenario<ChangePasswordActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(a -> {
                ((EditText) a.findViewById(R.id.password_current)).setText(current);
                ((EditText) a.findViewById(R.id.password_new)).setText(password);
                ((EditText) a.findViewById(R.id.password_confirm)).setText(confirm);
                a.findViewById(R.id.password_save).performClick();
                assertEquals(expected == Lifecycle.State.DESTROYED, a.isFinishing());
            });
        }
    }
}
