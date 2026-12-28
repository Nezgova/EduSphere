/*
 * Projet : EduSphere
 * Fichier : BottomNav.java
 * Description : Barre de navigation du bas (Accueil, Calendrier, Focus, Notes),
 *               commune à tous les écrans après la connexion. Chaque écran inclut
 *               view_bottom_nav.xml puis appelle BottomNav.setup() dans onCreate().
 * Responsable(s) :
 * - Nouhaila MARSI (barre d'origine, dans l'écran Focus)
 * - Er-raqui Abdelouafi (barre commune à tous les écrans)
 */
package com.example.edusphere.navigation;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.edusphere.R;
import com.example.edusphere.calendar.CalendarActivity;
import com.example.edusphere.dashboard.DashboardActivity;
import com.example.edusphere.focus.FocusActivity;
import com.example.edusphere.notes.NotesActivity;

public final class BottomNav {

    /** Les quatre onglets : l'identifiant du bouton et l'écran principal qu'il ouvre. */
    public enum Tab {
        HOME(R.id.navHome, DashboardActivity.class),
        CALENDAR(R.id.navCalendar, CalendarActivity.class),
        FOCUS(R.id.navFocus, FocusActivity.class),
        NOTES(R.id.navNotes, NotesActivity.class);

        private final int viewId;
        private final Class<? extends Activity> screen;

        Tab(int viewId, Class<? extends Activity> screen) {
            this.viewId = viewId;
            this.screen = screen;
        }
    }

    /** Permet à un formulaire de demander confirmation avant de laisser partir l'utilisateur. */
    public interface LeaveGuard {
        /** Appeler leave.run() pour continuer vers l'onglet choisi, ou ne rien faire pour rester. */
        void confirmLeave(Runnable leave);
    }

    private BottomNav() {
        // Classe utilitaire : pas d'instance.
    }

    /** current : onglet à mettre en valeur, ou null (Profil, qui n'a pas d'onglet). */
    public static void setup(Activity activity, @Nullable Tab current) {
        setup(activity, current, Runnable::run);
    }

    public static void setup(Activity activity, @Nullable Tab current, LeaveGuard guard) {
        // Écran principal d'un onglet (ex. Calendrier) ou écran secondaire (ex. détail d'une tâche) ?
        boolean mainScreen = current != null && activity.getClass() == current.screen;

        for (Tab tab : Tab.values()) {
            ViewGroup item = activity.findViewById(tab.viewId);
            item.setSelected(tab == current);
            if (tab == current) {
                highlight(item);
            }
            item.setOnClickListener(v -> {
                if (mainScreen && tab == current) {
                    return; // déjà sur cet écran
                }
                guard.confirmLeave(() -> {
                    open(activity, tab);
                    if (!mainScreen) {
                        activity.finish(); // un écran secondaire ne reste pas derrière
                    }
                });
            });
        }
        hideWithKeyboard(activity.findViewById(R.id.bottom_nav));
    }

    /**
     * Ouvre l'écran principal d'un onglet. REORDER_TO_FRONT : s'il est déjà ouvert, Android
     * le ramène devant au lieu d'en créer un deuxième. Une session Focus continue donc
     * pendant que l'utilisateur consulte un autre onglet.
     */
    public static void open(Activity activity, Tab tab) {
        Intent intent = new Intent(activity, tab.screen);
        // NO_ANIMATION : la barre semble rester en place quand on change d'écran.
        intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        activity.startActivity(intent);
    }

    /** Onglet actif : fond clair, icône violette et texte violet en gras. */
    private static void highlight(ViewGroup item) {
        int color = ContextCompat.getColor(item.getContext(), R.color.edu_primary);
        item.setBackgroundResource(R.drawable.bg_card_soft);
        ImageViewCompat.setImageTintList((ImageView) item.getChildAt(0), ColorStateList.valueOf(color));
        TextView label = (TextView) item.getChildAt(1);
        label.setTextColor(color);
        label.setTypeface(label.getTypeface(), Typeface.BOLD);
    }

    /** Cache la barre pendant la saisie, pour laisser la place au formulaire et au clavier. */
    private static void hideWithKeyboard(View bar) {
        ViewCompat.setOnApplyWindowInsetsListener(bar, (v, insets) -> {
            boolean keyboard = insets.isVisible(WindowInsetsCompat.Type.ime());
            v.setVisibility(keyboard ? View.GONE : View.VISIBLE);
            return insets;
        });
    }
}
