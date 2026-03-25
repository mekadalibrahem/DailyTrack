package org.aristonis.dailytrack.app.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    private final List<HabitCategory> categories;
    private final OnCategoryInteractionListener interactionListener;

    public interface OnCategoryInteractionListener {
        void onDelete(HabitCategory category);
        void onInfoClick(HabitCategory category);
    }

    public CategoryAdapter(List<HabitCategory> categories, OnCategoryInteractionListener listener) {
        this.categories = categories;
        this.interactionListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HabitCategory category = categories.get(position);
        Context context = holder.itemView.getContext();

        holder.nameText.setText(category.name);
        holder.colorIndicator.setCardBackgroundColor(
                Color.parseColor(category.color != null ? category.color : "#000000")
        );

        // Click: Navigate to category information
        holder.itemView.setOnClickListener(v -> {
            if (interactionListener != null) {
                interactionListener.onInfoClick(category);
            }
        });

        // Long Click: Show confirmation dialog before delete
        holder.itemView.setOnLongClickListener(v -> {
            new MaterialAlertDialogBuilder(context)
                    .setTitle("Delete Category")
                    .setMessage("Are you sure you want to delete \"" + category.name + "\"?\n\nThis action cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (interactionListener != null) {
                            interactionListener.onDelete(category);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        MaterialCardView colorIndicator;

        ViewHolder(View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.text_category_name);
            colorIndicator = itemView.findViewById(R.id.card_color_indicator);
        }
    }
}