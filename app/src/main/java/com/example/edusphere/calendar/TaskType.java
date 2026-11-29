/*
 * Projet : EduSphere
 * Fichier : TaskType.java
 * Description : Types possibles d'une tâche du planning (devoir, projet,
 *               séance, examen, autre) avec leur couleur d'affichage.
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import androidx.annotation.ColorRes;

import com.example.edusphere.R;

/** L'ordre des constantes suit le tableau R.array.task_types (Spinner du formulaire). */
public enum TaskType {
    DEVOIR(R.color.type_devoir),
    PROJET(R.color.type_projet),
    SEANCE(R.color.type_seance),
    EXAMEN(R.color.type_examen),
    AUTRE(R.color.type_autre);

    @ColorRes
    public final int colorRes;

    TaskType(@ColorRes int colorRes) {
        this.colorRes = colorRes;
    }

    /** Retourne le type correspondant à la position choisie dans le Spinner. */
    public static TaskType fromPosition(int position) {
        TaskType[] values = values();
        if (position < 0 || position >= values.length) {
            return AUTRE;
        }
        return values[position];
    }
}
