package com.dcp.notificationalarmapp;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import java.text.DateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.Set;

public class NotificationListener extends NotificationListenerService {
    private static final String TAG = "NotificationListener";

    private int allAppsSelected;
    private DatabaseHelper dbHelper;
    private String[] selectedAppsArray;

    @Override
    public void onCreate() {
        super.onCreate();

        allAppsSelected = getAllAppsPermission();

        // Initialize DBHelper
        dbHelper = new DatabaseHelper(this);

        // Retrieve selected apps from the database
        selectedAppsArray = dbHelper.getSelectedApps();
    }

    private int getAllAppsPermission() {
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

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        Log.d(TAG, "Notification posted from: " + sbn.getPackageName());
        Log.d(TAG, "Notification User: " + sbn.getUser());
        Log.i(TAG, "ID :" + sbn.getId() + "\t" + getMessageFromNotification(sbn.getNotification()) + "\t" + sbn.getPackageName());

        // Convert the time to a human-readable format
        DateFormat dateFormat = DateFormat.getDateTimeInstance();
        String formattedTime = dateFormat.format(new Date(sbn.getPostTime()));
        Log.d(TAG, "Notification Time: " + formattedTime);

        String notificationTitle = getMessageFromNotification(sbn.getNotification());

        if (notificationTitle != ""){

            if (allAppsSelected == 0){
                Intent intent = new Intent("NOTIFICATION_ACTION");
                intent.putExtra("packageName", sbn.getPackageName());
                intent.putExtra("user", sbn.getUser());
                intent.putExtra("time", formattedTime); // formattedTime is the human-readable time
                intent.putExtra("message", notificationTitle);
                sendBroadcast(intent);

                setAlarmAfterBroadcast();
            } else {
                boolean contains = Arrays.stream(selectedAppsArray).anyMatch(sbn.getPackageName()::equals);
                if (contains){
                    Intent intent = new Intent("NOTIFICATION_ACTION");
                    intent.putExtra("packageName", sbn.getPackageName());
                    intent.putExtra("user", sbn.getUser());
                    intent.putExtra("time", formattedTime); // formattedTime is the human-readable time
                    intent.putExtra("message", notificationTitle);
                    sendBroadcast(intent);

                    setAlarmAfterBroadcast();
                }
            }
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        Log.d(TAG, "Notification removed from: " + sbn.getPackageName());
    }

    // Method to extract the notification message
    private String getMessageFromNotification(Notification notification) {
        CharSequence text = notification.extras.getCharSequence(Notification.EXTRA_TEXT);
        if (text != null) {
            return text.toString();
        } else {
            return ""; // Or handle null case as per your requirement
        }
    }

    // Method to set an alarm
    private void setAlarmAfterBroadcast() {
        Context context = getApplicationContext();
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent alarmIntent = new Intent(context, NotificationListener.class); // Define your AlarmReceiver class
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, alarmIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE); // Add FLAG_IMMUTABLE flag

        // Set the alarm to trigger after 10 seconds (adjust as needed)
        long triggerTime = System.currentTimeMillis() + 10000; // 10 seconds
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
    }
}
