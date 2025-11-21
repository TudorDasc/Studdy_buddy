package com.example.studdybuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class addInvitation extends AppCompatActivity {

    private String courseId, uid, groupId;
    private int intGroupId;
    private boolean inGroup;
    private EditText groupCode;
    private Button addInv;
    private DatabaseReference dbReference, dbCourse;
    private ArrayList<String> groupsCollection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_invitation);

        Context context = getApplicationContext();

        groupsCollection = new ArrayList();

        // Get course ID
        Intent intent = getIntent();
        courseId = intent.getStringExtra("courseId");

        // Get current user ID
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Set firebase reference
        String url = "https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app";
        dbReference = FirebaseDatabase.getInstance()
                .getReferenceFromUrl(url);

        groupCode = (EditText) findViewById(R.id.groupId);
        addInv = (Button) findViewById(R.id.addInvitationButton);
        addInv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                groupId =  groupCode.getText().toString();
                intGroupId = Integer.parseInt(groupCode.getText().toString());

                inGroup = false;
                dbReference.child("users").child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                        .child("groups")
                        .addValueEventListener(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                groupsCollection.clear();

                                for (DataSnapshot ds: snapshot.getChildren()) {
                                    String dsGroupId = ds.getValue().toString();

                                    groupsCollection.add(dsGroupId);
                                }

                                for (String id : groupsCollection) {
                                    if (id.matches(groupId)) {
                                        inGroup = true;
                                    }
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                            }
                        });

                dbCourse = dbReference.child("courses").child(courseId).child("invitations");
                dbCourse.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            //int[] curInvitations = new int[(int)snapshot.getChildrenCount()];
                            boolean isInvited = false;
                            for (DataSnapshot ds : snapshot.getChildren()) {
                                if (ds.getValue().toString().matches(groupId)) {
                                    isInvited = true;
                                }
                            }

                            if (isInvited == true) {
                                Toast.makeText(context, "Invitation already exists", Toast.LENGTH_SHORT).show();
                            } else {
                                if (inGroup) {
                                    dbCourse.push().setValue(intGroupId);
                                    Toast.makeText(context, "Invitation added", Toast.LENGTH_SHORT).show();
                                    finish();
                                } else {
                                    Toast.makeText(context, "You are not in this group", Toast.LENGTH_SHORT).show();
                                }
                            }
                        } else {
                            if (inGroup) {
                                dbCourse.push().setValue(intGroupId);
                                Toast.makeText(context, "Invitation added", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(context, "You are not in this group", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
            }
        });
    }

    public void checkUserInGroup(String groupId) {
        inGroup = false;
        dbReference.child("users").child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child("groups")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        groupsCollection.clear();

                        for (DataSnapshot ds: snapshot.getChildren()) {
                            String dsGroupId = ds.getValue().toString();

                            groupsCollection.add(dsGroupId);
                        }

                        for (String id : groupsCollection) {
                            if (id.matches(groupId)) {
                                inGroup = true;
                                Toast.makeText(getApplicationContext(), String.valueOf(inGroup), Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }
}