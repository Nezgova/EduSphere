/*
 * Projet : EduSphere
 * Fichier : CalendarFragment.java
 * Description : Écran Calendrier / Planning. Affiche une vue Mois, Semaine ou
 *               Jour, marque les jours qui contiennent des tâches, liste les
 *               événements du jour sélectionné (ListView + ArrayAdapter) et
 *               permet d'ajouter, consulter, modifier et supprimer une tâche.
 * Responsable(s) :
 * - Mohamed Nezhari
 */
package com.example.edusphere.calendar;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.RadioGroup;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import com.example.edusphere.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarFragment extends Fragment {

    private static final int MODE_MONTH = 0;
    private static final int MODE_WEEK = 1;
    private static final int MODE_DAY = 2;

    private static final String STATE_SELECTED = "state_selected_day";
    private static final String STATE_MODE = "state_mode";

    /** Lundi en premier, comme la maquette (L M M J V S D). */
    private static final String[] WEEK_LABELS = {"L", "M", "M", "J", "V", "S", "D"};

    private final TaskRepository repository = TaskRepository.getInstance();

    /** Jour actuellement sélectionné (toujours à minuit). */
    private Calendar selectedDay;
    private int mode = MODE_MONTH;

    private TextView periodTitle;
    private TableLayout table;
    private TextView eventsTitle;
    private TextView emptyView;
    private TaskAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Restaure la sélection après une rotation de l'écran.
        selectedDay = DateFormats.startOfDay(Calendar.getInstance());
        if (savedInstanceState != null) {
            selectedDay.setTimeInMillis(savedInstanceState.getLong(STATE_SELECTED,
                    selectedDay.getTimeInMillis()));
            mode = savedInstanceState.getInt(STATE_MODE, MODE_MONTH);
        }

        periodTitle = view.findViewById(R.id.calendar_period_title);
        table = view.findViewById(R.id.calendar_table);
        eventsTitle = view.findViewById(R.id.calendar_events_title);
        emptyView = view.findViewById(R.id.calendar_empty);

        setupModeSelector(view);
        setupNavigation(view);
        setupEventList(view);
        setupMenu();

        FloatingActionButton fab = view.findViewById(R.id.calendar_fab_add);
        fab.setOnClickListener(v -> openTaskForm(null));
    }

    /** Rafraîchit à chaque retour sur l'écran (après ajout/modification/suppression). */
    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedDay != null) {
            outState.putLong(STATE_SELECTED, selectedDay.getTimeInMillis());
        }
        outState.putInt(STATE_MODE, mode);
    }

    // ------------------------------------------------------------ mise en place

    private void setupModeSelector(View root) {
        RadioGroup group = root.findViewById(R.id.calendar_mode_group);
        int checkedId = mode == MODE_WEEK ? R.id.mode_week
                : mode == MODE_DAY ? R.id.mode_day : R.id.mode_month;
        group.check(checkedId);
        group.setOnCheckedChangeListener((g, id) -> {
            if (id == R.id.mode_week) {
                mode = MODE_WEEK;
            } else if (id == R.id.mode_day) {
                mode = MODE_DAY;
            } else {
                mode = MODE_MONTH;
            }
            refresh();
        });
    }

    private void setupNavigation(View root) {
        ImageButton prev = root.findViewById(R.id.calendar_prev);
        ImageButton next = root.findViewById(R.id.calendar_next);
        prev.setOnClickListener(v -> movePeriod(-1));
        next.setOnClickListener(v -> movePeriod(1));
    }

    private void setupEventList(View root) {
        ListView listView = root.findViewById(R.id.calendar_event_list);
        adapter = new TaskAdapter(requireContext(), new ArrayList<>());
        listView.setAdapter(adapter);

        // Clic simple : détails de la tâche.
        listView.setOnItemClickListener((parent, v, position, id) ->
                openTaskDetails(adapter.getItem(position)));

        // Appui long ou bouton « ⋮ » : PopupMenu Détails / Modifier / Supprimer.
        listView.setOnItemLongClickListener((parent, v, position, id) -> {
            showTaskPopup(v, adapter.getItem(position));
            return true;
        });
        adapter.setOnMoreClickListener(this::showTaskPopup);
    }

    /** Options Menu ajouté à la Toolbar de l'activité hôte. */
    private void setupMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu_calendar, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.action_today) {
                    selectedDay = DateFormats.startOfDay(Calendar.getInstance());
                    refresh();
                    return true;
                } else if (id == R.id.action_add_task) {
                    openTaskForm(null);
                    return true;
                } else if (id == R.id.action_upcoming) {
                    showUpcomingDialog();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    // ------------------------------------------------------------ affichage

    /** Redessine tout : titre de la période, grille des jours et liste. */
    private void refresh() {
        if (getView() == null) {
            return;
        }
        buildGrid();
        updateEventList();
    }

    private void buildGrid() {
        table.removeAllViews();

        if (mode == MODE_DAY) {
            // Vue Jour : pas de grille, seulement la liste détaillée du jour.
            periodTitle.setText(DateFormats.fullDay(selectedDay));
            table.setVisibility(View.GONE);
            return;
        }
        table.setVisibility(View.VISIBLE);
        periodTitle.setText(DateFormats.monthYear(selectedDay));
        table.addView(buildWeekHeaderRow());

        Calendar cursor;
        int weeks;
        if (mode == MODE_WEEK) {
            cursor = firstDayOfWeek(selectedDay);
            weeks = 1;
        } else {
            Calendar firstOfMonth = (Calendar) selectedDay.clone();
            firstOfMonth.set(Calendar.DAY_OF_MONTH, 1);
            cursor = firstDayOfWeek(firstOfMonth);
            int leading = daysBetweenMondayAnd(firstOfMonth);
            int cells = leading + firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH);
            weeks = (cells + 6) / 7;
        }

        Calendar today = DateFormats.startOfDay(Calendar.getInstance());
        int currentMonth = selectedDay.get(Calendar.MONTH);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (int w = 0; w < weeks; w++) {
            TableRow row = new TableRow(requireContext());
            for (int d = 0; d < 7; d++) {
                row.addView(buildDayCell(inflater, row, (Calendar) cursor.clone(),
                        today, currentMonth));
                cursor.add(Calendar.DAY_OF_MONTH, 1);
            }
            table.addView(row);
        }
    }

    private TableRow buildWeekHeaderRow() {
        TableRow header = new TableRow(requireContext());
        int secondary = ContextCompat.getColor(requireContext(), R.color.edu_text_secondary);
        for (String label : WEEK_LABELS) {
            TextView tv = new TextView(requireContext());
            tv.setText(label);
            tv.setGravity(Gravity.CENTER);
            tv.setTextColor(secondary);
            tv.setTextSize(12);
            tv.setPadding(0, 0, 0, dp(6));
            header.addView(tv);
        }
        return header;
    }

    private View buildDayCell(LayoutInflater inflater, ViewGroup parent, Calendar day,
                              Calendar today, int currentMonth) {
        View cell = inflater.inflate(R.layout.item_calendar_day, parent, false);
        TextView number = cell.findViewById(R.id.day_number);
        View dot = cell.findViewById(R.id.day_dot);

        number.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        boolean selected = DateFormats.sameDay(day, selectedDay);
        boolean isToday = DateFormats.sameDay(day, today);
        boolean outsideMonth = mode == MODE_MONTH && day.get(Calendar.MONTH) != currentMonth;

        if (selected) {
            number.setBackgroundResource(R.drawable.bg_day_selected);
            number.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            number.setTypeface(Typeface.DEFAULT_BOLD);
        } else {
            number.setBackgroundResource(isToday ? R.drawable.bg_day_today : 0);
            int color = outsideMonth ? R.color.edu_divider : R.color.edu_text_primary;
            number.setTextColor(ContextCompat.getColor(requireContext(), color));
        }
        dot.setVisibility(repository.hasTasksOn(day) && !selected ? View.VISIBLE : View.INVISIBLE);

        cell.setOnClickListener(v -> {
            selectedDay = day;
            refresh();
        });
        return cell;
    }

    private void updateEventList() {
        List<Task> dayTasks = repository.getForDay(selectedDay);
        adapter.replaceAll(dayTasks);
        eventsTitle.setText(getString(R.string.calendar_events_of, DateFormats.dayMonth(selectedDay)));
        emptyView.setVisibility(dayTasks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------ actions

    /** Précédent / suivant : un mois, une semaine ou un jour selon le mode. */
    private void movePeriod(int direction) {
        if (mode == MODE_MONTH) {
            selectedDay.set(Calendar.DAY_OF_MONTH, 1);
            selectedDay.add(Calendar.MONTH, direction);
        } else if (mode == MODE_WEEK) {
            selectedDay.add(Calendar.WEEK_OF_YEAR, direction);
        } else {
            selectedDay.add(Calendar.DAY_OF_MONTH, direction);
        }
        refresh();
    }

    private void showTaskPopup(View anchor, Task task) {
        if (task == null) {
            return;
        }
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_task_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_details) {
                openTaskDetails(task);
            } else if (id == R.id.popup_edit) {
                openTaskForm(task);
            } else if (id == R.id.popup_delete) {
                confirmDelete(task);
            }
            return true;
        });
        popup.show();
    }

    /** Suppression confirmée par AlertDialog, puis actualisation du planning. */
    private void confirmDelete(Task task) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.task_delete_title)
                .setMessage(getString(R.string.task_delete_message, task.getTitle()))
                .setIcon(R.drawable.ic_delete)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.task_action_delete, (d, w) -> {
                    repository.delete(task.getId());
                    Toast.makeText(requireContext(), R.string.task_deleted, Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .show();
    }

    /** AlertDialog d'information : les 5 prochaines tâches (menu « Prochaines échéances »). */
    private void showUpcomingDialog() {
        List<Task> upcoming = repository.getUpcoming(5);
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.calendar_upcoming_title)
                .setPositiveButton(R.string.dialog_ok, null);
        if (upcoming.isEmpty()) {
            builder.setMessage(R.string.calendar_upcoming_none);
        } else {
            String[] lines = new String[upcoming.size()];
            for (int i = 0; i < upcoming.size(); i++) {
                Task t = upcoming.get(i);
                lines[i] = t.getTitle() + "\n" + DateFormats.dateTime(t.getDateTimeMillis());
            }
            // Toucher un élément de la liste ouvre ses détails.
            builder.setItems(lines, (d, which) -> openTaskDetails(upcoming.get(which)));
        }
        builder.show();
    }

    /** Ouvre le formulaire : ajout (task == null) ou modification. */
    private void openTaskForm(@Nullable Task task) {
        Intent intent = new Intent(requireContext(), TaskFormActivity.class);
        intent.putExtra(TaskFormActivity.EXTRA_DATE_MILLIS, selectedDay.getTimeInMillis());
        if (task != null) {
            intent.putExtra(TaskFormActivity.EXTRA_TASK_ID, task.getId());
        }
        startActivity(intent);
    }

    /** Ouvre l'écran de détails en transmettant l'id et le titre (putExtra). */
    private void openTaskDetails(@Nullable Task task) {
        if (task == null) {
            return;
        }
        Intent intent = new Intent(requireContext(), TaskDetailActivity.class);
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.getId());
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_TITLE, task.getTitle());
        startActivity(intent);
    }

    // ------------------------------------------------------------ utilitaires

    /** Lundi de la semaine qui contient {@code day}. */
    private static Calendar firstDayOfWeek(Calendar day) {
        Calendar c = DateFormats.startOfDay(day);
        c.add(Calendar.DAY_OF_MONTH, -daysBetweenMondayAnd(c));
        return c;
    }

    /** 0 pour lundi, 1 pour mardi, … 6 pour dimanche. */
    private static int daysBetweenMondayAnd(Calendar day) {
        return (day.get(Calendar.DAY_OF_WEEK) + 5) % 7;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
