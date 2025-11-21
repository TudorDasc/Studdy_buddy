package com.example.studdybuddy.HomeScreen;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.studdybuddy.New.Course;
import com.example.studdybuddy.R;
import com.example.studdybuddy.selected_course;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class courses extends Fragment {

    private static final String TAG = "courses";

    private DatabaseReference fDatabase;
    private ArrayList<Course> coursesCollection;
    private RVCoursesAdapter adapter;

    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    public courses() {
        // Required empty public constructor
    }

    public static courses newInstance(String param1, String param2) {
        courses fragment = new courses();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        coursesCollection = new ArrayList();
        fDatabase = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");

        getUsersJoinedCourses();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView coursesRV = view.findViewById(R.id.joinedCoursesRV);
        adapter = new RVCoursesAdapter(getContext(), coursesCollection);
        coursesRV.setAdapter(adapter);
    }

    private void getUsersJoinedCourses() {
        fDatabase.child("users").child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child("courses").addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                String courseId =  snapshot.getValue().toString();

                if(courseId != null && snapshot.getKey() != null) {
                    Course course = new Course();
                    course.setCourseCode(snapshot.getKey());
                    course.setCourseName(courseId);
                    coursesCollection.add(course);
                    Log.d(TAG, "Group id fetched " + courseId);
                }

                adapter.notifyDataSetChanged();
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
        });
    }
}

class RVCoursesAdapter extends RecyclerView.Adapter<RVCoursesAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Course> courses;

    public RVCoursesAdapter(Context context, ArrayList<Course> courses) {
        this.context = context;
        this.courses = courses;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.row_group_courses, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.coursesIdTV.setText(courses.get(position).getCourseName());

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, selected_course.class);
            intent.putExtra("COURSE_ID", courses.get(position).getCourseCode());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    public class ViewHolder extends  RecyclerView.ViewHolder {

        private TextView coursesIdTV;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            coursesIdTV = itemView.findViewById(R.id.courseIdTV);
        }
    }
}