package com.example.studdybuddy;

import static com.example.studdybuddy.Models.ViewModels.StudyGroupViewModel.TAG;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


import android.widget.ProgressBar;

import com.example.studdybuddy.Models.ViewModels.CourseViewModel;
import com.example.studdybuddy.Models.ViewModels.CourseViewModelFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.studdybuddy.Models.User;
import com.google.firebase.database.ChildEventListener;
import java.util.ArrayList;

public class info_course extends Fragment {

    public static final String COURSE_ID = "COURSE_ID";
    private static final String TAG = "info_course";
    private String courseID;
    private TextView courseIDtext;
    private DatabaseReference fDatabase;
    private ArrayList<User> tutorsCollection;
    private RVTutorsAdapter adapter;

    String courseName;
    Long afilepoints;
    Long filepoints;
    Long imagesPoints;
    ProgressBar bar1;
    ProgressBar bar2;
    Long usertutorPoints;
    private CourseViewModel model;
    TextView courseNametext;
    String UserID;
    DatabaseReference databaseReference;
    TextView postimages;
    TextView tutorrole;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState){

        // Necessary initializations
        View v = inflater.inflate(R.layout.fragment_info_course, container, false);

        return v;
    }

    public static info_course newInstance(String groupid) {

        Bundle args = new Bundle();
        args.putString(questions_posted_course.COURSE_ID, groupid);
        info_course fragment = new info_course();
        fragment.setArguments(args);
        return fragment;
    }

    public info_course(){
        //empty constructor needed
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            courseID = getArguments().getString(questions_posted_course.COURSE_ID);
        }
        tutorsCollection = new ArrayList();
        fDatabase = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");

        getTutors();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Button submit_tutor_but = view.findViewById(R.id.submit_tutor);

        model = new ViewModelProvider(requireActivity(), new CourseViewModelFactory(courseID)).get(CourseViewModel.class);
        courseIDtext = (TextView) view.findViewById(R.id.courseIDtext);
        courseIDtext.setText(courseID);

        submit_tutor_but.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tutor_request();
            }
        });

        RecyclerView tutorsRV = view.findViewById(R.id.TutorsRV);
        adapter = new RVTutorsAdapter(getContext(), tutorsCollection);
        tutorsRV.setAdapter(adapter);

        bar2 = (ProgressBar) view.findViewById(R.id.progress_tutor_role);
        bar1 = (ProgressBar) view.findViewById(R.id.progress_images);
        postimages = (TextView) view.findViewById(R.id.userfilepoints);
        tutorrole = (TextView) view.findViewById(R.id.tutorrole_text);

        courseNametext = (TextView) view.findViewById(R.id.courseName);
        getTutorPoints();
        getImagesPoints();

        setCourseName();
        getUserTutorPoints();
        getUserFilePoints();
        getUserFilePoints();

        model.getGroupTutorPoints().observe(getViewLifecycleOwner(), item -> {
            // TODO: temporary fix
            int indexPoints = tutorrole.getText().toString().indexOf("/");
            String points = tutorrole.getText().toString().substring(0, indexPoints);
            tutorrole.setText(points + "/" + item);

            model.getUserPoints().observe(getViewLifecycleOwner(), userPoints -> {
                Long tutorPoints = model.getGroupTutorPoints().getValue();
                Log.d(TAG, "onViewCreated: aa " + userPoints);
                Log.d(TAG, "onViewCreated: tutor point " + tutorPoints);
                if(userPoints >= tutorPoints) {
                    submit_tutor_but.setEnabled(true);
                    return;
                }

                submit_tutor_but.setEnabled(false);
            });
        });

    }


    public void tutor_request(){

        FirebaseDatabase.getInstance().getReference("courses/"
                + courseID + "/" + "members/" + FirebaseAuth.getInstance().getCurrentUser().getUid()
                + "/tutor").setValue("true");

        Toast.makeText(getContext(),"You have been promoted to tutor", Toast.LENGTH_SHORT).show();
//        else Toast.makeText(getContext(),"You do not have sufficient points", Toast.LENGTH_SHORT).show();
    }

    public void getTutors() {
        if ( fDatabase.child("courses").child(courseID).child("members")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child("tutor").equals("true")){
            fDatabase.child("courses").child(courseID).child("members").addChildEventListener(new ChildEventListener() {
                @Override
                public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                    String userName = snapshot.getValue().toString();

                    if (userName != null && snapshot.getKey() != null) {
                        User user = new User();
                        user.setName(userName);
                        tutorsCollection.add(user);
                        Log.d(TAG, "Group id fetched " + userName);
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
    private void getUserFilePoints() {
        DatabaseReference dbRef;
        DatabaseReference dbNameRef;

        UserID = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");
        dbNameRef = dbRef
                .child("courses");


        dbNameRef.child(courseID).child("members").child(UserID).child("filePoints").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.d("lala", "Group does not have an owner");
                    return;
                }

                afilepoints = (Long) snapshot.getValue();
                // update points on screen
                bar1.setProgress(afilepoints.intValue());
                postimages.setText(afilepoints+ "/"+ getImagesPoints());

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("info_course", error.getDetails());
            }
        });
    }

    public Long getImagesPoints() {
        DatabaseReference dbRef;
        DatabaseReference dbNameRef;

        UserID = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");
        dbNameRef = dbRef
                .child("courses");


        dbNameRef.child(courseID).child("filePoints").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.d("lala", "Group does not have an owner");
                    return;
                }

                imagesPoints = (Long) snapshot.getValue();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("info_course", error.getDetails());
            }
        });
        return imagesPoints;
    }

    public Long getTutorPoints() {
        DatabaseReference dbRef;
        DatabaseReference dbNameRef;

        UserID = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");
        dbNameRef = dbRef
                .child("courses");


        dbNameRef.child(courseID).child("tutorPoints").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.d("lala", "Group does not have an owner");
                    return;
                }

                usertutorPoints = (Long) snapshot.getValue();
                Log.d(TAG, "onDataChange: " + usertutorPoints);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("info_course", error.getDetails());
            }
        });
        return usertutorPoints;
    }


    public Long getUserTutorPoints() {
        DatabaseReference dbRef;
        DatabaseReference dbNameRef;

        UserID = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");
        dbNameRef = dbRef
                .child("courses");


        dbNameRef.child(courseID).child("members").child(UserID).child("tutorPoints").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.d("lala", "Group does not have an owner");
                    return;
                }

                filepoints = (Long) snapshot.getValue();

                bar2.setProgress(filepoints.intValue());
                tutorrole.setText(filepoints+ "/" + model.getGroupTutorPoints().getValue());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("info_course", error.getDetails());
            }
        });
        return filepoints;
    }

    public void setCourseName(){
        DatabaseReference dbRef;
        DatabaseReference dbNameRef;
        dbRef =  FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");
        dbNameRef = dbRef
                .child("courses");



        dbNameRef.child(courseID).child("courseName").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(!snapshot.exists()) {
//                    Log.d("lala", "Group does not have an owner");
                    return;
                }

                courseName = (String) snapshot.getValue();
                courseNametext.setText(courseName);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("info_course", error.getDetails());
            }
        });
    }
}

class RVTutorsAdapter extends RecyclerView.Adapter<RVTutorsAdapter.ViewHolder> {

    private Context context;
    private ArrayList<User> tutors;

    public RVTutorsAdapter(Context context, ArrayList<User> tutors) {
        this.context = context;
        this.tutors = tutors;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.row_group_courses, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RVTutorsAdapter.ViewHolder holder, int position) {
        holder.tutorsIdTV.setText(tutors.get(position).getName());

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, selected_course.class);
            //intent.putExtra("NAME", tutors.get(position).getName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return tutors.size();
    }

    public class ViewHolder extends  RecyclerView.ViewHolder {

        private TextView tutorsIdTV;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tutorsIdTV = itemView.findViewById(R.id.courseIdTV);
        }
    }
}