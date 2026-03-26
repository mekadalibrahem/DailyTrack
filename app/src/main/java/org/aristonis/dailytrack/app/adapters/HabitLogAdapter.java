package org.aristonis.dailytrack.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import java.util.List;


import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;

public class HabitLogAdapter extends RecyclerView.Adapter<HabitLogAdapter.ViewHolder> {

    private final List<HabitLog> habitLogList;
    private  final DateTimeFormater dateTimeFormater;

    public HabitLogAdapter(List<HabitLog> habitLogList) {
        this.habitLogList = habitLogList;
        this.dateTimeFormater = new DateTimeFormater();

    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(
                LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.habit_log_item,parent,false)
        );
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HabitLog habitLog = habitLogList.get(position);
        holder.getTextViewDate().setText(dateTimeFormater.formatDate(habitLog.start_timestamp));
        holder.getTextViewTime().setText(dateTimeFormater.formatTime(habitLog.start_timestamp));
        holder.getTextViewDuration().setText(dateTimeFormater.formatDuration(habitLog.duration_seconds));
    }

    @Override
    public int getItemCount() {
        return habitLogList.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder{
        private final TextView textViewDate;
        private final TextView textViewTime;
        private final TextView textViewDuration;
        public ViewHolder(View view){
            super(view);
            textViewDate = view.findViewById(R.id.i_HabitLog_textView_date);
            textViewTime = view.findViewById(R.id.i_HabitLog_textView_startTime);
            textViewDuration = view.findViewById(R.id.i_HabitLog_textView_duration);
        }

        public TextView getTextViewDate() {
            return textViewDate;
        }

        public TextView getTextViewTime() {
            return textViewTime;
        }

        public TextView getTextViewDuration() {
            return textViewDuration;
        }
    }

}
