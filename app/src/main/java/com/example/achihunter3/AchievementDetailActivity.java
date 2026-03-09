package com.example.achihunter3;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.achihunter3.data.AchievementStorage;
import com.example.achihunter3.model.Achievement;
import com.google.android.material.button.MaterialButton;

import java.io.File;

public class AchievementDetailActivity extends AppCompatActivity {

    private static final String TAG = "ACHI";

    private ImageView detailImage;
    private TextView detailTitle;
    private TextView detailCategory;
    private TextView detailDate;
    private TextView detailDescription;
    private TextView detailDifficulty;
    private MaterialButton deleteButton;
    private ImageButton backButton;  // Добавляем кнопку назад

    private Achievement achievement;
    private AchievementStorage storage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievement_detail);

        // Получаем данные из Intent
        achievement = (Achievement) getIntent().getSerializableExtra("achievement");
        storage = new AchievementStorage(this);

        // Инициализируем view
        initViews();

        // Отображаем данные достижения
        displayAchievement();

        // Настраиваем слушатели
        setupClickListeners();
    }

    private void initViews() {
        detailImage = findViewById(R.id.detailImage);
        detailTitle = findViewById(R.id.detailTitle);
        detailCategory = findViewById(R.id.detailCategory);
        detailDate = findViewById(R.id.detailDate);
        detailDescription = findViewById(R.id.detailDescription);
        detailDifficulty = findViewById(R.id.detailDifficulty);
        deleteButton = findViewById(R.id.deleteButton);
        backButton = findViewById(R.id.backButton);  // Инициализируем кнопку назад
    }

    private void displayAchievement() {
        if (achievement != null) {
            detailTitle.setText(achievement.getTitle());
            detailCategory.setText(achievement.getCategory());

            if (achievement.getDateAchieved() != null) {
                detailDate.setText(android.text.format.DateFormat.format("dd.MM.yyyy", achievement.getDateAchieved()));
            }

            detailDescription.setText(achievement.getDescription());

            // Отображение сложности
            int difficulty = achievement.getDifficulty();
            String difficultyText = getDifficultyText(difficulty);
            detailDifficulty.setText("Сложность: " + difficultyText);

            // Загрузка изображения если есть
            if (achievement.getImagePath() != null && !achievement.getImagePath().isEmpty()) {
                File imgFile = new File(achievement.getImagePath());
                if (imgFile.exists()) {
                    detailImage.setImageURI(android.net.Uri.fromFile(imgFile));
                    detailImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                } else {
                    detailImage.setImageResource(R.drawable.ic_camera);
                }
            } else {
                detailImage.setImageResource(R.drawable.ic_camera);
            }
        }
    }

    private String getDifficultyText(int difficulty) {
        String[] difficultyLabels = {"Легко", "Норм", "Средне", "Сложно", "Очень сложно"};
        if (difficulty < 0) difficulty = 0;
        if (difficulty >= difficultyLabels.length) difficulty = difficultyLabels.length - 1;
        return difficultyLabels[difficulty];
    }

    private void setupClickListeners() {
        // Кнопка удаления
        if (deleteButton != null) {
            deleteButton.setOnClickListener(v -> showDeleteConfirmation());
        }

        // КНОПКА НАЗАД - ТЕПЕРЬ РАБОТАЕТ
        if (backButton != null) {
            backButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish(); // Просто закрываем текущую активность и возвращаемся назад
                }
            });
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Удаление достижения")
                .setMessage("Вы уверены, что хотите удалить это достижение?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    storage.deleteAchievement(achievement.getId());
                    Toast.makeText(this, "Достижение удалено", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}