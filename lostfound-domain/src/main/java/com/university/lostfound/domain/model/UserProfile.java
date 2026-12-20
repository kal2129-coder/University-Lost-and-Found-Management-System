
package com.university.lostfound.domain.model;

public class UserProfile {

    private int userId;
    private String fullName;
    private String email;
    private String role;

    public UserProfile(int userId, String fullName, String email, String role) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new IllegalArgumentException(
                    "Name must contain at least 2 characters.");
        }

        this.fullName = fullName.trim();
    }

    public boolean isValid() {
        return userId > 0
                && fullName != null
                && fullName.trim().length() >= 2
                && email != null
                && email.contains("@")
                && role != null
                && !role.isBlank();
    }
}
