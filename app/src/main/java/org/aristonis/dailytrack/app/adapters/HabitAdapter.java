package org.aristonis.dailytrack.app.adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;
import org.aristonis.dailytrack.databinding.ItemHabitBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.ViewHolder> {

    public interface OnHabitClickListener {
        void onHabitClick(Habit habit);
        void onQuickLogClick(Habit habit);
    }

    private List<Habit> habits;
    private Map<Integer, Long> durationMap;
    private Map<Integer, Integer> countMap;
    private final OnHabitClickListener listener;
    private final DateTimeFormater formater;

    public HabitAdapter(List<Habit> habits, OnHabitClickListener listener) {
        this.habits = habits != null ? habits : new ArrayList<>();
        this.listener = listener;
        this.durationMap = new HashMap<>();
        this.countMap = new HashMap<>();
        formater = new DateTimeFormater();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setDurationMap(Map<Integer, Long> durationMap) {
        this.durationMap = durationMap != null ? durationMap : new HashMap<>();
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setCountMap(Map<Integer, Integer> countMap) {
        this.countMap = countMap != null ? countMap : new HashMap<>();
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setHabits(List<Habit> habits) {
        this.habits = habits != null ? habits : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHabitBinding binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Habit habit = habits.get(position);
        holder.binding.iHabitTextViewName.setText(habit.name);

        long durationSec = durationMap.getOrDefault(habit.id, 0L);
        int count = countMap.getOrDefault(habit.id, 0);
        holder.binding.iHabitTextViewDuration.setText(holder.itemView.getContext().getString(R.string.today_duration_count_text, formater.formatDuration(durationSec), count));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHabitClick(habit);
            }
        });

        holder.binding.iHabitMaterialButtonQuickLog.setOnClickListener(v -> {
            if (listener != null) {
                listener.onQuickLogClick(habit);
            }
        });
    }

    @Override
    public int getItemCount() {
        return habits.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemHabitBinding binding;

        ViewHolder(ItemHabitBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
