

package com.greentips;

import java.util.*;
import java.util.stream.Collectors;

public class TipManager {
    private ArrayList<DailyTip> dailyTips;
    private ArrayList<WeeklyTip> weeklyTips;
    private Map<String, List<BaseTip>> tipsByCategory;
    private Set<Integer> recentlyViewedTipIds;
    private Random random;

    public TipManager() {
        this.dailyTips = new ArrayList<>();
        this.weeklyTips = new ArrayList<>();
        this.tipsByCategory = new HashMap<>();
        this.recentlyViewedTipIds = new HashSet<>();
        this.random = new Random();
    }

    public void addTip(BaseTip tip) {
        if (tip == null) throw new IllegalArgumentException("Tip cannot be null");

        if (tip instanceof DailyTip) {
            dailyTips.add((DailyTip) tip);
        } else if (tip instanceof WeeklyTip) {
            weeklyTips.add((WeeklyTip) tip);
        }

        tipsByCategory.computeIfAbsent(tip.getCategory(), k -> new ArrayList<>()).add(tip);
    }

    public void removeTip(int tipId) throws TipNotFoundException {
        DailyTip dailyTip = dailyTips.stream().filter(t -> t.getId() == tipId).findFirst().orElse(null);
        if (dailyTip != null) {
            dailyTips.remove(dailyTip);
            tipsByCategory.get(dailyTip.getCategory()).remove(dailyTip);
            recentlyViewedTipIds.remove(tipId);
            return;
        }

        WeeklyTip weeklyTip = weeklyTips.stream().filter(t -> t.getId() == tipId).findFirst().orElse(null);
        if (weeklyTip != null) {
            weeklyTips.remove(weeklyTip);
            tipsByCategory.get(weeklyTip.getCategory()).remove(weeklyTip);
            recentlyViewedTipIds.remove(tipId);
            return;
        }

        throw new TipNotFoundException("Tip with ID " + tipId + " not found");
    }

    public List<BaseTip> searchTips(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllTips();

        String lowerKeyword = keyword.toLowerCase().trim();
        return getAllTips().stream()
                .filter(tip -> tip.getTitle().toLowerCase().contains(lowerKeyword) ||
                              tip.getDescription().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    public List<BaseTip> getTipsByCategory(String category) throws InvalidCategoryException {
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidCategoryException("Category cannot be empty");
        }

        List<BaseTip> tips = tipsByCategory.get(category.trim().toLowerCase());
        return tips != null ? new ArrayList<>(tips) : new ArrayList<>();
    }

    public List<BaseTip> getAllTips() {
        List<BaseTip> allTips = new ArrayList<>();
        allTips.addAll(dailyTips);
        allTips.addAll(weeklyTips);
        return allTips;
    }

    public BaseTip getRandomTip() {
        return getRandomTip(null, null);
    }

    public BaseTip getRandomTip(String category, String difficultyLevel) {
        List<BaseTip> availableTips = getFilteredTips(category, difficultyLevel);

        if (availableTips.isEmpty()) {
            availableTips = getAllTips();
            if (availableTips.isEmpty()) return null;
        }

        BaseTip selectedTip;
        int attempts = 0;
        do {
            selectedTip = availableTips.get(random.nextInt(availableTips.size()));
            attempts++;
        } while (recentlyViewedTipIds.contains(selectedTip.getId()) && attempts < 10);

        if (selectedTip != null) {
            recentlyViewedTipIds.add(selectedTip.getId());
            if (recentlyViewedTipIds.size() > 5) {
                recentlyViewedTipIds.remove(recentlyViewedTipIds.iterator().next());
            }
        }

        return selectedTip;
    }

    private List<BaseTip> getFilteredTips(String category, String difficultyLevel) {
        List<BaseTip> filtered = getAllTips();

        if (category != null && !category.trim().isEmpty()) {
            filtered = filtered.stream()
                    .filter(tip -> tip.getCategory().equalsIgnoreCase(category.trim()))
                    .collect(Collectors.toList());
        }

        if (difficultyLevel != null && !difficultyLevel.trim().isEmpty()) {
            filtered = filtered.stream()
                    .filter(tip -> tip.getDifficultyLevel().equalsIgnoreCase(difficultyLevel.trim()))
                    .collect(Collectors.toList());
        }

        return filtered;
    }

    public List<BaseTip> getSortedTips(String sortBy) {
        List<BaseTip> sortedTips = new ArrayList<>(getAllTips());

        switch (sortBy.toLowerCase()) {
            case "date":
                sortedTips.sort(Comparator.comparing(BaseTip::getDateCreated));
                break;
            case "popularity":
                sortedTips.sort((a, b) -> Double.compare(b.getEngagementScore(), a.getEngagementScore()));
                break;
            case "difficulty":
                sortedTips.sort(Comparator.comparing(BaseTip::getDifficultyLevel));
                break;
            default:
                sortedTips.sort(Comparator.comparing(BaseTip::getId));
        }

        return sortedTips;
    }

    public int getTotalTips() {
        return dailyTips.size() + weeklyTips.size();
    }

    public int getDailyTipsCount() {
        return dailyTips.size();
    }

    public int getWeeklyTipsCount() {
        return weeklyTips.size();
    }
}
