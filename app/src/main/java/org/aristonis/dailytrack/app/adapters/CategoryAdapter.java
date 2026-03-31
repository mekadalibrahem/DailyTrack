package org.aristonis.dailytrack.app.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.databinding.ItemCategoryBinding;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    private List<HabitCategory> categories;
    private final OnCategoryInteractionListener interactionListener;

    public interface OnCategoryInteractionListener {
        void onDelete(HabitCategory category);
        void onInfoClick(HabitCategory category);
    }

    public CategoryAdapter(List<HabitCategory> categories, OnCategoryInteractionListener listener) {
        this.categories = categories != null ? categories : new ArrayList<>();
        this.interactionListener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setCategories(List<HabitCategory> categories) {
        this.categories = categories != null ? categories : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (categories == null || position >= categories.size()) return;
        
        HabitCategory category = categories.get(position);
        Context context = holder.itemView.getContext();

        holder.binding.iCategoryTextViewName.setText(category.name);
        try {
            holder.binding.iCategoryMaterialCardViewColorIndicator.setCardBackgroundColor(
                    Color.parseColor(category.color != null ? category.color : "#000000")
            );
        } catch (IllegalArgumentException e) {
            holder.binding.iCategoryMaterialCardViewColorIndicator.setCardBackgroundColor(Color.BLACK);
        }

        holder.itemView.setOnClickListener(v -> {
            if (interactionListener != null) {
                interactionListener.onInfoClick(category);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            new MaterialAlertDialogBuilder(context)
                    .setTitle(R.string.delete_category)
                    .setMessage(context.getString(R.string.msg_confirm_delete_category, category.name))
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        if (interactionListener != null) {
                            interactionListener.onDelete(category);
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCategoryBinding binding;

        ViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
