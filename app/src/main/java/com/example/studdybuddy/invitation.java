package com.example.studdybuddy;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.example.studdybuddy.New.NewChat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;


public class invitation extends Fragment {

    public static final String COURSE_ID = "COURSE_ID";

    private String mCourseId, uid;
    private Button addInv;
    private ListView invitationList;
    private ArrayList invitationCollection;
    private ArrayAdapter<String> adapter;
    private DatabaseReference dbReference, dbCourse;
    private FirebaseAuth fAuth;

    public invitation() {
        // Required empty public constructor
    }

    public static invitation newInstance(String courseId) {
        invitation fragment = new invitation();
        Bundle args = new Bundle();
        args.putString(COURSE_ID, courseId);

        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mCourseId = getArguments().getString(COURSE_ID);
        }

        invitationCollection = new ArrayList();

        // Set firebase reference
        String url = "https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app";
        dbReference = FirebaseDatabase.getInstance()
                .getReferenceFromUrl(url);

        fAuth = FirebaseAuth.getInstance();
        uid = fAuth.getCurrentUser().getUid();

        dbCourse = dbReference.child("courses").child(mCourseId).child("invitations");

        getInvitations();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_invitation, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        // Set adapter to list view
        invitationList = (ListView) view.findViewById(R.id.invitationList);
        adapter = new ArrayAdapter<String>(getActivity().getApplicationContext(),
                android.R.layout.simple_expandable_list_item_1,
                invitationCollection);
        invitationList.setAdapter(adapter);

        invitationList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                joinInvitation(invitationCollection.get(i).toString());
            }
        });

        addInv = (Button) view.findViewById(R.id.addInvitation);
        addInv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openAddInvitation();
            }
        });
    }

    public void openAddInvitation() {
        Intent intent = new Intent(getContext(), addInvitation.class);
        intent.putExtra("courseId", mCourseId);
        startActivity(intent);
    }

    public void getInvitations() {
        dbCourse.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                invitationCollection.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    invitationCollection.add(ds.getValue().toString());
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    public void joinInvitation(String groupId) {
        Context context = getContext();
        int intGroupId = Integer.parseInt(groupId);

        dbReference.child("users").child(uid).child("groups")
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean inGroup = false;

                for (DataSnapshot ds : snapshot.getChildren()) {
                    if (ds.getValue().toString().matches(groupId)) {
                        inGroup = true;
                    }
                }

                if (inGroup) {
                    Toast.makeText(getContext(), "You are already in this group", Toast.LENGTH_SHORT).show();
                } else {
                    dbReference.child("groups").child(groupId).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                dbReference.child("users").child(uid).child("groups").push().setValue(intGroupId);
                                dbReference.child("groups").child(groupId).child("members").push().setValue(uid);
                                Toast.makeText(getContext(), "Succesfully joined group", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getContext(), "Group does not exist", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(getContext(), "Failed to join group", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to join group", Toast.LENGTH_SHORT).show();
            }
        });
    }
}