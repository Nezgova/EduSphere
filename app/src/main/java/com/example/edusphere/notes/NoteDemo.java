/*
 * Projet : EduSphere
 * Fichier : NoteDemo.java
 * Description : Ajoute les 4 notes de démonstration si la table est vide.
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

public class NoteDemo {

    public static void ajouterSiVide(NoteDao dao) {
        if (dao.compter() > 0) {
            return;
        }
        long maintenant = System.currentTimeMillis();
        long unJour = 24 * 60 * 60 * 1000; // un jour en millisecondes

        dao.ajouter(new Note("Résumé — Réseaux",
                "Modèle OSI : 7 couches. TCP = fiable, UDP = rapide.", maintenant));
        dao.ajouter(new Note("Java : Exceptions",
                "try / catch / finally. Exceptions vérifiées vs non vérifiées.", maintenant - unJour));
        dao.ajouter(new Note("Bases de données — SQL",
                "SELECT, INSERT, UPDATE, DELETE. Jointures : INNER, LEFT, RIGHT.", maintenant - 3 * unJour));
        dao.ajouter(new Note("Idées pour le projet",
                "Ajouter des favoris et une recherche dans les notes.", maintenant - 7 * unJour));
    }
}
