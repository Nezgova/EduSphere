/*
 * Projet : EduSphere
 * Fichier : TaskAdapter.java
 * Description : ArrayAdapter personnalisé qui affiche les tâches du jour
 *               sélectionné dans la ListView du calendrier (item_task.xml).
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.edusphere.R;

import java.util.List;

public class TaskAdapter extends ArrayAdapter<Task> {

    private final String[] typeLabels;

    public TaskAdapter(Context context, List<Task> tasks) {
        super(context, 0, tasks);
        typeLabels = context.getResources().getStringArray(R.array.task_types);
    }

    /** Remplace le contenu de la liste puis rafraîchit l'affichage. */
    public void replaceAll(List<Task> tasks) {
        clear();
        addAll(tasks);
        notifyDataSetChanged();
    }

    /** Remplit une ligne (item_task.xml) avec la tâche située à {@code position}. */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View ligne = convertView;
        if (ligne == null) {
            ligne = LayoutInflater.from(getContext()).inflate(R.layout.item_task, parent, false);
        }

        Task task = getItem(position);

        View typeBar = ligne.findViewById(R.id.task_type_bar);
        TextView title = ligne.findViewById(R.id.task_title);
        TextView subtitle = ligne.findViewById(R.id.task_subtitle);
        ImageView reminderIcon = ligne.findViewById(R.id.task_reminder_icon);
        ImageButton more = ligne.findViewById(R.id.task_more);

        title.setText(task.getTitle());

        // « 14:00 · Séance » ou « 10:00 · Devoir · À rendre avant 23:59 »
        String text = DateFormats.time(task.getDateTimeMillis())
                + " · " + typeLabels[task.getType().ordinal()];
        if (task.hasDeadline()) {
            text += " · " + getContext().getString(R.string.task_due_at,
                    DateFormats.time(task.getDeadlineMillis()));
        }
        subtitle.setText(text);

        // Barre de couleur selon le type de la tâche.
        int color = ContextCompat.getColor(getContext(), task.getType().colorRes);
        typeBar.setBackgroundTintList(ColorStateList.valueOf(color));
        reminderIcon.setVisibility(task.hasReminder() ? View.VISIBLE : View.GONE);

        // Bouton « plus » : PopupMenu de l'écran Calendrier.
        more.setOnClickListener(v -> ((CalendarActivity) getContext()).showTaskPopup(v, task));

        return ligne;
    }
}
