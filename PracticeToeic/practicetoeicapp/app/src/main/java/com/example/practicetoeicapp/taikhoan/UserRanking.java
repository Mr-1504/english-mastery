package com.example.practicetoeicapp.taikhoan;

import com.google.firebase.database.PropertyName;

public class UserRanking {

    private String lastName;
    private String firstName;
    private String email;
    @PropertyName("sdt")
    private String phone;
    private long point;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @PropertyName("sdt")
    public String getPhone() {
        return phone;
    }

    @PropertyName("sdt")
    public void setPhone(String phone) {
        this.phone = phone;
    }

    public long getPoint() {
        return point;
    }

    public void setPoint(Long point) {
        this.point = point;
    }
}
