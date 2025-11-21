package com.example.studdybuddy.New;

import java.util.ArrayList;

public class Chat {

    private int chatID;
    private String chatName;
    private int themeColor;
    private int size;
    private int distance;
    private ArrayList<String> members;
    private String ownerid;

    public Chat(){
        // Required empty public constructor
    }

    public Chat(int chatID, String name, int theme, int size, int distance,
                ArrayList<String> members, String ownerId) {
        this.chatID = chatID;
        this.chatName = name;
        this.themeColor = theme;
        this.size = size;
        this.distance = distance;
        this.members = members;
        this.ownerid = ownerId;
    }

    public int getChatID() {
        return chatID;
    }

    public void setChatID(int chatID) {
        this.chatID = chatID;
    }

    public String getChatName() {
        return chatName;
    }

    public void setChatName(String chatName) {
        this.chatName = chatName;
    }

    public int getThemeColor() {
        return themeColor;
    }

    public void setThemeColor(int themeColor) {
        this.themeColor = themeColor;
    }

    public int getSize() {
        return size;
    }

    public ArrayList<String> getMembers() {
        return members;
    }

    public void setMembers(ArrayList<String> members) {
        this.members = members;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getDistance() {
        return distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public String getOwnerId() {
        return ownerid;
    }
}
