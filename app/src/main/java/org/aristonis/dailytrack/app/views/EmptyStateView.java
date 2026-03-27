package org.aristonis.dailytrack.app.views;

import static android.view.Gravity.CENTER;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.aristonis.dailytrack.R;

public class EmptyStateView extends LinearLayout {
    private TextView v_emptyStateView_textTitle;
    private TextView v_emptyStateView_textSubtitle;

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
        LayoutInflater.from(context).inflate(R.layout.layout_empty_state_view, this, true);

        v_emptyStateView_textTitle = findViewById(R.id.v_emptyStateView_textTitle);
        v_emptyStateView_textSubtitle = findViewById(R.id.v_emptyStateView_textSubtitle);
    }

    public void setState(@NonNull String title, @NonNull String subtitle) {
        v_emptyStateView_textTitle.setText(title);
        v_emptyStateView_textSubtitle.setText(subtitle);
    }

    public void show() {
        setVisibility(VISIBLE);
    }

    public void hide() {
        setVisibility(GONE);
    }
}
