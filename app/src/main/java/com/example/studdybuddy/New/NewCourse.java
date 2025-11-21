package com.example.studdybuddy.New;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studdybuddy.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class NewCourse extends AppCompatActivity {

    private DatabaseReference dbReference;

    private EditText courseName, courseCode, courseFilePoints, courseTutorPoints;
    private Button createCourse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_course);

        // Set action bar
        ActionBar actionBar = getSupportActionBar();
        actionBar.setTitle("Create new course");
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeAsUpIndicator(R.drawable.backbuttonicon);

        // Set firebase reference
        String url = "https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app";
        dbReference = FirebaseDatabase.getInstance()
                .getReferenceFromUrl(url).child("courses");

        // Attach id's to buttons and input / outputs
        courseName = (EditText) findViewById(R.id.newCourseName);
        courseCode = (EditText) findViewById(R.id.newCourseCode);
        courseFilePoints = (EditText) findViewById(R.id.newCourseFilePoints);
        courseTutorPoints = (EditText) findViewById(R.id.newCourseTutorPoints);
        createCourse = (Button) findViewById(R.id.newCourseCreate);

        createCourse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createNewCourse();
            }
        });
    }

    public void createNewCourse() {
        // Get input values
        String setCourseName = courseName.getText().toString();
        if (setCourseName.matches("")) {
            setCourseName = "New course";
        }
        String setCourseCode = courseCode.getText().toString();
        if (setCourseCode.matches("")) {
            setCourseCode = "00000";
        }
        String stringFilePoints = courseFilePoints.getText().toString();
        int setFilePoints = 25;
        if (!stringFilePoints.matches("")) {
            setFilePoints = Integer.parseInt(stringFilePoints);
        }
        String stringTutorPoints = courseTutorPoints.getText().toString();
        int setTutorPoints = 1000;
        if (!stringTutorPoints.matches("")) {
            setTutorPoints = Integer.parseInt(stringTutorPoints);
        }

        // Toast for group created
        Toast toast = Toast.makeText(getApplicationContext(),
                "New course created", Toast.LENGTH_SHORT);

        // Enter new chat in database
        Course newCourse = new Course(setCourseCode, setCourseName, setFilePoints, setTutorPoints);
        dbReference.child(String.valueOf(setCourseCode)).setValue(newCourse)
                .addOnSuccessListener(unused -> {
                    Log.d("New.NewCourse", "Course added succesfully to database");
                    toast.show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.d("New.NewCourse", "Error while adding course to database: "
                            + e.getMessage());
                });;
    }
}