package com.dcp.notificationalarmapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SelectApps extends AppCompatActivity {

    private Set<String> selectedApps;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_apps);

        ListView listView = findViewById(R.id.listView);

        // Initialize selected apps set
        selectedApps = new HashSet<>();

        // Initialize DBHelper
        dbHelper = new DatabaseHelper(this);

        // Retrieve selected apps from the database
        String[] selectedAppsArray = dbHelper.getSelectedApps();

        // Add selected apps to the selectedApps set
        selectedApps.addAll(Arrays.asList(selectedAppsArray));

        // Display the list using ListView
        AppListAdapter adapter = new AppListAdapter(this, getInstalledApps());
        listView.setAdapter(adapter);
    }

    // Method to get a list of all installed applications
    private String[] getInstalledApps() {

        // get list of all the apps installed
        List<ApplicationInfo> allAppsInfo = getPackageManager().getInstalledApplications(PackageManager.GET_META_DATA);
        Set<String> installedApps = new HashSet<>();

        for (ApplicationInfo info : allAppsInfo){
            String appName = info.packageName;
            installedApps.add(appName);
        }

        return installedApps.toArray(new String[0]);

    }

    // Custom adapter for the ListView
    private class AppListAdapter extends ArrayAdapter<String> {

        private Context mContext;

        public AppListAdapter(Context context, String[] apps) {
            super(context, 0, apps);
            mContext = context;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final String appName = getItem(position);

            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_app, parent, false);
            }

            CheckBox checkBox = convertView.findViewById(R.id.checkbox);
            checkBox.setText(appName);

            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        selectedApps.add(appName);
                        dbHelper.insertSelectedApp(appName);
                    } else {
                        selectedApps.remove(appName);
                        dbHelper.deleteSelectedApp(appName);
                    }
                }
            });

            // Set the checkbox state based on selection
            checkBox.setChecked(selectedApps.contains(appName));

            return convertView;
        }
    }
}