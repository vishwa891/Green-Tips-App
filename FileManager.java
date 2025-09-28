

package com.greentips;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private String tipsFile;
    private String userFile;

    public FileManager(String tipsFile, String userFile) {
        this.tipsFile = tipsFile;
        this.userFile = userFile;
    }

    public void loadTipsFromCSV(TipManager tipManager) {
        try (BufferedReader reader = new BufferedReader(new FileReader(tipsFile))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header
                }

                String[] parts = line.split(",", -1);
                if (parts.length >= 6) {
                    try {
                        int id = Integer.parseInt(parts[0].trim());
                        String title = parts[1].trim();
                        String description = parts[2].trim();
                        String category = parts[3].trim();
                        String difficultyLevel = parts[4].trim();
                        String type = parts[5].trim().toLowerCase();

                        if (type.equals("daily")) {
                            DailyTip tip = new DailyTip(id, title, description, category, difficultyLevel);
                            tipManager.addTip(tip);
                        } else if (type.equals("weekly")) {
                            int weekNumber = 1;
                            if (parts.length > 6) {
                                try {
                                    weekNumber = Integer.parseInt(parts[6].trim());
                                } catch (NumberFormatException e) {
                                    weekNumber = 1;
                                }
                            }
                            WeeklyTip tip = new WeeklyTip(id, title, description, category, difficultyLevel, weekNumber);
                            // Add default subtasks for weekly challenges
                            if (id == 27) {
                                tip.addSubTask("Track energy usage for 3 days");
                                tip.addSubTask("Identify 3 ways to reduce consumption");
                                tip.addSubTask("Implement at least one reduction method");
                            } else if (id == 28) {
                                tip.addSubTask("Monitor water usage for 3 days");
                                tip.addSubTask("Fix any leaks found");
                                tip.addSubTask("Reduce shower time by 2 minutes");
                            } else if (id == 29) {
                                tip.addSubTask("Conduct waste audit for 2 days");
                                tip.addSubTask("Sort recyclables properly");
                                tip.addSubTask("Reduce waste by 20%");
                            } else if (id == 30) {
                                tip.addSubTask("Plan transportation for the week");
                                tip.addSubTask("Use public transport or carpool");
                                tip.addSubTask("Walk or bike for short trips");
                            } else if (id == 32) {
                                tip.addSubTask("Assess home energy efficiency");
                                tip.addSubTask("Create improvement plan");
                                tip.addSubTask("Implement one improvement");
                            }
                            tipManager.addTip(tip);
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing tip ID: " + parts[0]);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading tips from CSV: " + e.getMessage());
        }
    }

    public void saveTipsToCSV(TipManager tipManager) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(tipsFile))) {
            writer.println("id,title,description,category,difficulty_level,type,week_number");
            for (DailyTip tip : tipManager.getAllTips().stream()
                    .filter(t -> t instanceof DailyTip)
                    .map(t -> (DailyTip) t)
                    .toList()) {
                writer.println(tip.getId() + "," +
                              escapeCSV(tip.getTitle()) + "," +
                              escapeCSV(tip.getDescription()) + "," +
                              escapeCSV(tip.getCategory()) + "," +
                              escapeCSV(tip.getDifficultyLevel()) + ",daily,");
            }
            for (WeeklyTip tip : tipManager.getAllTips().stream()
                    .filter(t -> t instanceof WeeklyTip)
                    .map(t -> (WeeklyTip) t)
                    .toList()) {
                writer.println(tip.getId() + "," +
                              escapeCSV(tip.getTitle()) + "," +
                              escapeCSV(tip.getDescription()) + "," +
                              escapeCSV(tip.getCategory()) + "," +
                              escapeCSV(tip.getDifficultyLevel()) + ",weekly," + tip.getWeekNumber());
            }
        } catch (IOException e) {
            System.err.println("Error saving tips to CSV: " + e.getMessage());
        }
    }

    public void loadUserData(UserManager userManager) {
        userManager.loadUserData();
    }

    public void saveUserData(UserManager userManager) {
        userManager.saveUserData();
    }

    public void createBackup(String backupFile) {
        try {
            copyFile(tipsFile, backupFile + "_tips.bak");
            copyFile(userFile, backupFile + "_users.bak");
            System.out.println("Backup created successfully: " + backupFile);
        } catch (IOException e) {
            System.err.println("Error creating backup: " + e.getMessage());
        }
    }

    public void loadBackup(String backupFile) throws IOException {
        copyFile(backupFile + "_tips.bak", tipsFile);
        copyFile(backupFile + "_users.bak", userFile);
        System.out.println("Backup restored successfully: " + backupFile);
    }

    private void copyFile(String source, String destination) throws IOException {
        try (FileInputStream fis = new FileInputStream(source);
             FileOutputStream fos = new FileOutputStream(destination)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
        }
    }

    private String escapeCSV(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public boolean validateDataIntegrity() {
        try {
            if (!new File(tipsFile).exists()) return false;
            if (!new File(userFile).exists()) return false;

            try (BufferedReader reader = new BufferedReader(new FileReader(tipsFile))) {
                String line = reader.readLine(); // Header
                if (line == null || !line.contains("id")) return false;

                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",", -1);
                    if (parts.length < 6) return false;
                    try {
                        Integer.parseInt(parts[0].trim());
                    } catch (NumberFormatException e) {
                        return false;
                    }
                }
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
