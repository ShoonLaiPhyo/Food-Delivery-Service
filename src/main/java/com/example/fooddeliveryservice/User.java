package com.example.fooddeliveryservice;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class User {
    private int uid;
    private String uname;
    private String uemail;
    private String uphone;
    private String upassword;
    private String profilePicturePath;
    private String city;


    public User(int uid, String uname, String uemail, String uphone, String profilePicturePath,String city) {
        this.uid = uid;
        this.uname = uname;
        this.uemail = uemail;
        this.uphone = uphone;
        this.profilePicturePath = profilePicturePath;
        this.city=city;
    }

    public User(int uid, String uname, String uemail, String uphone, String upassword,String city, String profilePicturePath) {
        this.uid = uid;
        this.uname = uname;
        this.uemail = uemail;
        this.uphone = uphone;
        this.upassword = upassword;
        this.city=city;
        this.profilePicturePath = profilePicturePath;

    }

    public User() {

    }

    public User(int id, String userName, String uemail, String phone,String city) {
        this.uid = id;
        this.uname = userName;
        this.uemail = uemail;
        this.uphone = phone;
        this.city =city;
    }

    public ImageView getProfile_picture() {
        try {
            Image img = new Image("file:" + profilePicturePath, 50, 50, true, true);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(50);
            iv.setFitHeight(50);
            return iv;
        } catch (Exception e) {
            return new ImageView(); // fallback
        }
    }

    // Getters and Setters
    public int getUid() {
        return uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public String getUname() {
        return uname;
    }

    public void setUname(String uname) {
        this.uname = uname;
    }

    public String getUemail() {
        return uemail;
    }

    public void setUemail(String uemail) {
        this.uemail = uemail;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getUphone() {
        return uphone;
    }

    public void setUphone(String uphone) {
        this.uphone = uphone;
    }

    public String getUpassword() {
        return upassword;
    }

    public void setUpassword(String upassword) {
        this.upassword = upassword;
    }

    public String getProfilePicturePath() {
        return profilePicturePath;
    }

    public void setProfilePicturePath(String profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }
}