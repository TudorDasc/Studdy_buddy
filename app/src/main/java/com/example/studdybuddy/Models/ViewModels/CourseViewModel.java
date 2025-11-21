package com.example.studdybuddy.Models.ViewModels;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.studdybuddy.Models.Question;
import com.example.studdybuddy.New.Course;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class CourseViewModel extends ViewModel{

    private static final String TAG = "CourseViewModel";

    private String courseId;
    private DatabaseReference dbRefQuestions;
    private DatabaseReference dbRefCourse;
    private MutableLiveData<Course> courseData;
    private MutableLiveData<ArrayList<Question>> questions;
    private MutableLiveData<Long> groupTutorPoints;
    private MutableLiveData<Long> userPoints;

    // listeners
    private ValueEventListener groupDataEL;
    private ChildEventListener questionsEL;
    private ValueEventListener pointsEL;

    public CourseViewModel(String courseId) {
        this.courseId = courseId;
        this.dbRefCourse = FirebaseDatabase.getInstance()
                .getReference().child("courses").child(courseId);
        this.dbRefQuestions = FirebaseDatabase.getInstance()
                .getReference("questions").child(courseId);
        this.courseData = new MutableLiveData<>();
        this.questions = new MutableLiveData<>();
        this.groupTutorPoints = new MutableLiveData<>();
        this.userPoints = new MutableLiveData<>();

        fetchCourseData();
        fetchQuestions();
        getCourseTutorPoints();
        fetchUserPoints();
    }

    public String getCourseId() { return courseId;}

    public DatabaseReference getDbRefQuestions() {
        return dbRefQuestions;
    }

    public DatabaseReference getDbRefCourse() {
        return dbRefCourse;
    }

    public MutableLiveData<Course> getCourseData() {
        if(courseData == null) {
            courseData = new MutableLiveData<>();
        }

        return courseData;
    }

    public MutableLiveData<Long> getGroupTutorPoints() {
        return groupTutorPoints;
    }

    public MutableLiveData<Long> getUserPoints() {
        return userPoints;
    }

    public MutableLiveData<ArrayList<Question>> getQuestions() {
        if(questions == null) {
            questions = new MutableLiveData<>();
        }

        return questions;
    }

    private void fetchCourseData() {

        groupDataEL = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Course course = new Course();
                if(snapshot.exists()) {

                    course = snapshot.getValue(Course.class);
                    courseData.setValue(course);
                    Log.d(TAG, "onDataChange: course data fetched from the database");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d(TAG, "onCancelled: failed to fetch course data from db");
            }
        };

        Log.d(TAG, "fetchGroupData: fetching course data from database");
        dbRefCourse.addValueEventListener(groupDataEL);
    }

    private void fetchQuestions() {
        ArrayList<Question> tempQuestions = new ArrayList<>();

        questionsEL = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                Question question;
                if(snapshot.exists()) {
                    question = snapshot.getValue(Question.class);
                    tempQuestions.add(question);
                }

                Log.d(TAG, "onDataChange: fetched question/s from database");
                questions.setValue(tempQuestions);
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {

            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {

            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };

        Log.d(TAG, "fetchQuestions: fetching questions from database");
        dbRefQuestions.addChildEventListener(questionsEL);
    }

    private void getCourseTutorPoints() {
        String UserID = FirebaseAuth.getInstance().getCurrentUser().getUid();

        dbRefCourse.child("tutorPoints")
                .addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.d(TAG, "onDataChange: no tutor points");
                    return;
                }

                long tutorPoints = ((long) snapshot.getValue());
                Log.d(TAG, "onDataChange: tutor points " + tutorPoints);
                groupTutorPoints.setValue(tutorPoints);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d(TAG, error.getDetails());
            }
        });

    }

    private void fetchUserPoints() {

        pointsEL = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()) {
                    Long points = (Long)snapshot.getValue();
                    userPoints.setValue(points);
                    Log.d(TAG, "onDataChange: Points updated for user: " + points);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };

        dbRefCourse.child("members")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child("tutorPoints")
                .addValueEventListener(pointsEL);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        dbRefCourse.removeEventListener(groupDataEL);
        dbRefQuestions.removeEventListener(questionsEL);
    }
}
