/*
 * Projet : EduSphere
 * Fichier : CalendarActivity.java
 * Description : Écran Calendrier / Planning. Affiche une vue Mois, Semaine ou
 *               Jour, marque les jours qui contiennent des tâches, liste les
 *               événements du jour sélectionné (ListView + ArrayAdapter) et
 *               permet d'ajouter, consulter, modifier et supprimer une tâche.
 *               Toolbar + Options Menu + bouton retour (onSupportNavigateUp).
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

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.edusphere.R;
import com.example.edusphere.navigation.BottomNav;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarActivity extends AppCompatActivity {

    /** Donnée transmise par l'écran appelant (ex. « Dashboard »), affichée en sous-titre. */
    public static final String EXTRA_SOURCE = "com.example.edusphere.calendar.EXTRA_SOURCE";

    private static final int MODE_MONTH = 0;
    private static final int MODE_WEEK = 1;
    private static final int MODE_DAY = 2;

    private static final String STATE_SELECTED = "state_selected_day";
    private static final String STATE_MODE = "state_mode";

    /** Lundi en premier, comme la maquette (L M M J V S D). */
    private static final String[] WEEK_LABELS = {"L", "M", "M", "J", "V", "S", "D"};

    private TaskRepository repository;

    /** Jour actuellement sélectionné (toujours à minuit). */
    private Calendar selectedDay;
    private int mode = MODE_MONTH;

    private TextView periodTitle;
    private TableLayout table;
    private TextView eventsTitle;
    private TextView emptyView;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calendar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.calendar_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        repository = TaskRepository.getInstance(this);

        // Toolbar utilisée comme ActionBar (thème NoActionBar), avec bouton retour.
        Toolbar toolbar = findViewById(R.id.calendar_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        BottomNav.setup(this, BottomNav.Tab.CALENDAR);

        // Donnée reçue de l'écran appelant : getIntent() + getStringExtra().
        String source = getIntent().getStringExtra(EXTRA_SOURCE);
        if (source != null) {
            getSupportActionBar().setSubtitle(source);
        }

        // Restaure la sélection après une rotation de l'écran.
        selectedDay = DateFormats.startOfDay(Calendar.getInstance());
        if (savedInstanceState != null) {
            selectedDay.setTimeInMillis(savedInstanceState.getLong(STATE_SELECTED,
                    selectedDay.getTimeInMillis()));
            mode = savedInstanceState.getInt(STATE_MODE, MODE_MONTH);
        }

        periodTitle = findViewById(R.id.calendar_period_title);
        table = findViewById(R.id.calendar_table);
        eventsTitle = findViewById(R.id.calendar_events_title);
        emptyView = findViewById(R.id.calendar_empty);

        setupModeSelector();
        setupNavigation();
        setupEventList();

        FloatingActionButton fab = findViewById(R.id.calendar_fab_add);
        fab.setOnClickListener(v -> openTaskForm(null));
    }

    /** Rafraîchit à chaque retour sur l'écran (après ajout/modification/suppression). */
    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_SELECTED, selectedDay.getTimeInMillis());
        outState.putInt(STATE_MODE, mode);
    }

    // ------------------------------------------------------------ Options Menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_calendar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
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
        return super.onOptionsItemSelected(item);
    }

    /** Flèche retour de la Toolbar : ferme l'écran. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ------------------------------------------------------------ mise en place

    private void setupModeSelector() {
        RadioGroup group = findViewById(R.id.calendar_mode_group);
        if (mode == MODE_WEEK) {
            group.check(R.id.mode_week);
        } else if (mode == MODE_DAY) {
            group.check(R.id.mode_day);
        } else {
            group.check(R.id.mode_month);
        }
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

    private void setupNavigation() {
        ImageButton prev = findViewById(R.id.calendar_prev);
        ImageButton next = findViewById(R.id.calendar_next);
        prev.setOnClickListener(v -> movePeriod(-1));
        next.setOnClickListener(v -> movePeriod(1));
    }

    private void setupEventList() {
        ListView listView = findViewById(R.id.calendar_event_list);
        adapter = new TaskAdapter(this, new ArrayList<>());
        listView.setAdapter(adapter);

        // Clic simple : détails de la tâche.
        listView.setOnItemClickListener((parent, view, position, id) ->
                openTaskDetails(adapter.getItem(position)));

        // Appui long : PopupMenu Détails / Modifier / Supprimer.
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            showTaskPopup(view, adapter.getItem(position));
            return true;
        });
    }

    // ------------------------------------------------------------ affichage

    /** Redessine tout : titre de la période, grille des jours et liste. */
    private void refresh() {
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
        LayoutInflater inflater = getLayoutInflater();

        // Une TableRow par semaine, une cellule par jour.
        for (int w = 0; w < weeks; w++) {
            TableRow row = new TableRow(this);
            for (int d = 0; d < 7; d++) {
                row.addView(buildDayCell(inflater, row, (Calendar) cursor.clone(),
                        today, currentMonth));
                cursor.add(Calendar.DAY_OF_MONTH, 1);
            }
            table.addView(row);
        }
    }

    private TableRow buildWeekHeaderRow() {
        TableRow header = new TableRow(this);
        int secondary = ContextCompat.getColor(this, R.color.edu_text_secondary);
        for (String label : WEEK_LABELS) {
            TextView tv = new TextView(this);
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
            number.setTextColor(ContextCompat.getColor(this, R.color.white));
            number.setTypeface(Typeface.DEFAULT_BOLD);
        } else {
            number.setBackgroundResource(isToday ? R.drawable.bg_day_today : 0);
            int color = outsideMonth ? R.color.edu_divider : R.color.edu_text_primary;
            number.setTextColor(ContextCompat.getColor(this, color));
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
        // Mise à jour de la liste puis notifyDataSetChanged() (dans replaceAll).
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

    /** PopupMenu attaché à une vue (ligne de la liste ou bouton « plus »). */
    public void showTaskPopup(View anchor, Task task) {
        if (task == null) {
            return;
        }
        PopupMenu popup = new PopupMenu(this, anchor);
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
        new AlertDialog.Builder(this)
                .setTitle(R.string.task_delete_title)
                .setMessage(getString(R.string.task_delete_message, task.getTitle()))
                .setIcon(R.drawable.ic_delete)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.task_action_delete, (dialog, which) -> {
                    repository.delete(task.getId());
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .show();
    }

    /** AlertDialog avec setItems : les 5 prochaines tâches (menu « Prochaines échéances »). */
    private void showUpcomingDialog() {
        List<Task> upcoming = repository.getUpcoming(5);
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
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
            builder.setItems(lines, (dialog, which) -> openTaskDetails(upcoming.get(which)));
        }
        builder.show();
    }

    /** Ouvre le formulaire : ajout (task == null) ou modification. */
    private void openTaskForm(Task task) {
        Intent intent = new Intent(CalendarActivity.this, TaskFormActivity.class);
        intent.putExtra(TaskFormActivity.EXTRA_DATE_MILLIS, selectedDay.getTimeInMillis());
        if (task != null) {
            intent.putExtra(TaskFormActivity.EXTRA_TASK_ID, task.getId());
        }
        startActivity(intent);
    }

    /** Ouvre l'écran de détails en transmettant l'id et le titre (putExtra). */
    private void openTaskDetails(Task task) {
        if (task == null) {
            return;
        }
        Intent intent = new Intent(CalendarActivity.this, TaskDetailActivity.class);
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
