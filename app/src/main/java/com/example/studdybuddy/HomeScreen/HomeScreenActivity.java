package com.example.studdybuddy.HomeScreen;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.content.Intent;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import android.os.Bundle;

import com.example.studdybuddy.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class HomeScreenActivity extends AppCompatActivity {

    private static final String TAG = "HomeScreenActivity";
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;
    private SharedPreferences shpref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_home_screen);

        // Setup bottom navigation menu
        BottomNavigationView botNavView = findViewById(R.id.bottomNavigationView);
        navController = Navigation.findNavController(this, R.id.fragmentContainer);
        NavigationUI.setupWithNavController(botNavView, navController);

        // Add fragments to appConfigurationBar to set them all as top-level pages
        appBarConfiguration = new AppBarConfiguration.Builder(R.id.chats, R.id.courses,
                R.id.newGroup, R.id.meetings, R.id.settingsMenu).build();

        //Setup action bar with initial titel
        ActionBar actionBar = getSupportActionBar();
        actionBar.setTitle("Your chats");

        // Add navigation controller to action bar
        NavigationUI.setupActionBarWithNavController(this, navController,
                appBarConfiguration);


        setupSharedPrefs();

    }

    private void setupSharedPrefs() {
        shpref = getSharedPreferences(getString(R.string.preference_file_key), MODE_PRIVATE);
        SharedPreferences.Editor editor = shpref.edit();

        ValueEventListener usernameEL = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String username = snapshot.getValue().toString();
                editor.putString("username", username);
                editor.apply();
                Log.d(TAG, "onDataChange: updated username on shared prefs: " + username);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };

        FirebaseDatabase.getInstance()
                .getReference("users")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child("name")
                .addValueEventListener(usernameEL);


    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }

}