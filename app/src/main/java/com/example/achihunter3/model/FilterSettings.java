package com.example.achihunter3.model;

import java.io.Serializable;

public class FilterSettings implements Serializable {
    private String selectedCategory;
    private Integer selectedDifficulty;
    private Boolean hasPhoto;

    public FilterSettings() {
        this.selectedCategory = null;
        this.selectedDifficulty = null;
        this.hasPhoto = null;
    }

    public String getSelectedCategory() { return selectedCategory; }
    public void setSelectedCategory(String selectedCategory) { this.selectedCategory = selectedCategory; }

    public Integer getSelectedDifficulty() { return selectedDifficulty; }
    public void setSelectedDifficulty(Integer selectedDifficulty) { this.selectedDifficulty = selectedDifficulty; }

    public Boolean getHasPhoto() { return hasPhoto; }
    public void setHasPhoto(Boolean hasPhoto) { this.hasPhoto = hasPhoto; }

    public boolean isActive() {
        return selectedCategory != null || selectedDifficulty != null || hasPhoto != null;
    }

    public void reset() {
        selectedCategory = null;
        selectedDifficulty = null;
        hasPhoto = null;
    }
}