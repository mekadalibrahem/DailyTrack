package org.aristonis.dailytrack.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;
import org.aristonis.dailytrack.databinding.ItemHabitLogBinding;

import java.util.List;

public class HabitLogAdapter extends RecyclerView.Adapter<HabitLogAdapter.ViewHolder> {

    public interface onLogDeleteListener {
        void onDelete(HabitLog log);
    }

    private final List<HabitLog> habitLogList;
    private final DateTimeFormater dateTimeFormater;
    private final onLogDeleteListener deleteListener;

    public HabitLogAdapter(List<HabitLog> habitLogList, onLogDeleteListener deleteListener) {
        this.habitLogList = habitLogList;
        this.dateTimeFormater = new DateTimeFormater();
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHabitLogBinding binding = ItemHabitLogBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HabitLog habitLog = habitLogList.get(position);
        holder.binding.iHabitLogTextViewDate.setText(dateTimeFormater.formatDate(habitLog.start_timestamp));
        holder.binding.iHabitLogTextViewStartTime.setText(dateTimeFormater.formatTime(habitLog.start_timestamp));
        holder.binding.iHabitLogTextViewDuration.setText(dateTimeFormater.formatDuration(habitLog.duration_seconds));
        holder.binding.iHabitLogMaterialButtonDelete.setOnClickListener(v -> {
            Context context = holder.itemView.getContext();
            String time = dateTimeFormater.formatTime(habitLog.start_timestamp);
            new MaterialAlertDialogBuilder(context)
                    .setTitle(context.getString(R.string.delete_log))
                    .setMessage(context.getString(R.string.msg_confirm_delete_log, time))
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

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemHabitLogBinding binding;

        public ViewHolder(ItemHabitLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
