package com.example.practicetoeicapp.taikhoan;

public class User {
    private String iduser;
    private String lastName;
    private String firstName;
    private int Point;
    private String Email;
    private String SDT;
    private int Role;
    private String avatarUrl;

    public User() {
    }

    public User(String iduser, String lastName, String firstName, int point, String email, String SDT, int role) {
        this.iduser = iduser;
        this.lastName = lastName;
        this.firstName = firstName;
        Point = point;
        Email = email;
        this.SDT = SDT;
        this.Role = role;
    }

    public String getIduser() {
        return iduser;
    }

    public void setIduser(String iduser) {
        this.iduser = iduser;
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

    public String getSDT() {
        return SDT;
    }

    public void setSDT(String SDT) {
        this.SDT = SDT;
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
