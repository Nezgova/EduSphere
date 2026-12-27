/*
 * Projet : EduSphere
 * Fichier : NotesFragment.java
 * Description : Écran liste des notes : affiche les notes enregistrées dans une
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

import android.widget.PopupMenu;
import androidx.appcompat.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.edusphere.R;

import java.util.ArrayList;
import java.util.List;

import android.content.Intent;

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
        adapter = new NoteAdapter(requireContext(), displayedNotes, this::showNoteMenu);
        listView.setAdapter(adapter);

        // Clic sur une note → afficher ses détails
        listView.setOnItemClickListener((parent, v, position, id) ->
                openDetail(displayedNotes.get(position)));

        // Bouton + → formulaire vide (nouvelle note)
        view.findViewById(R.id.notes_fab_add).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NoteFormActivity.class)));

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
        NoteRepository repo = NoteRepository.getInstance(requireContext());

        displayedNotes.clear();
        displayedNotes.addAll(query.isEmpty() ? repo.getAll() : repo.search(query));
        adapter.notifyDataSetChanged(); // dit à la ListView de se redessiner

        emptyText.setVisibility(displayedNotes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Ouvre l'écran détails (l'id est transmis par putExtra). */
    private void openDetail(Note note) {
        Intent intent = new Intent(requireContext(), NoteDetailActivity.class);
        intent.putExtra(NoteFormActivity.EXTRA_NOTE_ID, note.getId());
        startActivity(intent);
    }

    /** Ouvre le formulaire en mode modification (l'id est transmis par putExtra). */
    private void openForm(Note note) {
        Intent intent = new Intent(requireContext(), NoteFormActivity.class);
        intent.putExtra(NoteFormActivity.EXTRA_NOTE_ID, note.getId()); // donnée transmise
        startActivity(intent);
    }

    /** PopupMenu du bouton ⋮ : Modifier / Supprimer. */
    private void showNoteMenu(View anchor, Note note) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_note_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.note_popup_edit) {
                openForm(note);
                return true;
            } else if (item.getItemId() == R.id.note_popup_delete) {
                confirmDelete(note);
                return true;
            }
            return false;
        });
        popup.show();
    }

    /** AlertDialog : demande confirmation avant de supprimer la note. */
    private void confirmDelete(Note note) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.notes_delete_title)
                .setMessage(getString(R.string.notes_delete_message, note.getTitle()))
                .setNegativeButton(R.string.notes_cancel, null)
                .setPositiveButton(R.string.notes_menu_delete, (dialog, which) -> {
                    NoteRepository.getInstance(requireContext()).delete(note);
                    refreshList(); // la note disparaît tout de suite de la liste
                    Toast.makeText(requireContext(), R.string.notes_deleted,
                            Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}