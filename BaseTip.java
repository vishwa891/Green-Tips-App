

package com.greentips;

import java.util.Date;
import java.util.Objects;

public abstract class BaseTip {
    protected int id;
    protected String title;
    protected String description;
    protected String category;
    protected String difficultyLevel;
    protected Date dateCreated;

    public BaseTip(int id, String title, String description, String category, String difficultyLevel) {
        setId(id);
        setTitle(title);
        setDescription(description);
        setCategory(category);
        setDifficultyLevel(difficultyLevel);
        this.dateCreated = new Date();
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive");
        this.id = id;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Title cannot be empty");
        this.title = title.trim();
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) throw new IllegalArgumentException("Description cannot be empty");
        this.description = description.trim();
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) throw new IllegalArgumentException("Category cannot be empty");
        this.category = category.trim();
    }

    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) {
        if (difficultyLevel == null || difficultyLevel.trim().isEmpty()) throw new IllegalArgumentException("Difficulty level cannot be empty");
        this.difficultyLevel = difficultyLevel.trim();
    }

    public Date getDateCreated() { return dateCreated; }

    public abstract void displayTip();
    public abstract double getEngagementScore();

    @Override
    public String toString() {
        return String.format("Tip #%d: %s [%s] - %s", id, title, category, difficultyLevel);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BaseTip baseTip = (BaseTip) obj;
        return id == baseTip.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
