package com.example.studdybuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.studdybuddy.Models.Question;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class post_question extends AppCompatActivity {

    private static final String TAG = "post_question";
    Button post_question_but;
    private EditText questionContent;
    private EditText questionTitle;

    private DatabaseReference mDatabase;
    private String groupId;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_question);

        if (savedInstanceState == null) {
            Bundle extras = getIntent().getExtras();
            groupId = extras.getString(questions_posted_course.COURSE_ID);

        } else {
            groupId = savedInstanceState.getString(questions_posted_course.COURSE_ID);
        }

        post_question_but = findViewById(R.id.post_question_2);
        questionContent = findViewById(R.id.questionContentET);
        questionTitle = findViewById(R.id.questionTopicET);
        sharedPreferences = getSharedPreferences(getString(R.string.preference_file_key), MODE_PRIVATE);
        mDatabase = FirebaseDatabase.getInstance().getReference();

        post_question_but.setOnClickListener(l -> {
            postQuestion();
        });
    }

    private void postQuestion() {
        String title = questionTitle.getText().toString();
        String content = questionContent.getText().toString();

        Log.d(TAG, "postQuestion: " + groupId);

        String id = mDatabase.child("questions")
                .child(groupId)
                .push()
                .getKey();
        String author = sharedPreferences.getString("username", "Guest");
        Question question = new Question(id, author, title, content);

        mDatabase.child("questions").child(groupId).child(id).setValue(question)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(getApplicationContext(),"successfully posted question", Toast.LENGTH_SHORT ).show();
                Log.d(TAG, "onSuccess: successfully posted question " + id);
                finish();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onFailure: failed to post question " + e.getMessage());
                Toast.makeText(getApplicationContext(),"Failed to post question.\nTry again later", Toast.LENGTH_SHORT ).show();
            }
        });


    }

}