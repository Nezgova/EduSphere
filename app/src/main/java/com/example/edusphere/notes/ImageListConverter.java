/*
 * Projet : EduSphere
 * Fichier : ImageListConverter.java
 * Description : Convertisseur Room : une colonne ne peut pas contenir une liste,
 *               les liens des images sont donc enregistrés dans un seul texte
 *               (un lien par ligne).
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.text.TextUtils;

import androidx.room.TypeConverter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ImageListConverter {

    /** Liste → texte (à l'enregistrement). */
    @TypeConverter
    public static String listToText(List<String> uris) {
        return uris == null ? "" : TextUtils.join("\n", uris);
    }

    /** Texte → liste (à la lecture). */
    @TypeConverter
    public static List<String> textToList(String text) {
        if (text == null || text.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(text.split("\n")));
    }
}
