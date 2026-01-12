package com.example.studentrevisiontracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "revision_tracker.db";
    private static final int DATABASE_VERSION = 3;

    public static final String TABLE_SUBJECT = "subject";
    public static final String SUBJECT_ID = "id";
    public static final String SUBJECT_NAME = "name";
    public static final String SUBJECT_TARGET = "target_hours";
    public static final String SUBJECT_STATUS = "status";

    public static final String TABLE_SESSION = "study_session";
    public static final String SESSION_ID = "id";
    public static final String SESSION_SUBJECT_ID = "subject_id";
    public static final String SESSION_DATE = "date";
    public static final String SESSION_DURATION = "duration";
    public static final String SESSION_NOTES = "notes";
    public static final String SESSION_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_SUBJECT + " (" +
                SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                SUBJECT_NAME + " TEXT, " +
                SUBJECT_TARGET + " INTEGER, " +
                SUBJECT_STATUS + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_SESSION + " (" +
                SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                SESSION_SUBJECT_ID + " INTEGER, " +
                SESSION_DATE + " TEXT, " +
                SESSION_DURATION + " REAL, " + // Changed to REAL for decimals
                SESSION_NOTES + " TEXT, " +
                SESSION_STATUS + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUBJECT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSION);
        onCreate(db);
    }

    public boolean addSubject(String name, int target) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(SUBJECT_NAME, name);
        v.put(SUBJECT_TARGET, target);
        v.put(SUBJECT_STATUS, "In Progress");
        return db.insert(TABLE_SUBJECT, null, v) != -1;
    }

    public boolean addStudySession(int subId, String date, double duration, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(SESSION_SUBJECT_ID, subId);
        v.put(SESSION_DATE, date);
        v.put(SESSION_DURATION, duration);
        v.put(SESSION_NOTES, notes);
        v.put(SESSION_STATUS, "Pending");
        return db.insert(TABLE_SESSION, null, v) != -1;
    }

    public Cursor getSubjectById(int id) {
        return getReadableDatabase().query(TABLE_SUBJECT, null, SUBJECT_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
    }

    public Cursor getAllSubjects() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_SUBJECT, null);
    }

    public Cursor getSessionsBySubject(int subId) {
        return getReadableDatabase().query(TABLE_SESSION, null, SESSION_SUBJECT_ID + "=?",
                new String[]{String.valueOf(subId)}, null, null, SESSION_DATE + " DESC");
    }

    public boolean updateSubjectStatus(int id, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(SUBJECT_STATUS, status);
        return db.update(TABLE_SUBJECT, v, SUBJECT_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean updateSessionStatus(int id, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(SESSION_STATUS, status);
        return db.update(TABLE_SESSION, v, SESSION_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }
}