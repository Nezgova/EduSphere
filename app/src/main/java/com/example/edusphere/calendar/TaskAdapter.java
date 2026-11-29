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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.edusphere.R;

import java.util.List;

public class TaskAdapter extends ArrayAdapter<Task> {

    /** Appelé quand l'utilisateur touche le bouton « ⋮ » d'une ligne. */
    public interface OnMoreClickListener {
        void onMoreClick(View anchor, Task task);
    }

    private final String[] typeLabels;
    private OnMoreClickListener moreClickListener;

    public TaskAdapter(@NonNull Context context, @NonNull List<Task> tasks) {
        super(context, 0, tasks);
        typeLabels = context.getResources().getStringArray(R.array.task_types);
    }

    public void setOnMoreClickListener(OnMoreClickListener listener) {
        this.moreClickListener = listener;
    }

    /** Remplace le contenu de la liste puis rafraîchit l'affichage. */
    public void replaceAll(List<Task> tasks) {
        clear();
        addAll(tasks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_task, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Task task = getItem(position);
        if (task == null) {
            return convertView;
        }

        holder.title.setText(task.getTitle());

        // « 14:00 · Séance » ou « 10:00 · Devoir · À rendre avant 23:59 »
        StringBuilder sub = new StringBuilder(DateFormats.time(task.getDateTimeMillis()))
                .append(" · ").append(typeLabels[task.getType().ordinal()]);
        if (task.hasDeadline()) {
            sub.append(" · ").append(getContext().getString(R.string.task_due_at,
                    DateFormats.time(task.getDeadlineMillis())));
        }
        holder.subtitle.setText(sub);

        int color = ContextCompat.getColor(getContext(), task.getType().colorRes);
        holder.typeBar.setBackgroundTintList(ColorStateList.valueOf(color));
        holder.reminderIcon.setVisibility(task.hasReminder() ? View.VISIBLE : View.GONE);

        holder.more.setOnClickListener(v -> {
            if (moreClickListener != null) {
                moreClickListener.onMoreClick(v, task);
            }
        });
        return convertView;
    }

    private static final class ViewHolder {
        final View typeBar;
        final TextView title;
        final TextView subtitle;
        final ImageView reminderIcon;
        final ImageButton more;

        ViewHolder(View root) {
            typeBar = root.findViewById(R.id.task_type_bar);
            title = root.findViewById(R.id.task_title);
            subtitle = root.findViewById(R.id.task_subtitle);
            reminderIcon = root.findViewById(R.id.task_reminder_icon);
            more = root.findViewById(R.id.task_more);
        }
    }
}
