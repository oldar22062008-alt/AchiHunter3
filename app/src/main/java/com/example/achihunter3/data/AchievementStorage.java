package com.example.achihunter3.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.achihunter3.model.Achievement;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AchievementStorage {
    private static final String PREF_NAME = "achihunter3_prefs";
    private static final String KEY_ACHIEVEMENTS = "achievements_list";
    private static final String KEY_NEXT_ID = "next_id";
    private static final String KEY_LAST_SAVE = "last_save";

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private SimpleDateFormat dateFormat;

    public AchievementStorage(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new GsonBuilder()
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
                .setPrettyPrinting()
                .create();
        this.dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    }

    public List<Achievement> loadAchievements() {
        String json = sharedPreferences.getString(KEY_ACHIEVEMENTS, "");
        if (json.isEmpty()) {
            Log.d("AchievementStorage", "Нет сохраненных достижений");
            return new ArrayList<>();
        }
        try {
            Type type = new TypeToken<List<Achievement>>(){}.getType();
            List<Achievement> achievements = gson.fromJson(json, type);
            if (achievements == null) {
                achievements = new ArrayList<>();
            }
            Log.d("AchievementStorage", "Загружено достижений: " + achievements.size());
            return achievements;
        } catch (Exception e) {
            Log.e("AchievementStorage", "Ошибка загрузки: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void saveAchievements(List<Achievement> achievements) {
        try {
            String json = gson.toJson(achievements);
            sharedPreferences.edit()
                    .putString(KEY_ACHIEVEMENTS, json)
                    .putLong(KEY_LAST_SAVE, System.currentTimeMillis())
                    .apply();
            Log.d("AchievementStorage", "Сохранено достижений: " + achievements.size());
        } catch (Exception e) {
            Log.e("AchievementStorage", "Ошибка сохранения: " + e.getMessage());
        }
    }

    public int getNextId() {
        return sharedPreferences.getInt(KEY_NEXT_ID, 1);
    }

    public void saveNextId(int id) {
        sharedPreferences.edit().putInt(KEY_NEXT_ID, id).apply();
    }

    public void addAchievement(Achievement achievement) {
        List<Achievement> achievements = loadAchievements();
        int nextId = getNextId();
        achievement.setId(nextId);
        if (achievement.getDateAchieved() == null) {
            achievement.setDateAchieved(new Date());
        }
        achievements.add(achievement);
        saveAchievements(achievements);
        saveNextId(nextId + 1);
        Log.d("AchievementStorage", "Добавлено достижение: " + achievement.getTitle() + " (ID: " + nextId + ")");
    }

    public void updateAchievement(Achievement updatedAchievement) {
        List<Achievement> achievements = loadAchievements();
        boolean found = false;
        for (int i = 0; i < achievements.size(); i++) {
            if (achievements.get(i).getId() == updatedAchievement.getId()) {
                achievements.set(i, updatedAchievement);
                found = true;
                break;
            }
        }
        if (found) {
            saveAchievements(achievements);
            Log.d("AchievementStorage", "Обновлено достижение ID: " + updatedAchievement.getId());
        } else {
            Log.w("AchievementStorage", "Достижение не найдено для обновления ID: " + updatedAchievement.getId());
        }
    }

    public void deleteAchievement(int id) {
        List<Achievement> achievements = loadAchievements();
        boolean removed = achievements.removeIf(a -> a.getId() == id);
        if (removed) {
            saveAchievements(achievements);
            Log.d("AchievementStorage", "Удалено достижение ID: " + id);
        } else {
            Log.w("AchievementStorage", "Достижение не найдено для удаления ID: " + id);
        }
    }

    public Achievement getAchievementById(int id) {
        List<Achievement> achievements = loadAchievements();
        for (Achievement a : achievements) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null;
    }

    public List<String> getAllCategories() {
        List<Achievement> achievements = loadAchievements();
        List<String> categories = new ArrayList<>();
        for (Achievement a : achievements) {
            String cat = a.getCategory();
            if (cat != null && !cat.isEmpty() && !categories.contains(cat)) {
                categories.add(cat);
            }
        }
        return categories;
    }

    public String getStats() {
        List<Achievement> achievements = loadAchievements();
        int total = achievements.size();
        int unlocked = 0;
        for (Achievement a : achievements) {
            if (a.isUnlocked()) unlocked++;
        }
        return "Всего: " + total + " • Получено: " + unlocked;
    }

    public void clearAll() {
        sharedPreferences.edit().clear().apply();
        Log.d("AchievementStorage", "Все данные очищены");
    }

    public String getLastSaveTime() {
        long lastSave = sharedPreferences.getLong(KEY_LAST_SAVE, 0);
        if (lastSave == 0) {
            return "никогда";
        }
        Date date = new Date(lastSave);
        return dateFormat.format(date);
    }

    public boolean hasData() {
        return sharedPreferences.contains(KEY_ACHIEVEMENTS);
    }
}