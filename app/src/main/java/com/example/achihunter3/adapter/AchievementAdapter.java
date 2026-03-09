package com.example.achihunter3.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.achihunter3.R;
import com.example.achihunter3.model.Achievement;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.ViewHolder> {

    private List<Achievement> achievements;
    private OnItemClickListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public interface OnItemClickListener {
        void onItemClick(Achievement achievement);
        void onEditClick(Achievement achievement);
    }

    public AchievementAdapter(List<Achievement> achievements, OnItemClickListener listener) {
        this.achievements = achievements;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_achievement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Achievement achievement = achievements.get(position);

        holder.titleText.setText(achievement.getTitle());
        holder.categoryText.setText(achievement.getCategory());

        if (achievement.getDateAchieved() != null) {
            holder.dateText.setText(dateFormat.format(achievement.getDateAchieved()));
        } else {
            holder.dateText.setText("");
        }

        int difficulty = achievement.getDifficulty();
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < difficulty; i++) {
            stars.append("★");
        }
        for (int i = difficulty; i < 5; i++) {
            stars.append("☆");
        }
        holder.difficultyStars.setText(stars.toString());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onItemClick(achievement);
                }
            }
        });

        holder.editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onEditClick(achievement);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return achievements.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        TextView categoryText;
        TextView dateText;
        TextView difficultyStars;
        ImageView achievementImage;
        ImageView editButton;
        LinearLayout difficultyContainer;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.achievementTitle);
            categoryText = itemView.findViewById(R.id.achievementCategory);
            dateText = itemView.findViewById(R.id.achievementDate);
            difficultyStars = itemView.findViewById(R.id.difficultyStars);
            achievementImage = itemView.findViewById(R.id.achievementImage);
            editButton = itemView.findViewById(R.id.editButton);
            difficultyContainer = itemView.findViewById(R.id.difficultyContainer);
        }
    }
}