package com.example.notesapp4;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class NotesDatabase extends SQLiteOpenHelper {

    public List<Note> searchNotes(String query) {
        List<Note> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM notes WHERE title LIKE ? OR content LIKE ? ORDER BY created DESC",
                new String[]{"%" + query + "%", "%" + query + "%"}
        );
        while (c.moveToNext()) {
            list.add(new Note(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4)));
        }
        c.close();
        return list;
    }

    public NotesDatabase(Context context) {
        super(context, "notes.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, content TEXT, category TEXT, created INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS notes");
        onCreate(db);
    }

    public List<Note> getAllNotes() {
        List<Note> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM notes ORDER BY created DESC", null);
        while (c.moveToNext()) {
            list.add(new Note(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4)));
        }
        c.close();
        return list;
    }

    public Note getNoteById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM notes WHERE id=?", new String[]{String.valueOf(id)});
        Note note = null;
        if (c.moveToFirst()) {
            note = new Note(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4));
        }
        c.close();
        return note;
    }

    public List<String> getCategories() {
        List<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT DISTINCT category FROM notes", null);
        while (c.moveToNext()) {
            list.add(c.getString(0));
        }
        c.close();
        return list;
    }

    public void insert(String title, String content, String category) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("content", content);
        cv.put("category", category);
        cv.put("created", System.currentTimeMillis());
        getWritableDatabase().insert("notes", null, cv);
    }

    public void update(long id, String title, String content, String category) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("content", content);
        cv.put("category", category);
        getWritableDatabase().update("notes", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public void delete(long id) {
        getWritableDatabase().delete("notes", "id=?", new String[]{String.valueOf(id)});
    }
}