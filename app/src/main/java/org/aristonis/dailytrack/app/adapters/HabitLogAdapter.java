package org.aristonis.dailytrack.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.aristonis.dailytrack.app.database.entities.HabitLog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.aristonis.dailytrack.R;
public class HabitLogAdapter extends RecyclerView.Adapter<HabitLogAdapter.ViewHolder> {

    private final List<HabitLog> habitLogList;
    private final SimpleDateFormat dateFormatter = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private final SimpleDateFormat timeFormatter = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public HabitLogAdapter(List<HabitLog> habitLogList) {
        this.habitLogList = habitLogList;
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

        Date dateObj = new Date(habitLog.start_timestamp);

        holder.getTextViewDate().setText(dateFormatter.format(dateObj));
        holder.getTextViewTime().setText(timeFormatter.format(dateObj));


        holder.getTextViewDuration().setText(String.valueOf(habitLog.duration_seconds));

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
