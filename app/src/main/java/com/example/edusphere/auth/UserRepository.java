/*
 * Projet : EduSphere
 * Fichier : UserRepository.java
 * Description : Stockage en mémoire des comptes utilisateurs (même principe que
 *               TaskRepository du module Calendrier). Une seule instance est
 *               partagée par Connexion, Inscription, Tableau de bord et Profil.
 *               Les données sont perdues à la fermeture de l'application ; elles
 *               seront déplacées dans la base de données (SQLite / Room) lors de
 *               l'étape « persistance » sans changer les méthodes publiques.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

import java.util.ArrayList;
import java.util.List;

public final class UserRepository {

    private static UserRepository instance;

    private final List<User> users = new ArrayList<>();

    private UserRepository() {
        // Compte de démonstration pour tester sans s'inscrire.
        users.add(new User("demo", "Étudiant Démo", "demo@edusphere.com", "123456"));
    }

    /** Patron Singleton : toujours la même liste, quel que soit l'écran appelant. */
    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    // ------------------------------------------------------------- lecture (Read)

    /** Recherche par nom d'utilisateur (sans tenir compte des majuscules). Retourne null si absent. */
    public User findByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    /** Retourne l'utilisateur si le couple identifiant / mot de passe est correct, sinon null. */
    public User checkLogin(String username, String password) {
        User user = findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    // ----------------------------------------------------------- écriture (C, U, D)

    /** Ajoute un compte. Retourne false si le nom d'utilisateur est déjà pris. */
    public boolean register(User user) {
        if (findByUsername(user.getUsername()) != null) {
            return false;
        }
        users.add(user);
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
        return true;
    }

    /** Supprime le compte. Retourne true si un compte a bien été supprimé. */
    public boolean delete(String username) {
        User user = findByUsername(username);
        return user != null && users.remove(user);
    }
}
