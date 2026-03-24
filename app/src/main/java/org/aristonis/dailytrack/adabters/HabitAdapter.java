package org.aristonis.dailytrack.adabters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.backend.database.entities.Habit;

import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.ViewHolder> {
    private List<Habit> habits;

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view  = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_habit,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
       holder.getTitle().setText(habits.get(position).name);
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
            title = (TextView) view.findViewById(R.id.itemHabit_tv_title);
        }
        public TextView getTitle(){
            return title;
        }
    }
    public HabitAdapter(List<Habit> habits){
        this.habits=habits;
    }

}
