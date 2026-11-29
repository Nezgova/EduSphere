/*
 * Projet : EduSphere
 * Fichier : NoteRepository.java
 * Description : Liste des notes en mémoire (données fictives pour le TP).
 *               Sera remplacée plus tard par une base de données.
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import java.util.ArrayList;
import java.util.List;

public final class NoteRepository {

    private static NoteRepository instance;

    private final List<Note> notes = new ArrayList<>();
    private int nextId = 1;

    private NoteRepository() {
        addDemoNotes();
    }

    /** Une seule liste partagée par tous les écrans des Notes. */
    public static synchronized NoteRepository getInstance() {
        if (instance == null) {
            instance = new NoteRepository();
        }
        return instance;
    }

    // ------------------------------------------------------------ lecture

    public List<Note> getAll() {
        return new ArrayList<>(notes);
    }

    public Note getById(int id) {
        for (Note n : notes) {
            if (n.getId() == id) {
                return n;
            }
        }
        return null;
    }

    /** Notes dont le titre ou le contenu contient le texte cherché. */
    public List<Note> search(String text) {
        String q = text.toLowerCase();
        List<Note> result = new ArrayList<>();
        for (Note n : notes) {
            if (n.getTitle().toLowerCase().contains(q)
                    || n.getContent().toLowerCase().contains(q)) {
                result.add(n);
            }
        }
        return result;
    }

    // ------------------------------------------------------- modification

    public Note add(String title, String content) {
        Note note = new Note(nextId++, title, content, System.currentTimeMillis());
        notes.add(0, note); // la plus récente en haut
        return note;
    }

    public void update(Note note, String title, String content) {
        note.setTitle(title);
        note.setContent(content);
        note.setUpdatedAt(System.currentTimeMillis());
    }

    public void delete(Note note) {
        notes.remove(note);
    }

    // ------------------------------------------------- données fictives

    private void addDemoNotes() {
        long now = System.currentTimeMillis();
        long day = 24L * 60 * 60 * 1000;

        notes.add(new Note(nextId++, "Résumé — Réseaux",
                "Modèle OSI : 7 couches. TCP = fiable, UDP = rapide.", now));
        notes.add(new Note(nextId++, "Java : Exceptions",
                "try / catch / finally. Exceptions vérifiées vs non vérifiées.", now - day));
        notes.add(new Note(nextId++, "Bases de données — SQL",
                "SELECT, INSERT, UPDATE, DELETE. Jointures : INNER, LEFT, RIGHT.", now - 3 * day));
        notes.add(new Note(nextId++, "Idées pour le projet",
                "Ajouter des favoris et une recherche dans les notes.", now - 7 * day));
    }
}