

package com.greentips;

import java.util.Scanner;
import java.util.List;
import java.util.InputMismatchException;

public class GreenTipsApp {
    private TipManager tipManager;
    private UserManager userManager;
    private FileManager fileManager;
    private ReminderService reminderService;
    private Scanner scanner;
    private boolean isRunning;

    public GreenTipsApp() {
        this.tipManager = new TipManager();
        this.userManager = new UserManager("user_data.txt");
this.fileManager = new FileManager("com/greentips/tips_data.csv", "com/greentips/user_data.txt");
        this.reminderService = new ReminderService(tipManager, userManager);
        this.scanner = new Scanner(System.in);
        this.isRunning = false;
    }

    public void start() {
        System.out.println("=== GREEN TIPS APP - CLIMATE ACTION (SDG 13) ===");
        System.out.println("Loading application...");

        loadInitialData();
        setupUser();
        isRunning = true;

        System.out.println("\nWelcome to Green Tips App! Let's make a difference together! 🌱\n");

        while (isRunning) {
            showMainMenu();
            handleMainMenuChoice();
        }

        shutdown();
    }

    private void loadInitialData() {
        fileManager.loadTipsFromCSV(tipManager);
        fileManager.loadUserData(userManager);

        if (tipManager.getTotalTips() == 0) {
            System.out.println("No tips loaded. Please check tips_data.csv file.");
        } else {
            System.out.println("Loaded " + tipManager.getTotalTips() + " tips successfully!");
        }
    }

    private void setupUser() {
        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();

        try {
            if (userManager.userExists(username)) {
                userManager.setCurrentUser(username);
                System.out.println("Welcome back, " + username + "!");
            } else {
                userManager.createUser(username);
                System.out.println("Welcome, " + username + "! Your account has been created.");
            }
        } catch (UserDataException e) {
            System.out.println("Error setting up user: " + e.getMessage());
            System.out.println("Using default user...");
            try {
                userManager.createUser("DefaultUser");
            } catch (UserDataException ex) {
                System.err.println("Failed to create default user: " + ex.getMessage());
            }
        }
    }

    private void showMainMenu() {
        User currentUser = userManager.getCurrentUser();
        if (currentUser != null) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("Welcome back, " + currentUser.getUsername() + "! 🌱");
            System.out.println("Current Streak: " + currentUser.getStreakDays() + " days | Tips Viewed: " +
                             currentUser.getDailyTipsViewed() + " | Weekly Completed: " + currentUser.getWeeklyTipsCompleted());
        }

