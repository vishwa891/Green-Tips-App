

package com.greentips;

import java.util.ArrayList;
import java.util.List;

public class WeeklyTip extends BaseTip {
    private int weekNumber;
    private boolean isCompleted;
    private List<String> subTasks;
    private List<Boolean> subTaskStatus;

    public WeeklyTip(int id, String title, String description, String category, String difficultyLevel, int weekNumber) {
        super(id, title, description, category, difficultyLevel);
        this.weekNumber = weekNumber;
        this.isCompleted = false;
        this.subTasks = new ArrayList<>();
        this.subTaskStatus = new ArrayList<>();
    }

    public int getWeekNumber() { return weekNumber; }
    public boolean isCompleted() { return isCompleted; }
    public List<String> getSubTasks() { return new ArrayList<>(subTasks); }

    public void addSubTask(String task) {
        if (task == null || task.trim().isEmpty()) throw new IllegalArgumentException("Task cannot be empty");
        subTasks.add(task.trim());
        subTaskStatus.add(false);
    }

    public void markSubTaskComplete(int index) {
        if (index < 0 || index >= subTaskStatus.size()) throw new IllegalArgumentException("Invalid task index");
        subTaskStatus.set(index, true);
        updateCompletionStatus();
    }

    private void updateCompletionStatus() {
        if (subTaskStatus.isEmpty()) return;
        boolean allComplete = subTaskStatus.stream().allMatch(Boolean::booleanValue);
        this.isCompleted = allComplete;
    }

    public double getCompletionPercentage() {
        if (subTaskStatus.isEmpty()) return 0.0;
        long completed = subTaskStatus.stream().mapToInt(b -> b ? 1 : 0).sum();
        return (completed * 100.0) / subTaskStatus.size();
    }

    @Override
    public void displayTip() {
        System.out.println("\n=== WEEKLY CHALLENGE #" + id + " (Week " + weekNumber + ") ===");
        System.out.println("🎯 " + title);
        System.out.println(description);
        System.out.println("Category: " + category + " | Difficulty: " + difficultyLevel);
        System.out.println("Progress: " + String.format("%.1f", getCompletionPercentage()) + "% | Completed: " + (isCompleted ? "✅" : "❌"));

        if (!subTasks.isEmpty()) {
            System.out.println("\n📋 SUBTASKS:");
            for (int i = 0; i < subTasks.size(); i++) {
                String status = subTaskStatus.get(i) ? "✅" : "⬜";
                System.out.println("  " + (i + 1) + ". " + status + " " + subTasks.get(i));
            }
        }
    }

    @Override
    public double getEngagementScore() {
        double baseScore = getCompletionPercentage() * 2;
        if (isCompleted) baseScore += 100;
        return baseScore;
    }
}
