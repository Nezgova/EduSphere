/*
 * Projet : EduSphere
 * Fichier : DateFormats.java
 * Description : Fonctions utilitaires de formatage des dates/heures en français
 *               pour le module Calendrier.
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateFormats {

    private static final Locale FR = Locale.FRENCH;

    private DateFormats() { }

    /** « Novembre 2026 » */
    public static String monthYear(Calendar c) {
        return capitalize(new SimpleDateFormat("MMMM yyyy", FR).format(c.getTime()));
    }

    /** « 29 novembre » */
    public static String dayMonth(Calendar c) {
        return new SimpleDateFormat("d MMMM", FR).format(c.getTime());
    }

    /** « Dimanche 29 novembre 2026 » */
    public static String fullDay(Calendar c) {
        return capitalize(new SimpleDateFormat("EEEE d MMMM yyyy", FR).format(c.getTime()));
    }

    /** « 29 nov. 2026 » (champ Date du formulaire, comme la maquette) */
    public static String shortDate(long millis) {
        return new SimpleDateFormat("d MMM yyyy", FR).format(new Date(millis));
    }

    /** « 14:00 » */
    public static String time(long millis) {
        return new SimpleDateFormat("HH:mm", FR).format(new Date(millis));
    }

    /** « 29 nov. 2026 · 14:00 » */
    public static String dateTime(long millis) {
        return shortDate(millis) + " · " + time(millis);
    }

    /** Copie d'un Calendar remise à minuit (début de journée). */
    public static Calendar startOfDay(Calendar c) {
        Calendar copy = (Calendar) c.clone();
        copy.set(Calendar.HOUR_OF_DAY, 0);
        copy.set(Calendar.MINUTE, 0);
        copy.set(Calendar.SECOND, 0);
        copy.set(Calendar.MILLISECOND, 0);
        return copy;
    }

    public static boolean sameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        return s.substring(0, 1).toUpperCase(FR) + s.substring(1);
    }
}
