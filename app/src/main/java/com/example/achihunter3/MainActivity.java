package com.example.achihunter3;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.achihunter3.adapter.AchievementAdapter;
import com.example.achihunter3.data.AchievementStorage;
import com.example.achihunter3.model.Achievement;
import com.example.achihunter3.model.FilterSettings;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ACHI";

    private RecyclerView recyclerView;
    private TextView statsText;
    private FloatingActionButton addButton;
    private FloatingActionButton filterButton;

    private AchievementAdapter adapter;
    private List<Achievement> achievements = new ArrayList<>();
    private List<Achievement> allAchievements = new ArrayList<>();
    private AchievementStorage storage;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    private LinearLayout filterPanel;
    private LinearLayout categoryFilterContainer;
    private LinearLayout difficultyFilterContainer;
    private CheckBox hasPhotoFilter;
    private MaterialButton resetFilterButton;
    private MaterialButton applyFilterButton;
    private FilterSettings currentFilter = new FilterSettings();

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_STORAGE_PERMISSION = 101;

    private String currentPhotoPath;
    private ImageView currentImageView;
    private Achievement currentEditAchievement;

    // Массив для отображения сложности текстом
    private final String[] difficultyLabels = {"Легко", "Норм", "Средне", "Сложно", "Очень сложно"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        storage = new AchievementStorage(this);
        initViews();
        setupRecyclerView();
        loadData();
        setupClickListeners();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        statsText = findViewById(R.id.statsText);
        addButton = findViewById(R.id.addButton);
        filterButton = findViewById(R.id.filterButton);

        filterPanel = findViewById(R.id.filterPanel);
        categoryFilterContainer = findViewById(R.id.categoryFilterContainer);
        difficultyFilterContainer = findViewById(R.id.difficultyFilterContainer);
        hasPhotoFilter = findViewById(R.id.hasPhotoFilter);
        resetFilterButton = findViewById(R.id.resetFilterButton);
        applyFilterButton = findViewById(R.id.applyFilterButton);
    }

    private void setupRecyclerView() {
        adapter = new AchievementAdapter(achievements, new AchievementAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Achievement achievement) {
                showAchievementDetail(achievement);
            }

            @Override
            public void onEditClick(Achievement achievement) {
                showAddEditDialog(achievement);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        addButton.setOnClickListener(v -> showAddEditDialog(null));
        filterButton.setOnClickListener(v -> toggleFilterPanel());
        resetFilterButton.setOnClickListener(v -> resetFilter());
        applyFilterButton.setOnClickListener(v -> applyFilter());
    }

    private void loadData() {
        allAchievements.clear();
        allAchievements.addAll(storage.loadAchievements());
        filterAchievements();
    }

    private void updateStats() {
        int total = achievements.size();
        int unlocked = 0;
        for (Achievement a : achievements) {
            if (a.isUnlocked()) unlocked++;
        }
        statsText.setText("Всего: " + total + " • Получено: " + unlocked);
    }

    private void toggleFilterPanel() {
        if (filterPanel.getVisibility() == View.VISIBLE) {
            filterPanel.setVisibility(View.GONE);
        } else {
            updateFilterCategories();
            updateFilterDifficulties();
            filterPanel.setVisibility(View.VISIBLE);
        }
    }

    private void updateFilterCategories() {
        categoryFilterContainer.removeAllViews();
        List<String> categories = storage.getAllCategories();

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 8, 0);

        MaterialButton allBtn = new MaterialButton(this);
        allBtn.setLayoutParams(params);
        allBtn.setText("Все");
        allBtn.setTextSize(12);
        allBtn.setAllCaps(false);
        allBtn.setPadding(16, 8, 16, 8);

        if (currentFilter.getSelectedCategory() == null) {
            allBtn.setBackgroundTintList(getColorStateList(R.color.gold));
            allBtn.setTextColor(getColor(R.color.black));
        } else {
            allBtn.setBackgroundTintList(getColorStateList(R.color.surface_dark));
            allBtn.setTextColor(getColor(R.color.text_primary));
            allBtn.setStrokeColor(getColorStateList(R.color.divider));
            allBtn.setStrokeWidth(1);
        }

        allBtn.setOnClickListener(v -> {
            currentFilter.setSelectedCategory(null);
            updateFilterCategories();
            updateFilterDifficulties();
        });

        categoryFilterContainer.addView(allBtn);

        for (String category : categories) {
            MaterialButton btn = new MaterialButton(this);
            btn.setLayoutParams(params);
            btn.setText(category);
            btn.setTextSize(12);
            btn.setAllCaps(false);
            btn.setPadding(16, 8, 16, 8);

            if (category.equals(currentFilter.getSelectedCategory())) {
                btn.setBackgroundTintList(getColorStateList(R.color.gold));
                btn.setTextColor(getColor(R.color.black));
            } else {
                btn.setBackgroundTintList(getColorStateList(R.color.surface_dark));
                btn.setTextColor(getColor(R.color.text_primary));
                btn.setStrokeColor(getColorStateList(R.color.divider));
                btn.setStrokeWidth(1);
            }

            btn.setOnClickListener(v -> {
                currentFilter.setSelectedCategory(category);
                updateFilterCategories();
                updateFilterDifficulties();
            });

            categoryFilterContainer.addView(btn);
        }
    }

    private void updateFilterDifficulties() {
        difficultyFilterContainer.removeAllViews();
        String[] labels = {"Все", "Легко", "Норм", "Средне", "Сложно", "Очень сложно"};

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 8, 0);

        for (int i = 0; i < labels.length; i++) {
            int difficulty = i - 1;

            MaterialButton btn = new MaterialButton(this);
            btn.setLayoutParams(params);
            btn.setText(labels[i]);
            btn.setTextSize(12);
            btn.setAllCaps(false);
            btn.setPadding(16, 8, 16, 8);

            boolean isSelected;
            if (difficulty == -1) {
                isSelected = currentFilter.getSelectedDifficulty() == null;
            } else {
                isSelected = currentFilter.getSelectedDifficulty() != null
                        && currentFilter.getSelectedDifficulty() == difficulty;
            }

            if (isSelected) {
                btn.setBackgroundTintList(getColorStateList(R.color.gold));
                btn.setTextColor(getColor(R.color.black));
            } else {
                btn.setBackgroundTintList(getColorStateList(R.color.surface_dark));
                btn.setTextColor(getColor(R.color.text_primary));
                btn.setStrokeColor(getColorStateList(R.color.divider));
                btn.setStrokeWidth(1);
            }

            final Integer diffValue = difficulty == -1 ? null : difficulty;

            btn.setOnClickListener(v -> {
                currentFilter.setSelectedDifficulty(diffValue);
                updateFilterCategories();
                updateFilterDifficulties();
            });

            difficultyFilterContainer.addView(btn);
        }
    }

    private void applyFilter() {
        if (hasPhotoFilter.isChecked()) {
            currentFilter.setHasPhoto(true);
        } else {
            currentFilter.setHasPhoto(null);
        }

        filterPanel.setVisibility(View.GONE);
        filterAchievements();
    }

    private void resetFilter() {
        currentFilter.reset();
        hasPhotoFilter.setChecked(false);
        updateFilterCategories();
        updateFilterDifficulties();
        filterAchievements();
    }

    private void filterAchievements() {
        List<Achievement> filtered = new ArrayList<>();

        for (Achievement achievement : allAchievements) {
            boolean matches = true;

            if (currentFilter.getSelectedCategory() != null) {
                if (!currentFilter.getSelectedCategory().equals(achievement.getCategory())) {
                    matches = false;
                }
            }

            if (matches && currentFilter.getSelectedDifficulty() != null) {
                if (currentFilter.getSelectedDifficulty() != achievement.getDifficulty()) {
                    matches = false;
                }
            }

            if (matches && currentFilter.getHasPhoto() != null) {
                boolean hasPhoto = achievement.getImagePath() != null
                        && !achievement.getImagePath().isEmpty()
                        && new File(achievement.getImagePath()).exists();

                if (currentFilter.getHasPhoto() && !hasPhoto) {
                    matches = false;
                }
                if (!currentFilter.getHasPhoto() && hasPhoto) {
                    matches = false;
                }
            }

            if (matches) {
                filtered.add(achievement);
            }
        }

        achievements.clear();
        achievements.addAll(filtered);
        adapter.notifyDataSetChanged();
        updateStats();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            openCamera();
        }
    }

    private void checkStoragePermission() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_STORAGE_PERMISSION);
            } else {
                openGallery();
            }
        } else {
            openGallery();
        }
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
                Log.d(TAG, "Created photo file: " + photoFile.getAbsolutePath());
            } catch (IOException ex) {
                Log.e(TAG, "Error creating file: " + ex.getMessage());
                Toast.makeText(this, "Ошибка создания файла", Toast.LENGTH_SHORT).show();
            }

            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.example.achihunter3.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "ACHI_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,
                ".jpg",
                storageDir
        );
        currentPhotoPath = image.getAbsolutePath();
        Log.d(TAG, "Image file created: " + currentPhotoPath);
        return image;
    }

    private void setPic() {
        Log.d(TAG, "setPic() called with path: " + currentPhotoPath);
        if (currentPhotoPath != null) {
            File imgFile = new File(currentPhotoPath);
            Log.d(TAG, "File exists: " + imgFile.exists());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                if (currentImageView != null) {
                    currentImageView.setImageBitmap(bitmap);
                    currentImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    currentImageView.setColorFilter(null);
                    currentImageView.setPadding(0, 0, 0, 0);

                    if (currentEditAchievement != null) {
                        currentEditAchievement.setImagePath(currentPhotoPath);
                        Log.d(TAG, "Set imagePath for achievement: " + currentEditAchievement.getTitle());
                    }
                }
            }
        }
    }

    private void saveBitmapToFile(Bitmap bitmap) {
        try {
            File file = createImageFile();
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.close();
            Log.d(TAG, "Bitmap saved to: " + file.getAbsolutePath());
            if (currentImageView != null) {
                currentImageView.setImageBitmap(bitmap);
                currentImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                currentImageView.setColorFilter(null);
                currentImageView.setPadding(0, 0, 0, 0);
            }
        } catch (IOException e) {
            Log.e(TAG, "Error saving bitmap: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Log.d(TAG, "onActivityResult: requestCode=" + requestCode + ", resultCode=" + resultCode);

        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case REQUEST_IMAGE_CAPTURE:
                    Log.d(TAG, "Photo captured, path: " + currentPhotoPath);
                    setPic();
                    break;

                case REQUEST_IMAGE_PICK:
                    Uri selectedImage = data.getData();
                    Log.d(TAG, "Image picked from gallery: " + selectedImage);
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImage);
                        saveBitmapToFile(bitmap);
                    } catch (IOException e) {
                        Log.e(TAG, "Error picking image: " + e.getMessage());
                        e.printStackTrace();
                    }
                    break;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case REQUEST_CAMERA_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera();
                } else {
                    Toast.makeText(this, "Нет разрешения на камеру", Toast.LENGTH_SHORT).show();
                }
                break;

            case REQUEST_STORAGE_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openGallery();
                } else {
                    Toast.makeText(this, "Нет разрешения на чтение файлов", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }

    private String getDifficultyText(float value) {
        int index = (int) value;
        if (index < 0) index = 0;
        if (index >= difficultyLabels.length) index = difficultyLabels.length - 1;
        return difficultyLabels[index];
    }

    private void showAddEditDialog(final Achievement achievement) {
        final boolean isEdit = achievement != null;
        currentEditAchievement = achievement;

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_achievement);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Инициализация всех view
        final ImageView achievementImage = dialog.findViewById(R.id.editPhotoView);
        MaterialButton selectImageButton = dialog.findViewById(R.id.changePhotoButton);
        final TextInputEditText titleInput = dialog.findViewById(R.id.editTitleInput);
        final AutoCompleteTextView categoryInput = dialog.findViewById(R.id.editCategoryInput);
        final TextInputEditText dateInput = dialog.findViewById(R.id.editDateInput);
        final TextInputEditText descriptionInput = dialog.findViewById(R.id.editDescriptionInput);

        // ВАЖНО: инициализируем слайдер и текст для него
        final Slider difficultySlider = dialog.findViewById(R.id.editDifficultySlider);
        final TextView difficultyText = dialog.findViewById(R.id.difficultyValue);

        // Проверяем, найдены ли слайдер и текст
        if (difficultySlider == null) {
            Log.e(TAG, "difficultySlider not found in layout! Check ID: editDifficultySlider");
            Toast.makeText(this, "Ошибка: слайдер не найден в разметке", Toast.LENGTH_SHORT).show();
        }

        if (difficultyText == null) {
            Log.e(TAG, "difficultyText not found in layout! Check ID: difficultyValue");
        }

        MaterialButton saveButton = dialog.findViewById(R.id.saveEditButton);
        MaterialButton cancelButton = dialog.findViewById(R.id.cancelEditButton);

        currentImageView = achievementImage;

        // Настройка адаптера для категорий
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.categories, android.R.layout.simple_dropdown_item_1line);
        categoryInput.setAdapter(categoryAdapter);

        // Настройка выбора даты
        final Calendar calendar = Calendar.getInstance();
        final DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            dateInput.setText(dateFormat.format(calendar.getTime()));
        };

        dateInput.setOnClickListener(v -> new DatePickerDialog(
                MainActivity.this, dateSetListener,
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show());

        // Настройка слайдера - ТОЛЬКО ЕСЛИ ОН НЕ NULL
        if (difficultySlider != null && difficultyText != null) {
            difficultySlider.addOnChangeListener((slider, value, fromUser) -> {
                difficultyText.setText(getDifficultyText(value));
            });
        }

        // Заполнение данными при редактировании
        if (isEdit) {
            titleInput.setText(achievement.getTitle());
            categoryInput.setText(achievement.getCategory(), false);

            if (achievement.getDateAchieved() != null) {
                dateInput.setText(dateFormat.format(achievement.getDateAchieved()));
                calendar.setTime(achievement.getDateAchieved());
            } else {
                dateInput.setText(dateFormat.format(new Date()));
            }

            descriptionInput.setText(achievement.getDescription());

            // Устанавливаем значение слайдера - ТОЛЬКО ЕСЛИ ОН НЕ NULL
            if (difficultySlider != null) {
                float difficultyValue = achievement.getDifficulty();
                difficultySlider.setValue(difficultyValue);
                if (difficultyText != null) {
                    difficultyText.setText(getDifficultyText(difficultyValue));
                }
            }

            // Загрузка изображения если есть
            if (achievement.getImagePath() != null && !achievement.getImagePath().isEmpty()) {
                Log.d(TAG, "Loading existing image from: " + achievement.getImagePath());
                File imgFile = new File(achievement.getImagePath());
                if (imgFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                    achievementImage.setImageBitmap(bitmap);
                    achievementImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
            }
        } else {
            // Значения по умолчанию для нового достижения
            dateInput.setText(dateFormat.format(new Date()));

            // Устанавливаем значение слайдера по умолчанию - ТОЛЬКО ЕСЛИ ОН НЕ NULL
            if (difficultySlider != null) {
                difficultySlider.setValue(2); // Средне
                if (difficultyText != null) {
                    difficultyText.setText(getDifficultyText(2));
                }
            }
        }

        // Обработчик кнопки выбора фото
        selectImageButton.setOnClickListener(v -> new AlertDialog.Builder(MainActivity.this)
                .setTitle("Добавить фото")
                .setItems(new String[]{"Сделать фото", "Выбрать из галереи", "Удалить фото"},
                        (dialog1, which) -> {
                            if (which == 0) {
                                checkCameraPermission();
                            } else if (which == 1) {
                                checkStoragePermission();
                            } else {
                                achievementImage.setImageResource(R.drawable.ic_camera);
                                currentPhotoPath = null;
                                if (isEdit) {
                                    achievement.setImagePath(null);
                                }
                            }
                        })
                .setNegativeButton("Отмена", null)
                .show());

        // Обработчик кнопки сохранения
        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText() != null ? titleInput.getText().toString().trim() : "";
            String category = categoryInput.getText() != null ? categoryInput.getText().toString().trim() : "";
            String dateStr = dateInput.getText() != null ? dateInput.getText().toString().trim() : "";
            String description = descriptionInput.getText() != null ? descriptionInput.getText().toString().trim() : "";

            // Получаем значение слайдера - С ПРОВЕРКОЙ НА NULL
            int difficulty = 2; // значение по умолчанию
            if (difficultySlider != null) {
                difficulty = (int) difficultySlider.getValue();
            }

            // Валидация
            if (title.isEmpty()) {
                titleInput.setError("Введите название");
                return;
            }

            if (category.isEmpty()) {
                categoryInput.setError("Выберите категорию");
                return;
            }

            Date achievedDate;
            try {
                achievedDate = dateFormat.parse(dateStr);
            } catch (Exception e) {
                achievedDate = new Date();
            }

            if (isEdit) {
                // Обновление существующего достижения
                achievement.setTitle(title);
                achievement.setCategory(category);
                achievement.setDateAchieved(achievedDate);
                achievement.setDescription(description);
                achievement.setDifficulty(difficulty);

                if (currentPhotoPath != null) {
                    achievement.setImagePath(currentPhotoPath);
                    Log.d(TAG, "Updating achievement with new photo: " + currentPhotoPath);
                }

                storage.updateAchievement(achievement);
                Toast.makeText(MainActivity.this, "Достижение обновлено", Toast.LENGTH_SHORT).show();
            } else {
                // Создание нового достижения
                Achievement newAchievement = new Achievement(0, title, description, category);
                newAchievement.setDateAchieved(achievedDate);
                newAchievement.setDifficulty(difficulty);
                newAchievement.setUnlocked(true);

                if (currentPhotoPath != null) {
                    newAchievement.setImagePath(currentPhotoPath);
                    Log.d(TAG, "New achievement with photo: " + currentPhotoPath);
                }

                storage.addAchievement(newAchievement);
                Toast.makeText(MainActivity.this, "Достижение добавлено", Toast.LENGTH_SHORT).show();
            }

            loadData();
            dialog.dismiss();
        });

        // Обработчик кнопки отмены
        cancelButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showAchievementDetail(Achievement achievement) {
        Log.d(TAG, "Opening detail for: " + achievement.getTitle());
        Intent intent = new Intent(this, AchievementDetailActivity.class);
        intent.putExtra("achievement", achievement);
        startActivity(intent);
    }
}