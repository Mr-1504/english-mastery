package com.example.practicetoeicapp.taikhoan;

import com.google.firebase.database.PropertyName;

public class User {
    @PropertyName("iduser")
    private String userId;
    private String lastName;
    private String firstName;
    private int Point;
    private String Email;
    @PropertyName("sdt")
    private String phone;
    private int Role;
    private String avatarUrl;

    public User() {
    }

    public User(String userId, String lastName, String firstName, int point, String email, String phone, int role) {
        this.userId = userId;
        this.lastName = lastName;
        this.firstName = firstName;
        Point = point;
        Email = email;
        this.phone = phone;
        this.Role = role;
    }

    @PropertyName("iduser")
    public String getUserId() {
        return userId;
    }

    @PropertyName("iduser")
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getFullName() {
        String last = lastName == null ? "" : lastName.trim();
        String first = firstName == null ? "" : firstName.trim();
        return (last + " " + first).trim();
    }

    public int getPoint() {
        return Point;
    }

    public void setPoint(int point) {
        Point = point;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    @PropertyName("sdt")
    public String getPhone() {
        return phone;
    }

    @PropertyName("sdt")
    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getRole() {
        return Role;
    }

    public void setRole(int role) {
        Role = role;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}
