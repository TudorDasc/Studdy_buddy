package com.example.studdybuddy.Models;

import java.util.Date;

public class MeetingData {

    private String id;
    private String title;
    private Date date; // change to Date
    private String location;

    public MeetingData() {}

    public MeetingData(String id, String title, Date date, String location) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Date getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String newLocation) {
        location = newLocation;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
