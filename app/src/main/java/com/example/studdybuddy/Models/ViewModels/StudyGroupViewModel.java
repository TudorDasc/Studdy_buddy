package com.example.studdybuddy.Models.ViewModels;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.studdybuddy.Models.MeetingData;
import com.example.studdybuddy.Models.UploadedNote;
import com.example.studdybuddy.Models.User;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class StudyGroupViewModel extends ViewModel {

    public static String TAG = "StudyGroupViewModel";

    private final String groupID;
    private MutableLiveData<HashMap<String, String>> currentMembersData;
    private MutableLiveData<ArrayList<MeetingData>> currentMeetingsData;
    private MutableLiveData<ArrayList<UploadedNote>> currentNotesData;
    private MutableLiveData<String> ownerId;
    private DatabaseReference dbGroupRef; // reference in the DB to the group
    private DatabaseReference dbRef;

    private ValueEventListener notesEventListener;
    private ValueEventListener usersEventListener;
    private ValueEventListener meetingsEventListener;

    StudyGroupViewModel(String groupID) {
        this.groupID = groupID;
        dbRef =  FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");
        dbGroupRef = dbRef
                .child("groups").child(groupID);

        currentMembersData = new MutableLiveData();
        currentMeetingsData = new MutableLiveData();
        currentNotesData = new MutableLiveData<>();
        ownerId = new MutableLiveData<>();

        fetchGroupOwnerId();
        fetchGroupMembers();
        fetchGroupMeetings();
        fetchGroupNotes();
    }

    public String getGroupID() {
        return groupID;
    }

    public MutableLiveData<String> getOwnerId() {
        if  (ownerId == null) {
            ownerId = new MutableLiveData();
        }

        return ownerId;
    }

    public MutableLiveData<HashMap<String, String>> getCurrentMembersData() {
        if  (currentMembersData == null) {
            currentMembersData = new MutableLiveData<HashMap<String, String>>();
        }

        return currentMembersData;
    }

    public MutableLiveData<ArrayList<MeetingData>>getCurrentMeetingsData() {
        if  (currentMeetingsData == null) {
            currentMeetingsData = new MutableLiveData<>();
        }

        return currentMeetingsData;
    }

    public MutableLiveData<ArrayList<UploadedNote>> getCurrentNotesData() {
        if  (currentNotesData == null) {
            currentNotesData = new MutableLiveData<>();
        }
        return currentNotesData;
    }

    public String getUserNameById(String id) {
        String name = currentMembersData.getValue().get(id);

        if(name == null) {
            return "UNKNOWN";
        }

        return name;
    }

    private void fetchGroupOwnerId() {

        dbGroupRef.child("ownerId").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String groupOwnerId = "";

                if(!snapshot.exists()) {
                    Log.d("StudyGroupViewModel", "Group does not have an owner");
                    ownerId.setValue(groupOwnerId);
                    return;
                }

                groupOwnerId = (String) snapshot.getValue();
                ownerId.setValue(groupOwnerId);
                Log.d("StudyGroupViewModel", "Group owner retrieved from database " + groupOwnerId);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("StudyGroupViewModel", error.getDetails());
            }
        });
    }

    private void fetchGroupMeetings() {
//        HashMap<String, MeetingData> meetingsData = new HashMap<>();
        ArrayList<MeetingData> meetingsData = new ArrayList<>();

        Log.d("StudyGroupViewModel", "Fetching meetings...");

        meetingsEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                meetingsData.clear();

                MeetingData meeting;

                for(DataSnapshot ds: snapshot.getChildren()) {
                    meeting = ds.getValue(MeetingData.class);
                    meetingsData.add( meeting);
                }

                Log.d("StudyGroupViewModel", "Meetings fetched from database");
                currentMeetingsData.setValue(meetingsData);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d(TAG, "onCancelled: "+ error.getDetails());
            }
        };
        

        Query sortedMeetingsQuery = dbGroupRef.child("meetings").orderByChild("date/time");
        sortedMeetingsQuery.addValueEventListener(meetingsEventListener);
    }

    private void fetchGroupMembers() {
        // TODO: will fetch users from DB
        HashMap<String, String> membersData = new HashMap<>();

        Log.d("StudyGroupViewModel", "Fetching members...");

        // grabbing the uids temporarily to later match them with names
        usersEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<String> tempUserIds = new ArrayList<>();

                for(DataSnapshot ds: snapshot.getChildren()) {
                    tempUserIds.add((String) ds.getValue());
                }

                Log.d("StudyGroupViewModel", "User IDs fetched from database");

                // looping through the users to match with uids
                dbRef.child("users").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        User tempUser;
                        HashMap<String, User> tempUserMap = new HashMap<>();

                        for(DataSnapshot ds: snapshot.getChildren()) {
                            tempUser = ds.getValue(User.class);
                            tempUserMap.put(ds.getKey(), tempUser);
                        }

                        Log.d("StudyGroupViewModel", "Temp Users fetched from database");

                        for(String uid: tempUserIds) {
                            if(tempUserMap.get(uid) == null) {
                                Log.d("StudyGroupViewModel", "User " + uid + " does not exist");
                                continue;
                            }

                            membersData.put(uid, tempUserMap.get(uid).getName());
                        }

                        currentMembersData.setValue(membersData);
                        Log.d("StudyGroupViewModel", "Members fetched and loaded into LiveData");

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.d("StudyGroupViewModel", error.getDetails());
                    }
                });

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("StudyGroupViewModel", error.getDetails());
            }
        };

        dbGroupRef.child("members").addValueEventListener(usersEventListener);


    }

    private void fetchGroupNotes() {
        ArrayList<UploadedNote> notesMap = new ArrayList<>();
        Log.d("StudyGroupViewModel", "Fetching notes from database...");

        notesEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UploadedNote note;
                notesMap.clear();

                for(DataSnapshot ds: snapshot.getChildren()) {
                    note = ds.getValue(UploadedNote.class);
                    notesMap.add(note);
                }

                Log.d("StudyGroupViewModel", "Finished fetching notes from database...");
                currentNotesData.setValue(notesMap);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("StudyGroupViewModel", error.getDetails());
            }
        };

        dbGroupRef.child("notes").addValueEventListener(notesEventListener);

    }

    public DatabaseReference getDbGroupRef() {
        return dbGroupRef;
    }

    @Override
    protected void onCleared() {
        super.onCleared();

        // clear notes event listener
        dbGroupRef.child("notes").removeEventListener(notesEventListener);
        dbGroupRef.child("members").removeEventListener(usersEventListener);
        dbGroupRef.child("meetings").removeEventListener(meetingsEventListener);

        Log.d(TAG, "onCleared: Cleared event listeners");
    }
}
