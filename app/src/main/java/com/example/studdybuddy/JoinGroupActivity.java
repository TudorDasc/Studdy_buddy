package com.example.studdybuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Bundle;

import com.example.studdybuddy.Models.Message;
import com.example.studdybuddy.Models.User;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class JoinGroupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.join_group);
        Context context = getApplicationContext();
        FirebaseAuth fAuth = FirebaseAuth.getInstance();
        DatabaseReference fDatabase = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");

        ActionBar actionBar = getSupportActionBar();
        actionBar.setTitle("Join group");

        EditText groupCode = findViewById(R.id.groupCode);
        Button joinGroup = findViewById(R.id.joinGroupButton);

        joinGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String input = groupCode.getText().toString();

                if (input.length() == 6) {
                    String uid = fAuth.getCurrentUser().getUid();


                    fDatabase.child("users").child(uid).child("groups").child(input).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                Toast.makeText(context, "You are already in this group", Toast.LENGTH_SHORT).show();
                            } else {
                                fDatabase.child("groups").child(input).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (snapshot.exists()) {
                                            fDatabase.child("users").child(uid).child("groups").push().setValue(input);
                                            fDatabase.child("groups").child(input).child("members").push().setValue(uid);
                                            Toast.makeText(context, "Successfully joined the group", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(context, "Group does not exist", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        Toast.makeText(context, "Failed to join the group", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(context, "Failed to join the group", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(context, "Enter a valid group code", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}