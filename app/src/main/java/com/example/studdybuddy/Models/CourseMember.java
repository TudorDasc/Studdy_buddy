package com.example.studdybuddy.Models;

public class CourseMember {
    private String uid;
    private int filePoints;
    private int tutorPoints;

    public CourseMember(String uid) {
        this.uid = uid;
        this.filePoints = 0;
        this.tutorPoints = 0;
    }

    public String getUid() {
        return uid;
    }

    public int getFilePoints() {
        return filePoints;
    }

    public int getTutorPoints() {
        return tutorPoints;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public void setFilePoints(int filePoints) {
        this.filePoints = filePoints;
    }

    public void setTutorPoints(int tutorPoints) {
        this.tutorPoints = tutorPoints;
    }
}
