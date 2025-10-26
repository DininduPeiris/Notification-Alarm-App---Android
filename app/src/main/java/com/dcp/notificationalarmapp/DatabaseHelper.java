package com.dcp.notificationalarmapp;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "alarm_settings_db";

    private static final int DATABASE_VERSION = 1;

    // Table name and column names
    public static final String TABLE_ALARM_SETTINGS = "alarm_settings";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_RINGTONE_NAME = "ringtone_name";
    public static final String COLUMN_RINGTONE_URI = "ringtone_uri";

    // Table 2
    public static final String TABLE_ALL_APPS_SELECTION_SETTINGS = "all_apps_selection_settings";
    public static final String COLUMN_ALL_APPS_SELECTED_OPTION = "selected_option";

    // Table 3
    public static final String TABLE_SELECTED_APPS = "selected_apps";
    public static final String COLUMN_APP_NAME = "app_name";

    // Create table query
    private static final String CREATE_TABLE_ALARM_SETTINGS = "CREATE TABLE " + TABLE_ALARM_SETTINGS +
            "(" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_RINGTONE_NAME + " NAME, " +
            COLUMN_RINGTONE_URI + " TEXT )";


    // Create table 2 query
    private static final String CREATE_ALL_APPS_SELECTION_SETTINGS = "CREATE TABLE " + TABLE_ALL_APPS_SELECTION_SETTINGS +
            "(" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_ALL_APPS_SELECTED_OPTION + " INTEGER )";

    // Create table 3 query
    private static final String CREATE_TABLE_SELECTED_APPS = "CREATE TABLE " + TABLE_SELECTED_APPS +
            "(" + COLUMN_APP_NAME + " TEXT PRIMARY KEY)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create tables
        db.execSQL(CREATE_TABLE_ALARM_SETTINGS);
        db.execSQL(CREATE_ALL_APPS_SELECTION_SETTINGS);
        db.execSQL(CREATE_TABLE_SELECTED_APPS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ALARM_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ALL_APPS_SELECTION_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SELECTED_APPS);
        // Create tables again
        onCreate(db);
    }

    public void insertSelectedApp(String appName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_APP_NAME, appName);
        db.insert(TABLE_SELECTED_APPS, null, values);
        db.close();
    }

    public void deleteSelectedApp(String appName) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SELECTED_APPS, COLUMN_APP_NAME + " = ?", new String[]{appName});
        db.close();
    }

    public boolean isSelectedApp(String appName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SELECTED_APPS, new String[]{COLUMN_APP_NAME},
                COLUMN_APP_NAME + " = ?", new String[]{appName}, null, null, null);
        boolean isSelected = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return isSelected;
    }

    public String[] getSelectedApps() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<String> selectedAppsList = new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_APP_NAME + " FROM " + TABLE_SELECTED_APPS, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") String appName = cursor.getString(cursor.getColumnIndex(COLUMN_APP_NAME));
                selectedAppsList.add(appName);
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();

        return selectedAppsList.toArray(new String[0]);
    }
}
