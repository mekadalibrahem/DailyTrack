package org.aristonis.dailytrack.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.aristonis.dailytrack.app.database.entities.HabitLog;
import java.util.List;


import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;

public class HabitLogAdapter extends RecyclerView.Adapter<HabitLogAdapter.ViewHolder> {

    public interface  onLogDeleteListener{
        void onDelete(HabitLog log);
    }
    private final List<HabitLog> habitLogList;
    private  final DateTimeFormater dateTimeFormater;
    private final onLogDeleteListener deleteListener;

    public HabitLogAdapter(List<HabitLog> habitLogList, onLogDeleteListener deleteListener) {
        this.habitLogList = habitLogList;
        this.dateTimeFormater = new DateTimeFormater();
        this.deleteListener = deleteListener;

    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(
                LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_habit_log,parent,false)
        );
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HabitLog habitLog = habitLogList.get(position);
        holder.getTextViewDate().setText(dateTimeFormater.formatDate(habitLog.start_timestamp));
        holder.getTextViewTime().setText(dateTimeFormater.formatTime(habitLog.start_timestamp));
        holder.getTextViewDuration().setText(dateTimeFormater.formatDuration(habitLog.duration_seconds));
        holder.getBtnDelete().setOnClickListener(v -> {
            Context context = holder.itemView.getContext();
            String time = dateTimeFormater.formatTime(habitLog.start_timestamp);
            new MaterialAlertDialogBuilder(context)
                    .setTitle(context.getString(R.string.delete_log))
                    .setMessage(context.getString(R.string.msg_confirm_delete_log,time))
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                            deleteListener.onDelete(habitLog);
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return habitLogList.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder{
        private final TextView textViewDate;
        private final TextView textViewTime;
        private final TextView textViewDuration;
        private final MaterialButton btnDelete;
        public ViewHolder(View view){
            super(view);
            textViewDate = view.findViewById(R.id.i_HabitLog_textView_date);
            textViewTime = view.findViewById(R.id.i_HabitLog_textView_startTime);
            textViewDuration = view.findViewById(R.id.i_HabitLog_textView_duration);
            btnDelete = view.findViewById(R.id.i_HabitLog_button_delete);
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

        public MaterialButton getBtnDelete() {
            return btnDelete;
        }
    }


}
