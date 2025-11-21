package com.example.studdybuddy.New;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import yuku.ambilwarna.AmbilWarnaDialog;
import android.widget.Toast;

import android.os.Bundle;
import android.widget.EditText;

import com.example.studdybuddy.R;
import com.google.android.gms.common.internal.safeparcel.SafeParcelable;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Random;

public class NewChat extends AppCompatActivity {

    private DatabaseReference dbReference;

    private EditText groupName, groupSize, groupDistance;
    private Button pickColor, createChat;
    private CardView colorPreview;
    private int pickedColor, chatID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_chat);

        // Set action bar
        ActionBar actionBar = getSupportActionBar();
        actionBar.setTitle("Create new chat");
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeAsUpIndicator(R.drawable.backbuttonicon);

        // Attach id's to buttons and input / outputs
        groupName = (EditText) findViewById(R.id.newChatName);
        pickColor = (Button) findViewById(R.id.newChatPickColor);
        colorPreview = (CardView) findViewById(R.id.newChatPreviewColor);
        groupSize = (EditText) findViewById(R.id.newChatSize);
        groupDistance = (EditText) findViewById(R.id.newChatDistance);
        createChat = (Button) findViewById(R.id.newChatCreate);

        // Set firebase reference
        String url = "https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app";
        dbReference = FirebaseDatabase.getInstance()
                .getReferenceFromUrl(url);

        // Set default color
        pickedColor = 0;

        pickColor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickNewColor();
            }
        });

        createChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createNewChat();
            }
        });
    }

    // Open color picker and set new value
    public void pickNewColor() {
        AmbilWarnaDialog colorPicker = new AmbilWarnaDialog(this,
                pickedColor,
                new AmbilWarnaDialog.OnAmbilWarnaListener() {
                    @Override
                    public void onCancel(AmbilWarnaDialog dialog) {
                    }

                    @Override
                    public void onOk(AmbilWarnaDialog dialog, int color) {
                        pickedColor = color;
                        colorPreview.setCardBackgroundColor(color);
                    }
                });
        colorPicker.show();
    }

    // Create new chat in database
    public void createNewChat() {
        // Create ID for chat
        chatID = new Random().nextInt(899999) + 100000;

        // Get input values
        String setGroupName = groupName.getText().toString();
        if (setGroupName.matches("")) {
            setGroupName = "New group";
        }
        String stringGroupSize = groupSize.getText().toString();
        int setGroupSize = 10;
        if (!stringGroupSize.matches("")) {
            setGroupSize = Integer.parseInt(stringGroupSize);
        }
        String stringGroupDistance = groupDistance.getText().toString();
        int setGroupDistance = 10;
        if (!stringGroupDistance.matches("")) {
            setGroupDistance = Integer.parseInt(stringGroupDistance);
        }

        // Toast for group created
        Toast toast = Toast.makeText(getApplicationContext(),
                "New chat created", Toast.LENGTH_SHORT);

        // Create list with members
        // The first member will be the one who created the group
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        ArrayList<String> members = new ArrayList<>();
        members.add(uid);

        // Enter new chat in database
        Chat newChat = new Chat(chatID, setGroupName, pickedColor, setGroupSize, setGroupDistance, members, uid);
        dbReference.child("groups").child(String.valueOf(chatID)).setValue(newChat)
                .addOnSuccessListener(unused -> {
                    Log.d("New.NewChat", "Chat added succesfully to database");
                    toast.show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.d("New.NewChat", "Error while adding chat to database: "
                            + e.getMessage());
                });

        // Add chat id to user's profile
        dbReference.child("users").child(uid).child("groups").push()
                .setValue(chatID)
                .addOnSuccessListener(unused -> {
                    Log.d("New.NewChat", "Chat added successfully to user's profile");
                })
                .addOnFailureListener(e -> {
                    Log.d("New.NewChat", "Error while adding chat to user's profile");
                });
    }
}