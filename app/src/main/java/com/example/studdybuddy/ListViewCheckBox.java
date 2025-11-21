package com.example.studdybuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.ListView;
import android.widget.Toast;

import com.example.studdybuddy.HomeScreen.HomeScreenActivity;
import com.example.studdybuddy.Models.CourseMember;
import com.example.studdybuddy.New.Course;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ListViewCheckBox extends AppCompatActivity {

    private static final String TAG = "CourseSelectionActivity";
    // views
    ListView listViewData;
    Button confirmButton;
    DatabaseReference fDatabase;
    ActionBar actionBar;
    Context context = this;

    // hashmap that holds all courses stored in Firebase
    Map<String, String> coursesMap = new HashMap<>();
    // hashmap that holds selected courses
    Map<String, String> selectedCourses = new HashMap<>();

    ArrayAdapter<String> adapter;
    String[] arrayCourses = {"2IAB0 Data analytics for engineers"," 2ID50 Datamodelling and databases",
            "2IPC0 Programming methods", "2IS70 DBL App development", "2IX20 Software specification",
            "2IX30 Responsible Data Science", "2WF80 Introduction to cryptology",
            "4WBB0 Engineering design"," 2DBI00 Linear algebra and applications", "2IC30 Computer systems",
            "2IL50 Data structures","2ILX0 Tangible Computing", "2IOA0 DBL HTI + Webtech",
            "2IP90 Programming", "2IT60 Logic and set theory","2IT80 Introduction to discrete structures",
            "2IT90 Automata, language theory and complexity","2ITX0 Applied Logic",
            "3NAB0 Applied natural sciences conceptual", "2WF90 Algebra for security",
            "2WBB0  Calculus variant 2"};


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        MenuItem menuItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) menuItem.getActionView();
        searchView.setQueryHint("Type course name");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {

                return false;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        Map.Entry<String, String> entry;
        int id;

        id = item.getItemId();

        if(id == R.id.item_done){
            String itemSelected = "Selected items: \n";

            // reset selected courses array
            selectedCourses.clear();

            // TODO: this "for" could be added on the onClick for the button
            for(int i=0; i<listViewData.getCount(); i++){
                if (listViewData.isItemChecked(i)){
                    entry = (Map.Entry<String, String>)listViewData.getItemAtPosition(i);
                    selectedCourses.put(entry.getKey(), entry.getValue());
                    itemSelected += entry.getKey() + "\n";
                }
            }

            Toast.makeText(this, itemSelected,Toast.LENGTH_SHORT).show();
        }

        return super.onOptionsItemSelected(item);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_view_check_box);

        listViewData = findViewById(R.id.listView_data);
        confirmButton = findViewById(R.id.confirmCourseSelectionButton);
        actionBar = getSupportActionBar();

        actionBar.setTitle("Select Courses");
        actionBar.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.teal_200)));

        fDatabase = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");

        // get courses from Firabase
        fetchCoursesFromFirebase();

        confirmButton.setOnClickListener(view -> {
            addCoursesToUserDatabase();
            openActivity();
        });

    }

    /*
        Adds the courses to the users' course list in Firebase
     */
    private void addCoursesToUserDatabase() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = fDatabase.child("users").child(uid).child("courses");
        Map<String, Object> childUpdates = new HashMap<>();

        // add selected courses to DB
        ref.setValue(selectedCourses)
                .addOnSuccessListener(unused -> {
                    Log.d("CourseSelectionActivity", "Selected Courses added to DB: " + selectedCourses);
                }).addOnFailureListener(e -> {
            Log.d("CourseSelectionActivity", "Selected Courses FAILED to be added to database");
        });

        CourseMember currentUser = new CourseMember(FirebaseAuth.getInstance()
                .getCurrentUser().getUid());
        Log.d(TAG, "addCoursesToUserDatabase: Adding user to courses");
        for(String courseKey: selectedCourses.keySet()) {

            childUpdates.put("/courses/" + courseKey + "/members/" + currentUser.getUid() + "/",
                    currentUser);
        }
        Log.d(TAG, "addCoursesToUserDatabase: added user to selected courses");
        fDatabase.updateChildren(childUpdates);


    }

    public void openActivity(){
        Intent intent = new Intent(this, HomeScreenActivity.class);

        // clear back stack
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /*
    Fetches all the existing courses from the database
     */
    public void fetchCoursesFromFirebase() {

        fDatabase.child("courses").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if(!snapshot.exists()) {
                    Log.d("CourseSelectionActivity", "no courses fetched");
                    return;
                }

                Log.d("CourseSelectionActivity", "Fetching ALL courses from database... ");

                for(DataSnapshot ds: snapshot.getChildren()) {
                    Course course = ds.getValue(Course.class);
                    coursesMap.put(course.getCourseCode(), course.getCourseName());
                }

                //coursesMap = (Map<String, String>) snapshot.getValue();
                Log.d("CourseSelectionActivity", "Courses fetched from Firebase: " + coursesMap.toString());

                fetchSelectedCoursesFromDatabase();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    /*
        Fetches courses the user is already enrolled in
     */
    public void fetchSelectedCoursesFromDatabase() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = fDatabase.child("users").child(uid).child("courses");

        Log.d("CourseSelectionActivity", "Fetching selected courses for user: " + uid);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for(DataSnapshot ds: snapshot.getChildren()) {
                    selectedCourses.put(ds.getKey(), ds.getValue().toString());
                }

                Log.d("CourseSelectionActivity", "Existing courses fetched for user " + uid + " " + selectedCourses.toString());
                BaseAdapter adapter = new CourseListAdapter(coursesMap);
                listViewData.setAdapter(adapter);

                prefillCheckboxes();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    /*
    Prefills checkboxes with courses already entrolled in
     */
    private void prefillCheckboxes() {
        Map.Entry<String, String> item;
//        CheckedTextView itemView;

        for(int i=0; i<listViewData.getCount(); i++){
            item = (Map.Entry<String, String>)listViewData.getItemAtPosition(i);

            if (selectedCourses.get(item.getKey()) != null){
//                itemView = listViewData.getAdapter().getView(i, null, listViewData).findViewById(R.id.courseSelectionTV);
                listViewData.setItemChecked(i, true);
            }
        }

        Log.d("CourseSelectionActivity", "Course checkboxes prefilled");

    }

    private class CourseListAdapter extends BaseAdapter {

        private final ArrayList mData;


        public CourseListAdapter(Map<String, String> map) {
            mData = new ArrayList();
            mData.addAll(map.entrySet());
        }

        @Override
        public int getCount() {
            return mData.size();
        }

        @Override
        public Map.Entry<String, String> getItem(int position) {
            return (Map.Entry)mData.get(position);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            final View result;

            if (view == null) {
                result = LayoutInflater.from(viewGroup.getContext())
                        .inflate(R.layout.course_selection_row, viewGroup, false);
            } else {
                result = view;
            }

            CheckedTextView courseSelection = result.findViewById(R.id.courseSelectionTV);
            Map.Entry<String, String> item = getItem(i);

            courseSelection.setText(joinCourse(item));

            return result;
        }

        private String joinCourse(Map.Entry<String, String> item) {
            return item.getKey() + " " + item.getValue();
        }
    }


}

