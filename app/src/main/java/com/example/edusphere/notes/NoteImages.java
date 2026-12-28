/*
 * Projet : EduSphere
 * Fichier : NoteImages.java
 * Description : Affiche une image de note (item_note_image.xml) dans une zone de l'écran.
 *               Utilisé par le formulaire et par l'écran de détails.
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.app.Activity;
import android.net.Uri;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.example.edusphere.R;

public class NoteImages {

    /** Ajoute l'image dans la zone et retourne son ImageView. */
    public static ImageView ajouter(Activity activity, LinearLayout zone, String lien) {
        ImageView image = (ImageView) activity.getLayoutInflater()
                .inflate(R.layout.item_note_image, zone, false);
        try {
            image.setImageURI(Uri.parse(lien));
        } catch (SecurityException e) {
            // L'image n'est plus accessible : le cadre reste vide
            image.setImageDrawable(null);
        }
        zone.addView(image);
        return image;
    }
}
