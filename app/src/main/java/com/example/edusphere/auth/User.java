/*
 * Projet : EduSphere
 * Fichier : User.java
 * Description : Entité Room (table « users ») représentant un compte : nom
 *               d'utilisateur, nom complet, email et empreinte du mot de passe.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    /** Longueur minimale du mot de passe, partagée par Connexion et Inscription. */
    public static final int MIN_PASSWORD_LENGTH = 6;

    // Le nom d'utilisateur sert d'identifiant : il ne change pas après l'inscription.
    @PrimaryKey
    @NonNull
    private final String username;
    @NonNull
    private String fullName;
    @NonNull
    private String email;
    /** Empreinte calculée par PasswordHasher : le mot de passe en clair n'est jamais stocké. */
    @NonNull
    private String passwordHash;

    public User(@NonNull String username, @NonNull String fullName, @NonNull String email,
                @NonNull String passwordHash) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    @NonNull
    public String getUsername() { return username; }

    @NonNull
    public String getFullName() { return fullName; }
    public void setFullName(@NonNull String fullName) { this.fullName = fullName; }

    @NonNull
    public String getEmail() { return email; }
    public void setEmail(@NonNull String email) { this.email = email; }

    @NonNull
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(@NonNull String passwordHash) { this.passwordHash = passwordHash; }

    /** Nom à afficher : le nom complet s'il est renseigné, sinon le nom d'utilisateur. */
    public String getDisplayName() {
        if (!fullName.isEmpty()) {
            return fullName;
        }
        return username;
    }
}
