package org.aristonis.dailytrack.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.database.entities.Habit;

import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.ViewHolder> {
    private final List<Habit> habits;
    private final OnHabitClickListener listener;
    public interface OnHabitClickListener {
        void onHabitClick(Habit habit);
    }
    public HabitAdapter(List<Habit> habits,OnHabitClickListener listener){
        this.habits=habits;
        this.listener = listener;
    }
    @NonNull
    @Override
    public HabitAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view  = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_habit,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Habit habit = habits.get(position);
        holder.title.setText(habit.name);

        // 4. Set click listener on the entire item view
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHabitClick(habit);
            }
        });
    }

    @Override
    public int getItemCount() {
        return habits.size();
    }

    public static class ViewHolder extends  RecyclerView.ViewHolder
    {
        private final TextView title ;
        public ViewHolder(View view){
            super(view);
            title = view.findViewById(R.id.itemHabit_tv_title);
        }
        public TextView getTitle(){
            return title;
        }
    }


}
