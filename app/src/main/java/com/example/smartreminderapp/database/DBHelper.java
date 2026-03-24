package com.example.smartreminderapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.smartreminderapp.model.ReminderModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Database Helper updated for Roll No: 52.
 */
public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ReminderDB_52";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_NAME = "reminder_52";
    private static final String TAG = "DBHelper_52";

    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_TIME = "time";
    public static final String COL_LOCATION = "location";
    public static final String COL_CATEGORY = "category"; // Added for Roll 52 (52 % 3 = 1)

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_TIME + " TEXT, "
                + COL_LOCATION + " TEXT, "
                + COL_CATEGORY + " TEXT)";
        db.execSQL(CREATE_TABLE);
        Log.d(TAG, "Table " + TABLE_NAME + " created.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long insertReminder(ReminderModel reminder) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, reminder.getTitle());
        values.put(COL_DESCRIPTION, reminder.getDescription());
        values.put(COL_TIME, reminder.getTime());
        values.put(COL_LOCATION, reminder.getLocation());
        values.put(COL_CATEGORY, reminder.getCategory());

        return db.insert(TABLE_NAME, null, values);
    }

    public List<ReminderModel> getAllReminders() {
        List<ReminderModel> reminderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                ReminderModel reminder = new ReminderModel();
                reminder.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                reminder.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                reminder.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                reminder.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME)));
                reminder.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)));
                reminder.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
                reminderList.add(reminder);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return reminderList;
    }

    public void deleteReminder(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
