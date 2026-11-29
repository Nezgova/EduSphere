/*
 * Projet : EduSphere
 * Fichier : Note.java
 * Description : Modèle d'une note personnelle (titre, contenu, date, images).
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import java.util.ArrayList;
import java.util.List;

public class Note {

    private final int id;
    private String title;
    private String content;
    private long updatedAt;                              // date de dernière modification
    private final List<String> imageUris = new ArrayList<>(); // liens des images jointes

    public Note(int id, String title, String content, long updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public List<String> getImageUris() { return imageUris; }
}