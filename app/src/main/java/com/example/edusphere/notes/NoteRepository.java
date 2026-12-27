/*
 * Projet : EduSphere
 * Fichier : NoteRepository.java
 * Description : Accès aux notes pour les écrans (Liste, Formulaire, Détails,
 *               Dashboard). Utilise le DAO Room : les notes restent enregistrées
 *               après la fermeture de l'application. Des notes de démonstration
 *               sont ajoutées si la table est vide.
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.content.Context;

import com.example.edusphere.data.AppDataBase;

import java.util.ArrayList;
import java.util.List;

public final class NoteRepository {

    private static NoteRepository instance;

    private final NoteDao dao;

    private NoteRepository(Context context) {
        dao = AppDataBase.getInstance(context).noteDao();
        if (dao.compter() == 0) {
            addDemoNotes();
        }
    }

    /** Une seule instance partagée par tous les écrans. */
    public static synchronized NoteRepository getInstance(Context context) {
        if (instance == null) {
            instance = new NoteRepository(context);
        }
        return instance;
    }

    // ------------------------------------------------------------ lecture

    public List<Note> getAll() {
        return dao.consulter();
    }

    public int count() {
        return dao.compter();
    }

    public Note getById(int id) {
        return dao.trouverParId(id);
    }

    /**
     * Notes dont le titre ou le contenu contient le texte cherché. Filtre en Java
     * car LIKE (SQLite) distingue les majuscules accentuées (« é » et « É »).
     */
    public List<Note> search(String text) {
        String q = text.toLowerCase();
        List<Note> result = new ArrayList<>();
        for (Note n : getAll()) {
            if (n.getTitle().toLowerCase().contains(q)
                    || n.getContent().toLowerCase().contains(q)) {
                result.add(n);
            }
        }
        return result;
    }

    // ------------------------------------------------------- modification

    public void add(String title, String content, List<String> imageUris) {
        Note note = new Note(title, content, System.currentTimeMillis());
        note.setImageUris(imageUris);
        dao.ajouter(note);
    }

    public void update(Note note, String title, String content, List<String> imageUris) {
        note.setTitle(title);
        note.setContent(content);
        note.setImageUris(imageUris);
        note.setUpdatedAt(System.currentTimeMillis());
        dao.modifier(note);
    }

    public void delete(Note note) {
        dao.supprimer(note);
    }

    // -------------------------------------------- données de démonstration

    private void addDemoNotes() {
        long now = System.currentTimeMillis();
        long day = 24L * 60 * 60 * 1000;

        dao.ajouter(new Note("Résumé — Réseaux",
                "Modèle OSI : 7 couches. TCP = fiable, UDP = rapide.", now));
        dao.ajouter(new Note("Java : Exceptions",
                "try / catch / finally. Exceptions vérifiées vs non vérifiées.", now - day));
        dao.ajouter(new Note("Bases de données — SQL",
                "SELECT, INSERT, UPDATE, DELETE. Jointures : INNER, LEFT, RIGHT.", now - 3 * day));
        dao.ajouter(new Note("Idées pour le projet",
                "Ajouter des favoris et une recherche dans les notes.", now - 7 * day));
    }
}
