package com.example.studdybuddy.Models;

import androidx.annotation.NonNull;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;


public class GroupDataHelper implements Iterable<User>, Serializable {
    private final int groupID;
    private ArrayList<User> memberData;
    private ArrayList<MeetingData> meetingData;
    private DatabaseReference dbRef; // reference in the DB to the group
    private int memberCount = 0;
    private int meetingsCount = 0;


    public GroupDataHelper(int groupID) {
        this.groupID = groupID;
        memberData = new ArrayList<User>();
        meetingData = new ArrayList<MeetingData>();
        dbRef = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app")
                .child("groups").child(Integer.toString(groupID));

        fetchGroupMembers();
        fetchMeetings();
    }

    public void fetchGroupMembers() {
        // TODO: will fetch users from DB
        memberData.add(new User("3213", "Joe", "joe@gmail.com",""));
        memberData.add(new User("1234", "AAAa", "aaa@gmail.com",""));

        memberCount = memberData.size();
    }

    public void fetchMeetings() {

        // TODO: will fetch meetings from DB
//        meetingData.add(new MeetingData(4324, "Meeting with Tutor", "10/02/2022", "Online"));
//        meetingData.add(new MeetingData(4324, "Meeting with Tutor", "10/02/2022", "Online"));
//        meetingData.add(new MeetingData(4324, "Meeting with Tutor", "10/02/2022", "Online"));
//        meetingData.add(new MeetingData(4324, "Meeting with Tutor", "10/02/2022", "Online"));

        meetingsCount = meetingData.size();
    }

    public int getMemberCount() {
        return this.memberCount;
    }
    public int getMeetingsCount() {
        return this.meetingsCount;
    }

    public int getGroupID() {
        return groupID;
    }

    public MeetingData getMeeting(int position) { return meetingData.get(position); }

    public User getMember(int position) {
        return memberData.get(position);
    }

    public DatabaseReference getDbRef() {
        return dbRef;
    }

    @NonNull
    @Override
    public Iterator<User> iterator() {
        return this.memberData.iterator();
    }

}
