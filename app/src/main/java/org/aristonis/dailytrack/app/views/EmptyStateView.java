package org.aristonis.dailytrack.app.views;

import static android.view.Gravity.CENTER;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.aristonis.dailytrack.databinding.LayoutEmptyStateViewBinding;

public class EmptyStateView extends LinearLayout {
    private LayoutEmptyStateViewBinding binding;

    public EmptyStateView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public EmptyStateView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public EmptyStateView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(VERTICAL);
        setGravity(CENTER);
        // UX Rule: Consistency - Inflate dedicated layout for uniform structure
        binding = LayoutEmptyStateViewBinding.inflate(LayoutInflater.from(context), this);
    }

    /**
     * Set the state with text only.
     */
    public void setState(@NonNull String title, @NonNull String subtitle) {
        binding.vEmptyStateViewTextTitle.setText(title);
        binding.vEmptyStateViewTextSubtitle.setText(subtitle);
    }

    /**
     * Set the state with icon and text.
     */
    public void setState(@DrawableRes int iconResId, @NonNull String title, @NonNull String subtitle) {
        binding.vEmptyStateViewImageIcon.setImageResource(iconResId);
        binding.vEmptyStateViewTextTitle.setText(title);
        binding.vEmptyStateViewTextSubtitle.setText(subtitle);
    }

    public void show() {
        setVisibility(VISIBLE);
    }

    public void hide() {
        setVisibility(GONE);
    }
}
