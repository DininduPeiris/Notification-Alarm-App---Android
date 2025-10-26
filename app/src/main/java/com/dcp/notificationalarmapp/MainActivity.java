package com.dcp.notificationalarmapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private LinearLayout notificationContainer;
    private Button startBgServiceBtn;
    private Button settingsOpenBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        startBgServiceBtn = (Button) findViewById(R.id.startBgServiceBtn);
        settingsOpenBtn = (Button) findViewById(R.id.settingsBtn);

        startBgServiceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(MainActivity.this)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                    startActivityForResult(intent, 200);
                }

                startService(new Intent(MainActivity.this, FloatingWindow.class));
            }
        });

        settingsOpenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AlarmSettings.class);
                startActivity(intent);
            }
        });

        notificationContainer = findViewById(R.id.notificationContainer);

        ActivityCompat.requestPermissions(MainActivity.this, new String[]{android.Manifest.permission.BIND_NOTIFICATION_LISTENER_SERVICE},
                PackageManager.PERMISSION_GRANTED);

        // Register a BroadcastReceiver or observe a LiveData to receive notification data
        // When a notification is received, update the UI with the notification data
        // Example:
        BroadcastReceiver notificationReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                // Extract notification data from the intent
                String packageName = intent.getStringExtra("packageName");
                String user = intent.getStringExtra("user");
                String time = intent.getStringExtra("time");
                String message = intent.getStringExtra("message");

                // Inflate the notification card layout
                View notificationCard = LayoutInflater.from(context).inflate(R.layout.notification_card, null);

                // Populate the notification card with notification data
                TextView appNameTextView = notificationCard.findViewById(R.id.appNameTextView);
                TextView dateTimeTextView = notificationCard.findViewById(R.id.dateTimeTextView);
                TextView msgTextView = notificationCard.findViewById(R.id.msgTextView);

                appNameTextView.setText(packageName);
                dateTimeTextView.setText(time);
                msgTextView.setText(message);

                // Add the notification card to the notification container
                notificationContainer.addView(notificationCard);

                openNotificationView(packageName, message);

            }
        };

        // Register the BroadcastReceiver to receive notification broadcasts
        IntentFilter filter = new IntentFilter("NOTIFICATION_ACTION");
        registerReceiver(notificationReceiver, filter);

    }

    public void OPEN_APP_ACCESS_SETTINGS(View view) {
        Intent intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
        startActivity(intent);
    }

    public void openNotificationView(String appName, String msg) {
        Intent intent = new Intent(this, NotificationView.class);
        intent.putExtra("APP_NAME", appName);
        intent.putExtra("NOTIFICATION_MSG", msg);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP); // Add this flag
        startActivity(intent);
    }
}