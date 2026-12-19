package com.example.notesapp4;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private NotesDatabase db;
    private NoteAdapter adapter;
    private List<Note> allNotes = new ArrayList<>();
    private List<Note> filteredNotes = new ArrayList<>();
    private String currentQuery = "";
    private String currentCategory = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new NotesDatabase(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));

        adapter = new NoteAdapter(filteredNotes, new NoteAdapter.OnNoteClickListener() {
            @Override
            public void onNoteClick(Note note) {
                Intent intent = new Intent(MainActivity.this, EditActivity.class);
                intent.putExtra("id", note.id);
                startActivity(intent);
            }

            @Override
            public void onNoteLongClick(Note note) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Удалить заметку?")
                        .setPositiveButton("Да", (dialog, which) -> {
                            db.delete(note.id);
                            refreshNotes();
                        })
                        .setNegativeButton("Отмена", null)
                        .show();
            }
        });

        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, EditActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshNotes();
    }

    private void refreshNotes() {
        allNotes.clear();
        allNotes.addAll(db.getAllNotes());
        applyFilters();
    }

    private void applyFilters() {
        filteredNotes.clear();

        for (Note note : allNotes) {
            boolean matchesQuery = currentQuery.isEmpty() ||
                    note.title.toLowerCase().contains(currentQuery.toLowerCase()) ||
                    note.content.toLowerCase().contains(currentQuery.toLowerCase());

            boolean matchesCategory = currentCategory.isEmpty() ||
                    note.category.equals(currentCategory);

            if (matchesQuery && matchesCategory) {
                filteredNotes.add(note);
            }
        }

        adapter.update(filteredNotes);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        // Настройка поиска
        MenuItem searchItem = menu.findItem(R.id.search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentQuery = query;
                applyFilters();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuery = newText;
                applyFilters();
                return true;
            }
        });

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.filter) {
            showCategoryFilterDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showCategoryFilterDialog() {
        List<String> categories = db.getCategories();

        if (categories.isEmpty()) {
            Toast.makeText(this, "Нет категорий", Toast.LENGTH_SHORT).show();
            return;
        }

        final String[] items = new String[categories.size() + 1];
        items[0] = "Все категории";
        for (int i = 0; i < categories.size(); i++) {
            items[i + 1] = categories.get(i);
        }

        new AlertDialog.Builder(this)
                .setTitle("Фильтр по категориям")
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        currentCategory = "";
                    } else {
                        currentCategory = items[which];
                    }
                    applyFilters();
                })
                .setNeutralButton("Сброс", (dialog, which) -> {
                    currentCategory = "";
                    currentQuery = "";
                    applyFilters();
                })
                .show();
    }
}