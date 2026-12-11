package dev.reellist.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

final class TaskStore extends SQLiteOpenHelper {
    TaskStore(Context context) { super(context, "reellist.db", null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY, title TEXT NOT NULL, category INTEGER NOT NULL, done INTEGER NOT NULL DEFAULT 0)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Unknown database version");
    }
    void save(long id, String title, int category) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("category", category);
        if (id == 0) getWritableDatabase().insertOrThrow("tasks", null, values);
        else getWritableDatabase().update("tasks", values, "id=?", args(id));
    }
    void complete(long id, boolean done) {
        ContentValues values = new ContentValues();
        values.put("done", done ? 1 : 0);
        getWritableDatabase().update("tasks", values, "id=?", args(id));
    }
    void delete(long id) { getWritableDatabase().delete("tasks", "id=?", args(id)); }
    private String[] args(long id) { return new String[]{Long.toString(id)}; }
}
