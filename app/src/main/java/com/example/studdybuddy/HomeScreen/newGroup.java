package com.example.studdybuddy.HomeScreen;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studdybuddy.JoinCourseActivity;
import com.example.studdybuddy.JoinGroupActivity;
import com.example.studdybuddy.MainActivity;
import com.example.studdybuddy.Models.User;
import com.example.studdybuddy.New.JoinChat;
import com.example.studdybuddy.New.JoinCourse;
import com.example.studdybuddy.New.NewChat;
import com.example.studdybuddy.New.NewCourse;
import com.example.studdybuddy.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link newGroup#newInstance} factory method to
 * create an instance of this fragment.
 */
public class newGroup extends Fragment {

    private DatabaseReference dbReference;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private String uid;
    private Boolean isAdmin;
    private TextView courseWarning;

    private Button newChatButton, joinChatButton, newCourseButton, joinCourseButton;

    public newGroup() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment newGroup.
     */
    // TODO: Rename and change types and number of parameters
    public static newGroup newInstance(String param1, String param2) {
        newGroup fragment = new newGroup();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_new_group, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        newChatButton = (Button) view.findViewById(R.id.newChat);
        newChatButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openNewChat();
            }
        });

        joinChatButton = (Button) view.findViewById(R.id.joinChat);
        joinChatButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openJoinChat();
            }
        });

        courseWarning = (TextView) view.findViewById(R.id.newCourseWarning);
        newCourseButton = (Button) view.findViewById(R.id.newCourse);
        newCourseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openNewCourse();
            }
        });

        joinCourseButton = (Button) view.findViewById(R.id.joinCourse);
        joinCourseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openJoinCourse();
            }
        });

        // Get current user ID
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Set firebase reference
        String url = "https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app";
        dbReference = FirebaseDatabase.getInstance()
                .getReferenceFromUrl(url);

        dbReference.child("users").child(uid).child("admin").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                setAdmin(snapshot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    public void openNewChat() {
        Intent intent = new Intent(getContext(), NewChat.class);
        startActivity(intent);
    }

    public void openJoinChat() {
        Intent intent = new Intent(getContext(), JoinGroupActivity.class);
        startActivity(intent);
    }

    public void openNewCourse() {
        Intent intent = new Intent(getContext(), NewCourse.class);
        startActivity(intent);
    }

    public void openJoinCourse() {
        Intent intent = new Intent(getContext(), JoinCourseActivity.class);
        startActivity(intent);
    }

    public void setAdmin(DataSnapshot snapshot) {
        isAdmin = false;
        // this check is requires as some existing users dont have the "admin" field
        // in database
        if(snapshot.getValue() == null) {
            Log.d("newGroupFragment", "User does not have an 'admin' field in the database");
        } else {
            if (snapshot.getValue().equals(true)) {
                isAdmin = true;
            }
        }


        // Check if user is an admin to enable / disable new course
        if (isAdmin == false) {
            newCourseButton.setEnabled(false);
            courseWarning.setVisibility(View.VISIBLE);
            return;
        }

        newCourseButton.setEnabled(true);
        courseWarning.setVisibility(View.INVISIBLE);

    }
}