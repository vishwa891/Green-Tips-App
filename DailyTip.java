

package com.greentips;

import java.util.Date;

public class DailyTip extends BaseTip {
    private int viewCount;
    private Date lastViewed;
    private boolean isCompleted;

    public DailyTip(int id, String title, String description, String category, String difficultyLevel) {
        super(id, title, description, category, difficultyLevel);
        this.viewCount = 0;
        this.isCompleted = false;
    }

    public int getViewCount() { return viewCount; }
    public Date getLastViewed() { return lastViewed; }
    public boolean isCompleted() { return isCompleted; }

    public void markAsViewed() {
        this.viewCount++;
        this.lastViewed = new Date();
    }

    public void markAsCompleted() {
        this.isCompleted = true;
    }

    public long getDaysNotViewed() {
        if (lastViewed == null) return Long.MAX_VALUE;
        return (new Date().getTime() - lastViewed.getTime()) / (1000 * 60 * 60 * 24);
    }

    @Override
    public void displayTip() {
        System.out.println("\n=== DAILY TIP #" + id + " ===");
        System.out.println("🌱 " + title);
        System.out.println(description);
        System.out.println("Category: " + category + " | Difficulty: " + difficultyLevel);
        System.out.println("Views: " + viewCount + " | Completed: " + (isCompleted ? "✅" : "❌"));
        if (lastViewed != null) {
            System.out.println("Last viewed: " + lastViewed.toString());
        }
    }

    @Override
    public double getEngagementScore() {
        double baseScore = viewCount * 10;
        if (isCompleted) baseScore += 50;
        return baseScore;
    }
}
