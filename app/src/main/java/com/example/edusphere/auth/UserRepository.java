/*
 * Projet : EduSphere
 * Fichier : UserRepository.java
 * Description : Accès aux comptes utilisateurs pour les écrans Connexion,
 *               Inscription, Tableau de bord et Profil. Utilise le DAO Room : les
 *               comptes restent enregistrés après la fermeture de l'application.
 *               Le compte de démonstration est ajouté si la table est vide.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

import android.content.Context;

import com.example.edusphere.data.AppDataBase;

public final class UserRepository {

    private static UserRepository instance;

    private final UserDao dao;

    private UserRepository(Context context) {
        dao = AppDataBase.getInstance(context).userDao();
        if (dao.compter() == 0) {
            // Compte de démonstration pour tester sans s'inscrire.
            register("demo", "Étudiant Démo", "demo@edusphere.com", "123456");
        }
    }

    /** Patron Singleton : une seule instance partagée par tous les écrans. */
    public static synchronized UserRepository getInstance(Context context) {
        if (instance == null) {
            instance = new UserRepository(context);
        }
        return instance;
    }

    // ------------------------------------------------------------- lecture (Read)

    /**
     * Recherche par nom d'utilisateur, sans tenir compte des majuscules. Comparaison en
     * Java car SQLite ne sait pas ignorer la casse des lettres accentuées (« é » et « É »).
     * Retourne null si le compte n'existe pas.
     */
    public User findByUsername(String username) {
        for (User user : dao.consulter()) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    /** Retourne l'utilisateur si le couple identifiant / mot de passe est correct, sinon null. */
    public User checkLogin(String username, String password) {
        User user = findByUsername(username);
        if (user != null && PasswordHasher.matches(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    // ----------------------------------------------------------- écriture (C, U, D)

    /** Ajoute un compte. Retourne false si le nom d'utilisateur est déjà pris. */
    public boolean register(String username, String fullName, String email, String password) {
        if (findByUsername(username) != null) {
            return false;
        }
        dao.ajouter(new User(username, fullName, email, PasswordHasher.hash(password)));
        return true;
    }

    /** Met à jour le nom complet et l'email. Retourne false si l'utilisateur n'existe pas. */
    public boolean update(String username, String fullName, String email) {
        User user = findByUsername(username);
        if (user == null) {
            return false;
        }
        user.setFullName(fullName);
        user.setEmail(email);
        return dao.modifier(user) > 0;
    }

    /** Remplace le mot de passe. Retourne false si l'utilisateur n'existe pas. */
    public boolean changePassword(String username, String newPassword) {
        User user = findByUsername(username);
        if (user == null) {
            return false;
        }
        user.setPasswordHash(PasswordHasher.hash(newPassword));
        return dao.modifier(user) > 0;
    }

    /** Supprime le compte. Retourne true si un compte a bien été supprimé. */
    public boolean delete(String username) {
        User user = findByUsername(username);
        return user != null && dao.supprimer(user) > 0;
    }
}
