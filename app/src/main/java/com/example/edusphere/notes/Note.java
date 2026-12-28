/*
 * Projet : EduSphere
 * Fichier : Note.java
 * Description : Entité Room : chaque objet Note est une ligne de la table « note ».
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.ArrayList;
import java.util.Calendar;

@Entity(tableName = "note")
public class Note {

    // 0 = nouvelle note : Room génère l'id lors de l'insertion
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "titre")
    public String titre;

    @ColumnInfo(name = "contenu")
    public String contenu;

    // Date de la dernière modification, en millisecondes
    @ColumnInfo(name = "date_modification")
    public long dateModification;

    // Liens des images dans un seul texte, un lien par ligne
    @ColumnInfo(name = "images")
    public String images = "";

    public Note(String titre, String contenu, long dateModification) {
        this.titre = titre;
        this.contenu = contenu;
        this.dateModification = dateModification;
    }

    /** Transforme le texte « images » en liste de liens. */
    public ArrayList<String> listeImages() {
        ArrayList<String> liste = new ArrayList<>();
        for (String lien : images.split("\n")) {
            if (!lien.isEmpty()) {
                liste.add(lien);
            }
        }
        return liste;
    }

    /** Date sous la forme jour/mois/année. */
    public String dateTexte() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dateModification);
        int jour = c.get(Calendar.DAY_OF_MONTH);
        int mois = c.get(Calendar.MONTH) + 1; // les mois commencent à 0
        int annee = c.get(Calendar.YEAR);
        return jour + "/" + mois + "/" + annee;
    }

    /** Texte affiché par l'ArrayAdapter : le titre de la note. */
    @NonNull
    @Override
    public String toString() {
        return titre;
    }
}
