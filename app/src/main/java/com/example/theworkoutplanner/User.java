package com.example.theworkoutplanner;

/**
 * User data model used for authentication.
 * The security answer acts as an extra factor on login.
 */
public class User {

    private long id;
    private String username;
    private String password;
    private String securityAnswer;

    public User() {
    }

    public User(long id, String username, String password, String securityAnswer) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.securityAnswer = securityAnswer;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSecurityAnswer() {
        return securityAnswer;
    }

    public void setSecurityAnswer(String securityAnswer) {
        this.securityAnswer = securityAnswer;
    }
}
