package com.example.studdybuddy.Models;

import java.io.Serializable;

public class User implements Serializable {
    private String id;
    private String name;
    private String email;
    private Boolean admin;
    private String profilePicture;

    public User() {
        // Required empty public constructor
    }

    
    public User(String id, String name, String email, String profilePicture) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.admin = false;
        this.profilePicture = profilePicture;
    }

    public String getId() {
        return id;
    }

    public void setID(String ID) {
        this.id = ID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getAdmin() {
        return admin;
    }

    public String getProfilePicture(){ return profilePicture; }

    public void setAdmin(Boolean admin) {
        this.admin = admin;
    }


}
