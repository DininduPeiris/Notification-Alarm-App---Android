package com.dcp.notificationalarmapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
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

import java.util.ArrayList;
import java.util.HashSet;

public class NotificationToneSetting extends AppCompatActivity {

    private Button backBtn;

    private ListView ringtoneListView;
    private ArrayList<String> ringtoneNames;
    private ArrayList<Uri> ringtoneUris;
    private Ringtone selectedRingtone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_tone_setting);

        backBtn = (Button) findViewById(R.id.backBtn);

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Initialize views
        ringtoneListView = findViewById(R.id.ringtoneListView);

        // Get list of ringtone names and URIs
        getRingtones();

        // Set up ListView with ringtone names
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ringtoneNames);
        ringtoneListView.setAdapter(adapter);

        // Set item click listener
        ringtoneListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // Stop the currently playing ringtone if there is one
                if (selectedRingtone != null && selectedRingtone.isPlaying()) {
                    selectedRingtone.stop();
                }

                // Play the selected ringtone
                selectedRingtone = RingtoneManager.getRingtone(getApplicationContext(), ringtoneUris.get(position));
                selectedRingtone.play();
            }
        });

    }

    // Method to retrieve list of ringtone names and URIs
    private void getRingtones() {
        RingtoneManager manager = new RingtoneManager(this);
        manager.setType(RingtoneManager.TYPE_RINGTONE);
        ringtoneNames = new ArrayList<>();
        ringtoneUris = new ArrayList<>();
        HashSet<String> uniqueRingtoneNames = new HashSet<>(); // HashSet to store unique ringtone names
        Cursor cursor = manager.getCursor();
        while (cursor.moveToNext()) {
            String ringtoneName = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX);
            Uri ringtoneUri = manager.getRingtoneUri(cursor.getPosition());
            // Check if the ringtone name is unique before adding
            if (!uniqueRingtoneNames.contains(ringtoneName)) {
                ringtoneNames.add(ringtoneName);
                ringtoneUris.add(ringtoneUri);
                uniqueRingtoneNames.add(ringtoneName); // Add the ringtone name to HashSet
            }
        }
        cursor.close();
    }

    // Method to set selected ringtone and return to previous activity
    public void setRingtone(View view) {
        if (selectedRingtone != null) {
            selectedRingtone.stop();

            DatabaseHelper dbHelper = new DatabaseHelper(this);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            try {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_RINGTONE_URI, selectedRingtone.toString());
                values.put(DatabaseHelper.COLUMN_RINGTONE_NAME, selectedRingtone.getTitle(this));
                // Add more values.put() for additional information

                // Delete existing rows
                db.delete(DatabaseHelper.TABLE_ALARM_SETTINGS, null, null);

                // Insert the new row
                long newRowId = db.insert(DatabaseHelper.TABLE_ALARM_SETTINGS, null, values);

            } catch (SQLException e) {
                // Handle exceptions, for example, log the error or show a message to the user
                e.printStackTrace();
            } finally {
                if (db != null) {
                    db.close();
                }
            }
        } else {
            setResult(RESULT_CANCELED);
        }
        finish();
    }
}