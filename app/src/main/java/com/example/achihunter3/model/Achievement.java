package com.example.achihunter3.model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class Achievement implements Serializable {
    private int id;
    private String title;
    private String description;
    private String imagePath;
    private String category;
    private Date dateAchieved;
    private boolean isUnlocked;
    private int difficulty;

    // Форматтер для даты (исправляем ошибку)
    private transient SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    public Achievement(int id, String title, String description, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.dateAchieved = new Date();
        this.isUnlocked = true;
        this.difficulty = 3;
    }

    // Геттеры
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getImagePath() { return imagePath; }
    public String getCategory() { return category; }
    public Date getDateAchieved() { return dateAchieved; }
    public boolean isUnlocked() { return isUnlocked; }
    public int getDifficulty() { return difficulty; }

    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setCategory(String category) { this.category = category; }
    public void setDateAchieved(Date dateAchieved) { this.dateAchieved = dateAchieved; }
    public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Achievement that = (Achievement) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Achievement{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", date=" + (dateAchieved != null ? dateFormat.format(dateAchieved) : "null") +
                ", difficulty=" + difficulty +
                '}';
    }

    // Добавляем метод для форматирования даты (удобно для UI)
    public String getFormattedDate() {
        if (dateAchieved != null) {
            return dateFormat.format(dateAchieved);
        }
        return "";
    }
}