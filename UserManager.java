

package com.greentips;

import java.io.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class UserManager {
    private Map<String, User> users;
    private String dataFile;
    private User currentUser;

    public UserManager(String dataFile) {
        this.users = new HashMap<>();
        this.dataFile = dataFile;
        loadUserData();
    }

    public User createUser(String username) throws UserDataException {
        if (username == null || username.trim().isEmpty()) {
            throw new UserDataException("Username cannot be empty");
        }

        String cleanUsername = username.trim();
        if (users.containsKey(cleanUsername)) {
            throw new UserDataException("User already exists: " + cleanUsername);
        }

        User newUser = new User(cleanUsername);
        users.put(cleanUsername, newUser);
        currentUser = newUser;
        saveUserData();
        return newUser;
    }

    public User getUser(String username) throws UserDataException {
        if (username == null || username.trim().isEmpty()) {
            throw new UserDataException("Username cannot be empty");
        }

        User user = users.get(username.trim());
        if (user == null) {
            throw new UserDataException("User not found: " + username.trim());
        }

        return user;
    }

    public void setCurrentUser(String username) throws UserDataException {
        this.currentUser = getUser(username);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void updateUserProgress(String username, boolean isWeeklyTip) throws UserDataException {
        User user = getUser(username);
        if (isWeeklyTip) {
            user.completeWeeklyTip();
        } else {
            user.viewTip();
        }
        saveUserData();
    }

    public String generateUserReport(String username) throws UserDataException {
        User user = getUser(username);
        StringBuilder report = new StringBuilder();
        report.append("=== USER REPORT ===\n");
        report.append("Username: ").append(user.getUsername()).append("\n");
        report.append("Account Created: ").append(user.getAccountCreated()).append("\n");
        report.append("Last Login: ").append(user.getLastLoginDate()).append("\n");
        report.append("Daily Tips Viewed: ").append(user.getDailyTipsViewed()).append("\n");
        report.append("Weekly Tips Completed: ").append(user.getWeeklyTipsCompleted()).append("\n");
        report.append("Preferred Categories: ").append(user.getPreferredCategories()).append("\n");
        report.append("Current Streak: ").append(user.getStreakDays()).append(" days\n");
        return report.toString();
    }

    public void loadUserData() {
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    String username = parts[0];
                    User user = new User(username);
                    user.setUsername(username);

                    try {
                        user.viewTip(); // This will be overridden by actual data
                        // Note: In a real implementation, you'd parse the actual data properly
                    } catch (Exception e) {
                        System.err.println("Error loading user data: " + e.getMessage());
                    }

                    users.put(username, user);
                }
            }
        } catch (IOException e) {
            System.out.println("No existing user data found. Starting fresh.");
        }
    }

    public void saveUserData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(dataFile))) {
            for (User user : users.values()) {
                writer.println(user.getUsername() + "," +
                              user.getDailyTipsViewed() + "," +
                              user.getWeeklyTipsCompleted() + "," +
                              user.getLastLoginDate().getTime() + "," +
                              user.getAccountCreated().getTime());
            }
        } catch (IOException e) {
            System.err.println("Error saving user data: " + e.getMessage());
        }
    }

    public boolean userExists(String username) {
        return users.containsKey(username.trim());
    }

    public int getTotalUsers() {
        return users.size();
    }
}
