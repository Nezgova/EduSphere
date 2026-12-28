/*
 * Projet : EduSphere
 * Fichier : BaseActivity.java
 * Description : Classe mère des écrans Connexion, Inscription, Tableau de bord et
 *               Profil. Implémente une seule fois les méthodes du cycle de vie et
 *               écrit chaque passage dans Logcat (filtre : tag:CycleDeVie).
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Ordre des appels à retenir :
 * <pre>
 * Ouverture            : onCreate, onStart, onResume
 * Autre application    : onPause, onStop            (l'objet Activity reste en mémoire)
 * Retour dans l'app    : onRestart, onStart, onResume   (PAS de onCreate)
 * Rotation             : onPause, onStop, onDestroy, puis onCreate, onStart, onResume
 *                        sur un NOUVEL objet Activity
 * Fermeture (finish)   : onPause, onStop, onDestroy
 * </pre>
 * Chaque méthode redéfinie DOIT appeler super.onXxx(), sinon Android lève une
 * SuperNotCalledException.
 */
public abstract class BaseActivity extends AppCompatActivity {

    private static final String TAG = "CycleDeVie";

    /** Boîte de dialogue ouverte par showSafeDialog(), à fermer avant la destruction de l'écran. */
    private AlertDialog currentDialog;

    /** L'écran est créé. savedInstanceState n'est pas null si on revient d'une rotation. */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        log(savedInstanceState == null ? "onCreate (première ouverture)" : "onCreate (écran recréé)");
    }

    /** L'écran devient visible. */
    @Override
    protected void onStart() {
        super.onStart();
        log("onStart");
    }

    /** L'écran est au premier plan : l'utilisateur peut interagir. */
    @Override
    protected void onResume() {
        super.onResume();
        log("onResume");
    }

    /** L'écran perd le premier plan. Méthode à garder très courte : l'écran suivant attend. */
    @Override
    protected void onPause() {
        log("onPause");
        super.onPause();
    }

    /** L'écran n'est plus visible (autre application, autre écran, rotation ou fermeture). */
    @Override
    protected void onStop() {
        log("onStop");
        super.onStop();
    }

    /** L'écran était arrêté et va redevenir visible, sans repasser par onCreate(). */
    @Override
    protected void onRestart() {
        super.onRestart();
        log("onRestart");
    }

    /**
     * Android sauvegarde ici l'état de l'écran. Le texte des EditText qui ont un id
     * est sauvegardé automatiquement par super : c'est pourquoi la saisie survit à la rotation.
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        log("onSaveInstanceState");
    }

    /** Dernier appel : on libère ce qui est lié à cet écran. */
    @Override
    protected void onDestroy() {
        // isChangingConfigurations() distingue la rotation d'une vraie fermeture.
        log(isChangingConfigurations() ? "onDestroy (rotation)" : "onDestroy (fermeture)");
        // Une boîte de dialogue encore ouverte provoquerait une erreur « WindowLeaked ».
        if (currentDialog != null) {
            currentDialog.dismiss();
            currentDialog = null;
        }
        super.onDestroy();
    }

    /** Affiche une boîte de dialogue qui sera fermée automatiquement dans onDestroy(). */
    protected void showSafeDialog(AlertDialog.Builder builder) {
        currentDialog = builder.show();
    }

    /** getSimpleName() donne le nom de la classe fille : on sait quel écran parle. */
    private void log(String event) {
        Log.d(TAG, getClass().getSimpleName() + " : " + event);
    }
}
