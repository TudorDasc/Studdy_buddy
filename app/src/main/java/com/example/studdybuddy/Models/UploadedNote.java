package com.example.studdybuddy.Models;


import java.util.Date;

public class UploadedNote {

    public static String IMAGE_FILETYPE = "image/jpg";
    public static String DOC_FILETYPE = "application/pdf";

    private String url;
    private String author;
    private String fileName;
    private String fileType;
    private Date uploadTime;

    public UploadedNote() {}

    public UploadedNote(String url, String author, String fileName, String fileType, Date uploadTime) {
        this.url = url;
        this.author = author;
        this.fileName = fileName;
        this.fileType = fileType;
        this.uploadTime = uploadTime;
    }

    public String getUrl() {
        return url;
    }

    public String getAuthor() {
        return author;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFileType() {
        return fileType;
    }

    public Date getUploadTime() {
        return uploadTime;
    }
}
