

package com.greentips;

import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ReminderService implements Runnable {
    private TipManager tipManager;
    private UserManager userManager;
    private ScheduledExecutorService scheduler;
    private boolean isRunning;
    private int reminderIntervalHours;

    public ReminderService(TipManager tipManager, UserManager userManager) {
        this.tipManager = tipManager;
        this.userManager = userManager;
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.isRunning = false;
        this.reminderIntervalHours = 24; // Default: daily reminders
    }

    public void startReminders() {
        if (isRunning) return;

        isRunning = true;
        scheduler.scheduleAtFixedRate(this, reminderIntervalHours, reminderIntervalHours, TimeUnit.HOURS);
        System.out.println("Reminder service started - reminders every " + reminderIntervalHours + " hours");
    }

    public void stopReminders() {
        if (!isRunning) return;

        isRunning = false;
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
        System.out.println("Reminder service stopped");
    }

    public void sendDailyReminder() {
        User currentUser = userManager.getCurrentUser();
        if (currentUser == null) return;

        BaseTip randomTip = tipManager.getRandomTip();
        if (randomTip == null) return;

        System.out.println("\n=== DAILY REMINDER ===");
        System.out.println("Hello " + currentUser.getUsername() + "! 🌱");
        System.out.println("Here's your daily green tip for today:");
        randomTip.displayTip();
        System.out.println("Keep up the great work on your climate action journey!");
        System.out.println("======================\n");
    }

    public void setReminderInterval(int hours) {
        if (hours < 1 || hours > 168) { // 1 hour to 1 week
            throw new IllegalArgumentException("Reminder interval must be between 1 and 168 hours");
        }
        this.reminderIntervalHours = hours;

        if (isRunning) {
            stopReminders();
            startReminders();
        }
    }

    public int getReminderInterval() {
        return reminderIntervalHours;
    }

    public boolean isRunning() {
        return isRunning;
    }

    @Override
    public void run() {
        try {
            sendDailyReminder();
        } catch (Exception e) {
            System.err.println("Error in reminder service: " + e.getMessage());
        }
    }

    public void shutdown() {
        stopReminders();
    }
}
