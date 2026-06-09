package com.bank.api_routing.dto;

public class UserResponse {

    private String id;
    private String email;
    private UserType role;
    private String accountNumber;
    private String userName;

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserType getRole() {
        return role;
    }

    public void setRole(UserType role) {
        this.role = role;
    }

    public UserResponse(String id, String email, UserType role, String accountNumber, String userName) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.accountNumber = accountNumber;
        this.userName = userName;
    }

    public UserResponse() {
    }

}
