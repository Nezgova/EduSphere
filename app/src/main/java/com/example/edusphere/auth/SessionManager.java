/*
 * Projet : EduSphere
 * Fichier : SessionManager.java
 * Description : Retient l'utilisateur connecté dans les SharedPreferences (petit
 *               fichier clé / valeur) pour rouvrir l'application directement sur le
 *               Tableau de bord. Seul le nom d'utilisateur est enregistré, jamais
 *               le mot de passe.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

public final class SessionManager {

    private static final String FILE = "session";
    private static final String KEY_USERNAME = "username";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        // MODE_PRIVATE : fichier lisible uniquement par cette application.
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** Appelée après une connexion réussie avec « Rester connecté ». */
    public void remember(String username) {
        preferences.edit().putString(KEY_USERNAME, username).apply();
    }

    /** Nom de l'utilisateur resté connecté, ou null. */
    @Nullable
    public String getUsername() {
        return preferences.getString(KEY_USERNAME, null);
    }

    /** Appelée à la déconnexion et à la suppression du compte. */
    public void clear() {
        preferences.edit().remove(KEY_USERNAME).apply();
    }
}
