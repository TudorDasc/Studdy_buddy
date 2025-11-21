package com.example.studdybuddy;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

public class NotificationsActivity extends AppCompatActivity {

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    public Switch notif_sw;
    public Button save_btn;
    public boolean switchOnOff;


    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String SWITCH_NOTS = "Notif_switch";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        notif_sw = (Switch) findViewById(R.id.Notif_switch);
        save_btn = (Button) findViewById(R.id.saveSettings);

        save_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
                saveData();

                Toast.makeText(NotificationsActivity.this, "Changes Saved!", Toast.LENGTH_SHORT).show();
            }
        });

        loadData();
        updateViews();

    }

    public void saveData() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putBoolean(SWITCH_NOTS, notif_sw.isChecked());
        editor.apply();


    }
    public void loadData() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        switchOnOff = sharedPreferences.getBoolean(SWITCH_NOTS, false);
    }

    public boolean getData() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        return sharedPreferences.getBoolean(SWITCH_NOTS, false);
    }

    public void updateViews() {
        notif_sw.setChecked(switchOnOff);
    }


}