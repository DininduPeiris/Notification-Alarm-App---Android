package com.dcp.notificationalarmapp;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.util.Calendar;

public class NotificationView extends AppCompatActivity {

    private TextView appNameTextView;
    private TextView notificationMsgTextView;
    private Ringtone alarmRingtone;

    private RadioGroup radioGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_view);

        String appName = getIntent().getStringExtra("APP_NAME");
        String notificationMsg = getIntent().getStringExtra("NOTIFICATION_MSG");

        radioGroup = (RadioGroup) findViewById(R.id.groupRadio);

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Get the selected Radio Button
                RadioButton
                        radioButton
                        = (RadioButton) group
                        .findViewById(checkedId);
            }
        });

        // Display information in TextViews or any other views
        appNameTextView = findViewById(R.id.appNameTextView);
        notificationMsgTextView = findViewById(R.id.notificationMsg);

        // Update views with notification details
        updateNotificationView(appName, notificationMsg);

        // Retrieve alarm settings from database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {DatabaseHelper.COLUMN_RINGTONE_URI, DatabaseHelper.COLUMN_RINGTONE_NAME};

//        Uri selectedRingtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_ALARM_SETTINGS, projection, null, null, null, null, null);
            String selectedRingtoneNameString;
            String selectedRingtoneUriString;
            if (cursor != null && cursor.moveToFirst()) {
                selectedRingtoneUriString = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RINGTONE_URI));
                selectedRingtoneNameString = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RINGTONE_NAME));
                // Retrieve other information similarly

                try {
                    if (selectedRingtoneUriString != null) {
                        Uri selectedRingtoneUri = Uri.parse(selectedRingtoneUriString);
                        alarmRingtone = RingtoneManager.getRingtone(this, selectedRingtoneUri);
                        if (alarmRingtone != null) {
                            alarmRingtone.play();
                        } else {
                            System.out.println("Error: Selected ringtone is null.");
                        }
                    } else {
                        Uri defaultRingtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                        if (defaultRingtoneUri != null) {
                            alarmRingtone = RingtoneManager.getRingtone(this, defaultRingtoneUri);
                            if (alarmRingtone != null) {
                                alarmRingtone.play();
                            } else {
                                System.out.println("Error: Default ringtone is null.");
                            }
                        } else {
                            System.out.println("Error: Default ringtone URI is null.");
                        }
                    }
                } catch (Exception e) {
                    // Handle exceptions
                    e.printStackTrace();
                }

                System.out.println("SELECTED URI :  " + selectedRingtoneNameString + " : " + selectedRingtoneUriString);

            }

        } catch (Exception e) {
            // Handle exceptions
            System.out.println("EXCEPTION DETECTED : ");
            e.printStackTrace();
        } finally {
            db.close();
        }

    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        // Retrieve new notification details
        String appName = intent.getStringExtra("APP_NAME");
        String notificationMsg = intent.getStringExtra("NOTIFICATION_MSG");

        // Update the view with new notification details
        updateNotificationView(appName, notificationMsg);
    }

    // Method to update the NotificationView with new notification details
    private void updateNotificationView(String appName, String notificationMsg) {
        appNameTextView.setText(appName);
        notificationMsgTextView.setText(notificationMsg);
    }

    public void stopAlarm(View view) {
        // Stop the alarm sound
        if (alarmRingtone != null && alarmRingtone.isPlaying()) {
            alarmRingtone.stop();
        }
        finish(); // Finish the activity
    }

    public void snoozeAlarm(View view) {

        int snoozeMin = 5;

        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            snoozeMin = 5;
        }
        else {
            RadioButton radioButton
                    = (RadioButton)radioGroup
                    .findViewById(selectedId);

            if (radioButton.getText().equals("10 Minutes")){
                snoozeMin = 10;
            }else if (radioButton.getText().equals("20 Minutes")){
                snoozeMin = 20;
            }

        }

        // Snooze functionality
        // Implement snooze logic here
        // Stop the alarm sound
        if (alarmRingtone != null && alarmRingtone.isPlaying()) {
            alarmRingtone.stop();
        }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Reopen the activity with the same values visible
                Intent intent = getIntent();
                finish();
                startActivity(intent);
            }
        }, snoozeMin * 60 * 1000);
        finish(); // Finish the activity
    }



}