

package com.greentips;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class User {
    private String username;
    private int dailyTipsViewed;
    private int weeklyTipsCompleted;
    private Set<String> preferredCategories;
    private Date lastLoginDate;
    private Date accountCreated;

    public User(String username) {
        setUsername(username);
        this.dailyTipsViewed = 0;
        this.weeklyTipsCompleted = 0;
        this.preferredCategories = new HashSet<>();
        this.lastLoginDate = new Date();
        this.accountCreated = new Date();
    }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) throw new IllegalArgumentException("Username cannot be empty");
        this.username = username.trim();
    }

    public int getDailyTipsViewed() { return dailyTipsViewed; }
    public int getWeeklyTipsCompleted() { return weeklyTipsCompleted; }
    public Set<String> getPreferredCategories() { return new HashSet<>(preferredCategories); }
    public Date getLastLoginDate() { return lastLoginDate; }
    public Date getAccountCreated() { return accountCreated; }

    public void viewTip() {
        this.dailyTipsViewed++;
        this.lastLoginDate = new Date();
    }

    public void completeWeeklyTip() {
        this.weeklyTipsCompleted++;
        this.lastLoginDate = new Date();
    }

    public void addPreferredCategory(String category) {
        if (category == null || category.trim().isEmpty()) throw new IllegalArgumentException("Category cannot be empty");
        this.preferredCategories.add(category.trim().toLowerCase());
    }

    public void removePreferredCategory(String category) {
        if (category != null) {
            this.preferredCategories.remove(category.trim().toLowerCase());
        }
    }

    public int getStreakDays() {
        if (lastLoginDate == null) return 0;
        long diffInMillies = new Date().getTime() - lastLoginDate.getTime();
        return (int) (diffInMillies / (1000 * 60 * 60 * 24));
    }

    public String getUserStats() {
        return String.format("Daily Tips: %d | Weekly Completed: %d | Categories: %d | Streak: %d days",
                dailyTipsViewed, weeklyTipsCompleted, preferredCategories.size(), getStreakDays());
    }
}
