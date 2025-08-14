package com.example.booksearchapp;

public class Member {
    public String username;
    public String firstname;
    public String lastname;
    public String email;
    public String contact;
    public String membership_end_date;

    public Member() {}

    public Member(String username, String firstname, String lastname,
                  String email, String contact, String membership_end_date) {
        this.username = username;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.contact = contact;
        this.membership_end_date = membership_end_date;
    }

    @Override
    public String toString() {
        return firstname + " " + lastname + " (" + username + "), " +
                "Email: " + email + ", Contact: " + contact +
                (membership_end_date != null ? ", Ends: " + membership_end_date : "");
    }
}