        System.out.println("\n1. View Daily Tip");
        System.out.println("2. View Weekly Challenge");
        System.out.println("3. Browse All Tips");
        System.out.println("4. Search Tips");
        System.out.println("5. My Progress");
        System.out.println("6. Settings");
        System.out.println("7. Exit");
        System.out.print("\nChoose option (1-7): ");
    }

    private void handleMainMenuChoice() {
        try {
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1 -> viewDailyTip();
                case 2 -> viewWeeklyChallenge();
                case 3 -> browseAllTips();
                case 4 -> searchTips();
                case 5 -> showProgress();
                case 6 -> showSettings();
                case 7 -> {
                    System.out.println("Thank you for using Green Tips App! Keep making a difference! 🌍");
                    isRunning = false;
                }
                default -> System.out.println("Invalid choice. Please select 1-7.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Please enter a valid number.");
            scanner.nextLine(); // Clear invalid input
        }
    }

    private void viewDailyTip() {
        BaseTip tip = tipManager.getRandomTip();
        if (tip == null) {
            System.out.println("No tips available.");
            return;
        }

        tip.displayTip();
        System.out.println("\n1. Mark as Viewed");
        System.out.println("2. Mark as Completed");
        System.out.println("3. Back to Menu");
        System.out.print("Choose: ");

        try {
            int choice = scanner.nextInt();
            scanner.nextLine();

            User currentUser = userManager.getCurrentUser();
            if (currentUser != null) {
                switch (choice) {
                    case 1 -> {
                        if (tip instanceof DailyTip) {
                            ((DailyTip) tip).markAsViewed();
                        }
                        currentUser.viewTip();
                        System.out.println("Tip marked as viewed!");
                    }
                    case 2 -> {
                        if (tip instanceof DailyTip) {
                            ((DailyTip) tip).markAsCompleted();
                        }
                        currentUser.viewTip();
                        System.out.println("Tip marked as completed!");
                    }
                    default -> System.out.println("Returning to menu...");
                }
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Returning to menu...");
            scanner.nextLine();
        }
    }

    private void viewWeeklyChallenge() {
        List<BaseTip> weeklyTips = tipManager.getAllTips().stream()
                .filter(t -> t instanceof WeeklyTip)
                .toList();

        if (weeklyTips.isEmpty()) {
            System.out.println("No weekly challenges available.");
            return;
        }

        WeeklyTip tip = (WeeklyTip) weeklyTips.get(0); // Get first weekly tip for demo
        tip.displayTip();

        System.out.println("\n1. Mark Subtask Complete");
        System.out.println("2. Back to Menu");
        System.out.print("Choose: ");

        try {
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                System.out.print("Enter subtask number: ");
                int subtaskNum = scanner.nextInt();
                scanner.nextLine();
                tip.markSubTaskComplete(subtaskNum - 1);

                User currentUser = userManager.getCurrentUser();
                if (currentUser != null && tip.isCompleted()) {
                    currentUser.completeWeeklyTip();
                    System.out.println("Weekly challenge completed! Great job! 🎉");
                }
            }
        } catch (InputMismatchException | IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
            scanner.nextLine();
        }
    }

    private void browseAllTips() {
        List<BaseTip> tips = tipManager.getAllTips();
        if (tips.isEmpty()) {
            System.out.println("No tips available.");
            return;
        }

        System.out.println("\n=== ALL TIPS ===");
        for (BaseTip tip : tips) {
            System.out.println(tip.toString());
        }

        System.out.println("\n1. Sort by Date");
        System.out.println("2. Sort by Popularity");
        System.out.println("3. Sort by Difficulty");
        System.out.println("4. Back to Menu");
        System.out.print("Choose: ");

        try {
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> {
                    List<BaseTip> sorted = tipManager.getSortedTips("date");
                    displayTipsList(sorted);
                }
                case 2 -> {
                    List<BaseTip> sorted = tipManager.getSortedTips("popularity");
                    displayTipsList(sorted);
                }
                case 3 -> {
                    List<BaseTip> sorted = tipManager.getSortedTips("difficulty");
                    displayTipsList(sorted);
                }
                default -> System.out.println("Returning to menu...");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Returning to menu...");
            scanner.nextLine();
        }
    }

    private void displayTipsList(List<BaseTip> tips) {
        System.out.println("\n=== SORTED TIPS ===");
        for (BaseTip tip : tips) {
            System.out.println(tip.toString());
        }
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private void searchTips() {
        System.out.println("\n=== SEARCH TIPS ===");
        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine();

        List<BaseTip> results = tipManager.searchTips(keyword);
        if (results.isEmpty()) {
            System.out.println("No tips found matching: " + keyword);
        } else {
            System.out.println("Found " + results.size() + " tips:");
            for (BaseTip tip : results) {
                System.out.println("- " + tip.toString());
            }
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private void showProgress() {
        User currentUser = userManager.getCurrentUser();
        if (currentUser == null) {
            System.out.println("No user logged in.");
            return;
        }

        System.out.println("\n=== YOUR PROGRESS ===");
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Daily Tips Viewed: " + currentUser.getDailyTipsViewed());
        System.out.println("Weekly Challenges Completed: " + currentUser.getWeeklyTipsCompleted());
        System.out.println("Current Streak: " + currentUser.getStreakDays() + " days");
        System.out.println("Preferred Categories: " + currentUser.getPreferredCategories());

        try {
            String report = userManager.generateUserReport(currentUser.getUsername());
            System.out.println("\nDetailed Report:");
            System.out.println(report);
        } catch (UserDataException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private void showSettings() {
        System.out.println("\n=== SETTINGS ===");
        System.out.println("1. Start Reminders");
        System.out.println("2. Stop Reminders");
        System.out.println("3. Set Reminder Interval");
        System.out.println("4. Create Backup");
        System.out.println("5. Load Backup");
        System.out.println("6. Back to Menu");
        System.out.print("Choose: ");

        try {
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> {
                    reminderService.startReminders();
                    System.out.println("Reminders started!");
                }
                case 2 -> {
                    reminderService.stopReminders();
                    System.out.println("Reminders stopped!");
                }
                case 3 -> {
                    System.out.print("Enter interval in hours (1-168): ");
                    int hours = scanner.nextInt();
                    scanner.nextLine();
                    reminderService.setReminderInterval(hours);
                    System.out.println("Reminder interval set to " + hours + " hours");
                }
                case 4 -> {
                    fileManager.createBackup("backup_" + System.currentTimeMillis());
                }
                case 5 -> {
                    System.out.print("Enter backup filename: ");
                    String filename = scanner.nextLine();
                    try {
                        fileManager.loadBackup(filename);
                    } catch (Exception e) {
                        System.out.println("Error loading backup: " + e.getMessage());
                    }
                }
                default -> System.out.println("Returning to menu...");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Returning to menu...");
            scanner.nextLine();
        }
    }

    private void shutdown() {
        System.out.println("Saving data...");
        fileManager.saveTipsToCSV(tipManager);
        fileManager.saveUserData(userManager);
        reminderService.shutdown();
        scanner.close();
        System.out.println("Application closed. Thank you for using Green Tips App!");
    }

    public static void main(String[] args) {
        GreenTipsApp app = new GreenTipsApp();
        app.start();
    }
}
