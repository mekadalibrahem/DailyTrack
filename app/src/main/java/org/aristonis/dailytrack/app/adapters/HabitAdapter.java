package org.aristonis.dailytrack.app.adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.database.entities.Habit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.ViewHolder> {

    public interface OnHabitClickListener {
        void onHabitClick(Habit habit);
    }

    private List<Habit> habits;
    private Map<Integer, Long> durationMap;
    private final OnHabitClickListener listener;

    // Constructor matching call site: (List<Habit>, OnHabitClickListener)
    public HabitAdapter(List<Habit> habits, OnHabitClickListener listener) {
        this.habits = habits != null ? habits : new ArrayList<>();
        this.listener = listener;
        this.durationMap = new HashMap<>();
    }

    // Optional: setter for duration map (updated from repository)
    @SuppressLint("NotifyDataSetChanged")
    public void setDurationMap(Map<Integer, Long> durationMap) {
        this.durationMap = durationMap != null ? durationMap : new HashMap<>();
        notifyDataSetChanged();
    }

    // Optional: update habits list
    @SuppressLint("NotifyDataSetChanged")
    public void setHabits(List<Habit> habits) {
        this.habits = habits != null ? habits : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_habit, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Habit habit = habits.get(position);
        holder.nameText.setText(habit.name);

        long durationSec = durationMap.getOrDefault(habit.id, 0L);
        holder.durationText.setText(formatDuration(durationSec));

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHabitClick(habit);
            }
        });
    }

    @Override
    public int getItemCount() {
        return habits.size();
    }

    private String formatDuration(long seconds) {
        if (seconds <= 0) return "Today: 0m";
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0) {
            return String.format("Today: %dh %dm", hours, minutes);
        }
        return String.format("Today: %dm", minutes);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView nameText;
        TextView durationText;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            nameText = itemView.findViewById(R.id.i_Habit_textView_name);
            durationText = itemView.findViewById(R.id.i_Habit_textView_duration);
        }
    }
}