package com.university.lostfound.domain.model;


import java.time.LocalDateTime;

public class Notification {

    private int notificationId;
    private int userId;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;

    public Notification(int notificationId, int userId, String message) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.message = message;
        this.read = false;
        this.createdAt = LocalDateTime.now();
    }

    public int getNotificationId() {
        return notificationId;

 feature/user-profile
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
 main
    }

    public int getUserId() {
        return userId;
    }

kalkidan
    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void markAsRead() {
        this.read = true;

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
            throw new IllegalArgumentException("Name must contain at least 2 characters.");
        }
        this.fullName = fullName.trim();
 main
    }

    public boolean isValid() {
        return userId > 0
 kalkidan
                && message != null
                && !message.isBlank();
    }
}

                && fullName != null && fullName.trim().length() >= 2
                && email != null && email.contains("@")
                && role != null && !role.isBlank();
    }
public class Notification {
    
main
}
main
