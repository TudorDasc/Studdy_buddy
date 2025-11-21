package com.example.studdybuddy.New;

import java.util.ArrayList;

public class Course {

    private String courseCode;
    private String courseName;
    private int filePoints;
    private int tutorPoints;
    private ArrayList<String> courseAdmins;

    public Course() {
        // required empty public constructor
    }

    public Course(String courseCode, String courseName, int filePoints, int tutorPoints) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.filePoints = filePoints;
        this.tutorPoints = tutorPoints;
        this.courseAdmins = new ArrayList<>();
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getFilePoints() {
        return filePoints;
    }

    public void setFilePoints(int filePoints) {
        this.filePoints = filePoints;
    }

    public int getTutorPoints() {
        return tutorPoints;
    }

    public void setTutorPoints(int tutorPoints) {
        this.tutorPoints = tutorPoints;
    }

    public ArrayList<String> getCourseAdmins() {
        return courseAdmins;
    }

    public void setCourseAdmins(ArrayList<String> courseAdmins) {
        this.courseAdmins = courseAdmins;
    }

    public void addcourseAdmin(String adminId) {
        this.courseAdmins.add(adminId);
    }
}
