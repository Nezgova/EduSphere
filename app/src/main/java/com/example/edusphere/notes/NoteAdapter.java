/*
 * Projet : EduSphere
 * Fichier : NoteAdapter.java
 * Description : Adapter qui affiche chaque note (item_note.xml) dans la ListView.
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.edusphere.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoteAdapter extends ArrayAdapter<Note> {

    /** Appelé quand on touche le bouton ⋮ d'une note (pour le PopupMenu). */
    public interface OnNoteMenuClickListener {
        void onMenuClick(View anchor, Note note);
    }

    private final OnNoteMenuClickListener menuListener;

    public NoteAdapter(@NonNull Context context, @NonNull List<Note> notes,
                       OnNoteMenuClickListener menuListener) {
        super(context, 0, notes);
        this.menuListener = menuListener;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        // Réutiliser une ligne déjà créée si possible (plus rapide)
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_note, parent, false);
        }

        Note note = getItem(position);
        if (note == null) {
            return row;
        }

        TextView title = row.findViewById(R.id.note_title);
        TextView subtitle = row.findViewById(R.id.note_subtitle);
        ImageButton more = row.findViewById(R.id.note_more);

        title.setText(note.getTitle());

        String date = formatDate(note.getUpdatedAt());
        int images = note.getImageUris().size();
        if (images > 0) {
            subtitle.setText(getContext().getString(R.string.notes_subtitle_images, date, images));
        } else {
            subtitle.setText(getContext().getString(R.string.notes_subtitle_text, date));
        }

        more.setOnClickListener(v -> {
            if (menuListener != null) {
                menuListener.onMenuClick(v, note);
            }
        });

        return row;
    }

    /** "Aujourd'hui", "Hier" ou une date comme "14 janv. 2027". */
    private String formatDate(long millis) {
        Calendar note = Calendar.getInstance();
        note.setTimeInMillis(millis);
        Calendar today = Calendar.getInstance();

        if (isSameDay(note, today)) {
            return getContext().getString(R.string.notes_today);
        }
        today.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(note, today)) {
            return getContext().getString(R.string.notes_yesterday);
        }
        return new SimpleDateFormat("d MMM yyyy", Locale.FRENCH).format(new Date(millis));
    }

    private static boolean isSameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}