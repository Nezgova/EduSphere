/*
 * Projet : EduSphere
 * Fichier : NotesFragment.java
 * Description : Écran liste des notes : affiche les notes fictives dans une
 *               ListView (ArrayAdapter), avec recherche et bouton d'ajout.
 * Responsable(s) :
 * - AIT OUCHN Soufiane
 */
package com.example.edusphere.notes;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.edusphere.R;

import java.util.ArrayList;
import java.util.List;

public class NotesFragment extends Fragment {

    private final List<Note> displayedNotes = new ArrayList<>();
    private NoteAdapter adapter;
    private EditText searchField;
    private TextView emptyText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ListView listView = view.findViewById(R.id.notes_list);
        searchField = view.findViewById(R.id.notes_search);
        emptyText = view.findViewById(R.id.notes_empty);

        // ListView + ArrayAdapter (exigence du TP)
        adapter = new NoteAdapter(requireContext(), displayedNotes,
                (anchor, note) -> showComingSoon()); // PopupMenu : étape suivante
        listView.setAdapter(adapter);

        // Clic sur une note → afficher son titre (les détails viendront ensuite)
        listView.setOnItemClickListener((parent, v, position, id) -> {
            Note note = displayedNotes.get(position);
            Toast.makeText(requireContext(), note.getTitle(), Toast.LENGTH_SHORT).show();
        });

        // Bouton + → formulaire (étape suivante)
        view.findViewById(R.id.notes_fab_add).setOnClickListener(v -> showComingSoon());

        // Recherche : filtre la liste à chaque lettre tapée
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { refreshList(); }
        });
    }

    /** Recharge la liste à chaque retour sur l'écran (ex. après avoir créé une note). */
    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        String query = searchField.getText().toString().trim();
        NoteRepository repo = NoteRepository.getInstance();

        displayedNotes.clear();
        displayedNotes.addAll(query.isEmpty() ? repo.getAll() : repo.search(query));
        adapter.notifyDataSetChanged(); // dit à la ListView de se redessiner

        emptyText.setVisibility(displayedNotes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showComingSoon() {
        Toast.makeText(requireContext(), R.string.notes_coming_soon, Toast.LENGTH_SHORT).show();
    }
}