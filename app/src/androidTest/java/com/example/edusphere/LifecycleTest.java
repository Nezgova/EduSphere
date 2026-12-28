/*
 * Projet : EduSphere
 * Fichier : LifecycleTest.java
 * Description : Tests du cycle de vie et de la photo de profil, à lancer sur un
 *               émulateur ou un téléphone (clic droit > Run 'LifecycleTest').
 *               recreate() reproduit une rotation ; moveToState(CREATED) reproduit
 *               le passage à une autre application (onPause puis onStop).
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.edusphere.auth.LoginActivity;
import com.example.edusphere.auth.SessionManager;
import com.example.edusphere.dashboard.DashboardActivity;
import com.example.edusphere.focus.FocusActivity;
import com.example.edusphere.profile.ProfileActivity;
import com.example.edusphere.profile.ProfilePhotoStore;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class LifecycleTest {

    private final Context context =
            InstrumentationRegistry.getInstrumentation().getTargetContext();

    /** Sans session retenue, la Connexion s'affiche au lieu d'ouvrir le Tableau de bord. */
    @Before
    public void oublier_la_session() {
        new SessionManager(context).clear();
    }

    @Test
    public void connexion_garde_la_saisie_apres_rotation() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            scenario.onActivity(a -> ((EditText) a.findViewById(R.id.login_username)).setText("sara"));
            scenario.recreate();
            scenario.onActivity(a -> assertEquals("sara", textOf(a, R.id.login_username)));
        }
    }

    @Test
    public void profil_garde_la_saisie_apres_autre_application_et_rotation() {
        Intent intent = new Intent(context, ProfileActivity.class)
                .putExtra(ProfileActivity.EXTRA_USERNAME, "demo");
        try (ActivityScenario<ProfileActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(a -> ((EditText) a.findViewById(R.id.profile_full_name)).setText("Nom modifié"));
            scenario.moveToState(Lifecycle.State.CREATED);  // autre application
            scenario.moveToState(Lifecycle.State.RESUMED);  // retour
            scenario.onActivity(a -> assertEquals("Nom modifié", textOf(a, R.id.profile_full_name)));
            scenario.recreate();
            scenario.onActivity(a -> assertEquals("Nom modifié", textOf(a, R.id.profile_full_name)));
        }
    }

    @Test
    public void tableau_de_bord_survit_a_la_rotation_avec_un_dialogue_ouvert() {
        Intent intent = new Intent(context, DashboardActivity.class)
                .putExtra(DashboardActivity.EXTRA_USERNAME, "demo");
        try (ActivityScenario<DashboardActivity> scenario = ActivityScenario.launch(intent)) {
            CharSequence[] title = new CharSequence[1];
            scenario.onActivity(a -> {
                title[0] = a.getTitle();
                // Ouvre « Se déconnecter ? » comme si l'utilisateur touchait le menu.
                Toolbar toolbar = a.findViewById(R.id.dashboard_toolbar);
                assertTrue(toolbar.getMenu().performIdentifierAction(R.id.action_logout, 0));
            });
            scenario.recreate();
            scenario.onActivity(a -> assertEquals(title[0], a.getTitle()));
        }
    }

    @Test
    public void focus_continue_la_session_apres_rotation() {
        try (ActivityScenario<FocusActivity> scenario = ActivityScenario.launch(FocusActivity.class)) {
            scenario.onActivity(a -> {
                a.findViewById(R.id.chip45).performClick();
                a.findViewById(R.id.btnStart).performClick();
            });
            scenario.recreate();
            scenario.onActivity(a -> {
                assertEquals(View.VISIBLE, a.findViewById(R.id.layoutSession).getVisibility());
                String time = textOf(a, R.id.tvTimer);
                assertTrue("Temps restant : " + time, time.startsWith("44") || time.startsWith("45"));
                a.findViewById(R.id.btnPauseResume).performClick(); // pause
            });
            String[] paused = new String[1];
            scenario.onActivity(a -> paused[0] = textOf(a, R.id.tvTimer));
            scenario.recreate();
            scenario.onActivity(a -> {
                assertEquals(paused[0], textOf(a, R.id.tvTimer));
                assertEquals(a.getString(R.string.focus_paused), textOf(a, R.id.tvStatus));
            });
        }
    }

    @Test
    public void photo_enregistree_en_carre_puis_supprimee() throws Exception {
        String user = "test/photo"; // « / » : le nom de fichier doit rester valide
        File source = new File(context.getCacheDir(), "source.jpg");
        Bitmap image = Bitmap.createBitmap(1600, 1200, Bitmap.Config.ARGB_8888);
        image.eraseColor(Color.RED);
        try (OutputStream out = new FileOutputStream(source)) {
            image.compress(Bitmap.CompressFormat.JPEG, 90, out);
        }

        BlockingQueue<Boolean> saved = new ArrayBlockingQueue<>(1);
        ProfilePhotoStore.save(context, Uri.fromFile(source), user, saved::add);
        assertEquals(Boolean.TRUE, saved.poll(30, TimeUnit.SECONDS));
        Bitmap photo = load(user);
        assertNotNull(photo);
        assertEquals(512, photo.getWidth());
        assertEquals(512, photo.getHeight());

        // Un fichier qui n'est pas une image est refusé et l'ancienne photo est conservée.
        try (OutputStream out = new FileOutputStream(source)) {
            out.write("pas une image".getBytes());
        }
        ProfilePhotoStore.save(context, Uri.fromFile(source), user, saved::add);
        assertEquals(Boolean.FALSE, saved.poll(30, TimeUnit.SECONDS));
        assertNotNull(load(user));

        ProfilePhotoStore.delete(context, user);
        assertNull(load(user));
    }

    /** Attend le résultat de load() ; retourne null si aucune photo n'est enregistrée. */
    private Bitmap load(String user) throws InterruptedException {
        BlockingQueue<Bitmap[]> loaded = new ArrayBlockingQueue<>(1);
        ProfilePhotoStore.load(context, user, photo -> loaded.add(new Bitmap[]{photo}));
        Bitmap[] result = loaded.poll(30, TimeUnit.SECONDS);
        assertNotNull("load() n'a pas répondu", result);
        return result[0];
    }

    private static String textOf(Activity activity, int id) {
        return ((TextView) activity.findViewById(id)).getText().toString();
    }
}
