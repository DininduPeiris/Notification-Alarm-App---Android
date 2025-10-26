package com.dcp.notificationalarmapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.util.ArrayList;

public class AlarmSettings extends AppCompatActivity {

    private Button backBtn;
    private Button changeRingtoneBtn;
    private TextView ringtoneName;

    private RadioGroup radioGroup;
    private Button changeAppSelectionsBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        backBtn = (Button) findViewById(R.id.backBtn);
        changeRingtoneBtn = (Button) findViewById(R.id.changeRingtoneBtn);

        radioGroup = findViewById(R.id.groupRadio);
        changeAppSelectionsBtn = (Button) findViewById(R.id.changeAppSelectionsBtn);

        int allAppsSelected = getAllAppsPermission();
        ((RadioButton) radioGroup.getChildAt(allAppsSelected)).setChecked(true);

        if (allAppsSelected == 0){
            changeAppSelectionsBtn.setVisibility(View.GONE);
        } else {
            changeAppSelectionsBtn.setVisibility(View.VISIBLE);
        }

        // Set a listener to listen for changes in the radio group
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Check which radio button is selected
                RadioButton radioButton = findViewById(checkedId);
                if (radioButton != null && radioButton.getId() == R.id.radia_id2) {
                    // If the second option is selected, show the button
                    changeAppSelectionsBtn.setVisibility(View.VISIBLE);
                    setAllAppsPermission(1);
                } else {
                    // If any other option is selected, hide the button
                    changeAppSelectionsBtn.setVisibility(View.GONE);
                    setAllAppsPermission(0);
                }
            }
        });

        ringtoneName = (TextView) findViewById(R.id.ringtoneName);

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        changeRingtoneBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AlarmSettings.this, NotificationToneSetting.class);
                startActivity(intent);
                finish();
            }
        });

        changeAppSelectionsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AlarmSettings.this, SelectApps.class);
                startActivity(intent);
                finish();
            }
        });

        // Retrieve alarm settings from database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {DatabaseHelper.COLUMN_RINGTONE_URI, DatabaseHelper.COLUMN_RINGTONE_NAME};

        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_ALARM_SETTINGS, projection, null, null, null, null, null);
            String selectedRingtoneNameString;
//            int allAppsSelected = getAllAppsPermission();
//            System.out.println("ALL APPS SELECTED : " + allAppsSelected);
            if (cursor != null && cursor.moveToFirst()) {
                selectedRingtoneNameString = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RINGTONE_NAME));
//                ((RadioButton) radioGroup.getChildAt(allAppsSelected)).setChecked(true);
                ringtoneName.setText(selectedRingtoneNameString);
            }

        } catch (Exception e) {
            // Handle exceptions
            e.printStackTrace();
        } finally {
            db.close();
        }
    }

    public void setAllAppsPermission(int all_app_selected) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_ALL_APPS_SELECTED_OPTION, all_app_selected);

            // Delete existing rows
            db.delete(DatabaseHelper.TABLE_ALL_APPS_SELECTION_SETTINGS, null, null);

            // Insert the new row
            long newRowId = db.insert(DatabaseHelper.TABLE_ALL_APPS_SELECTION_SETTINGS, null, values);

        } catch (SQLException e) {
            // Handle exceptions, for example, log the error or show a message to the user
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public int getAllAppsPermission() {

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {DatabaseHelper.COLUMN_ALL_APPS_SELECTED_OPTION};
        int allAppsSelected = 0;
        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_ALL_APPS_SELECTION_SETTINGS, projection, null, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                allAppsSelected = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALL_APPS_SELECTED_OPTION));
            }

        } catch (Exception e) {
            // Handle exceptions
            e.printStackTrace();
        } finally {
            db.close();
        }

        return allAppsSelected;
    }
}