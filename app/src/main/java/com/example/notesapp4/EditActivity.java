package com.example.notesapp4;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditActivity extends AppCompatActivity {

    private NotesDatabase db;
    private EditText etTitle, etContent;
    private Spinner spCategory;
    private Button btnSave;
    private long id = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        db = new NotesDatabase(this);
        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        spCategory = findViewById(R.id.spCategory);
        btnSave = findViewById(R.id.btnSave);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Общее", "Работа", "Личное", "Идеи", "Список дел"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        id = getIntent().getLongExtra("id", -1);
        if (id != -1) {
            Note note = db.getNoteById(id);
            if (note != null) {
                etTitle.setText(note.title);
                etContent.setText(note.content);
                for (int i = 0; i < spCategory.getCount(); i++) {
                    if (spCategory.getItemAtPosition(i).toString().equals(note.category)) {
                        spCategory.setSelection(i);
                        break;
                    }
                }
            }
        }

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                etTitle.setError("Введите заголовок");
                return;
            }
            String content = etContent.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString();

            if (id == -1) {
                db.insert(title, content, category);
            } else {
                db.update(id, title, content, category);
            }

            Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}