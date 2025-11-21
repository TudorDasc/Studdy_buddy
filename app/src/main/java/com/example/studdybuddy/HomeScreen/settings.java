package com.example.studdybuddy.HomeScreen;

import android.os.Bundle;
import android.widget.Button;

import androidx.preference.PreferenceFragmentCompat;

import com.example.studdybuddy.R;

public class settings extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey);
    }
}