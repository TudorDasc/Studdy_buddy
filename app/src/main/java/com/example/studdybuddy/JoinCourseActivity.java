package com.example.studdybuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.studdybuddy.Models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

public class JoinCourseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.join_course);
        Context context = getApplicationContext();
        FirebaseAuth fAuth = FirebaseAuth.getInstance();
        DatabaseReference fDatabase = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");

        ActionBar actionBar = getSupportActionBar();
        actionBar.setTitle("Join course");

        EditText courseCode = findViewById(R.id.courseCode);
        Button joinCourse = findViewById(R.id.joinCourseButton);

        joinCourse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String input = courseCode.getText().toString().toUpperCase(Locale.ROOT);

                if (input.length() == 5) {
                    String uid = fAuth.getCurrentUser().getUid();


                    fDatabase.child("users").child(uid).child("courses").child(input).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                Toast.makeText(context, "You are already in this course", Toast.LENGTH_SHORT).show();
                            } else {
                                fDatabase.child("courses").child(input).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (snapshot.exists()) {
                                            fDatabase.child("users").child(uid).child("courses").child(input).setValue("vlbad");
                                            fDatabase.child("courses").child(input).child("members").push().setValue(uid);
                                            Toast.makeText(context, "Successfully joined the course", Toast.LENGTH_SHORT).show();
                                            finish();
                                        } else {
                                            Toast.makeText(context, "Course does not exist", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        Toast.makeText(context, "Failed to join the course", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(context, "Failed to join the course", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(context, "Enter a valid course code", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}