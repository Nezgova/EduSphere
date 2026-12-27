/*
 * Projet : EduSphere
 * Fichier : Note.java
 * Description : Modèle d'une note personnelle (titre, contenu, date, images).
 *               Entité Room : chaque objet Note est une ligne de la table « note ».
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import java.util.ArrayList;
import java.util.List;

@Entity(tableName = "note")
@TypeConverters(ImageListConverter.class)
public class Note {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "titre")
    private String title;

    @ColumnInfo(name = "contenu")
    private String content;

    /** Date de dernière modification, en millisecondes. */
    @ColumnInfo(name = "date_modification")
    private long updatedAt;

    /** Liens des images jointes (enregistrés en texte par ImageListConverter). */
    @ColumnInfo(name = "images")
    private List<String> imageUris = new ArrayList<>();

    /** L'id est généré automatiquement par Room lors de l'insertion. */
    public Note(String title, String content, long updatedAt) {
        this.title = title;
        this.content = content;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public List<String> getImageUris() { return imageUris; }
    public void setImageUris(List<String> imageUris) { this.imageUris = imageUris; }
}
