package com.example.practicetoeicapp.taikhoan;

public class UserRanking {

    private String lastName;
    private String firstName;
    private String email;
    private String sdt;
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

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public long getPoint() {
        return point;
    }

    public void setPoint(Long point) {
        this.point = point;
    }
}
