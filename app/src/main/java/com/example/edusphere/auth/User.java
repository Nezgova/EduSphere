/*
 * Projet : EduSphere
 * Fichier : User.java
 * Description : Modèle (classe Java simple) représentant un utilisateur :
 *               nom d'utilisateur, nom complet, email et mot de passe.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

public class User {

    /** Longueur minimale du mot de passe, partagée par Connexion et Inscription. */
    public static final int MIN_PASSWORD_LENGTH = 6;

    // Le nom d'utilisateur sert d'identifiant : il ne change pas après l'inscription.
    private final String username;
    private String fullName;
    private String email;
    private String password;

    public User(String username, String fullName, String email, String password) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
    }

    public String getUsername() { return username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    /** Nom à afficher : le nom complet s'il est renseigné, sinon le nom d'utilisateur. */
    public String getDisplayName() {
        if (fullName != null && !fullName.isEmpty()) {
            return fullName;
        }
        return username;
    }
}
