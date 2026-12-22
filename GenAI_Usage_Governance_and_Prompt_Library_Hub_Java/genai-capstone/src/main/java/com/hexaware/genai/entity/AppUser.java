package com.hexaware.genai.entity;

public class AppUser {
    private int userId;
    private int departmentId;
    private String fullName;
    private String email;
    private String role;

    public AppUser() { }

    public AppUser(int userId, int departmentId, String fullName, String email, String role) {
        this.userId = userId;
        this.departmentId = departmentId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}