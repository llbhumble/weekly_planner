package com.example.taskplannerapp.ui.task;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class VerticalWeekAdapter extends RecyclerView.Adapter<VerticalWeekAdapter.ViewHolder> {

    public interface OnDayClickListener {
        void onDayClick(WeekDayVertical day);

        void onTaskSaved();
    }

    private final Context context;
    private List<WeekDayVertical> weekList;
    private final OnDayClickListener listener;

    public VerticalWeekAdapter(Context context,
                               List<WeekDayVertical> weekList,
                               OnDayClickListener listener) {

        this.context = context;
        this.weekList = weekList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_week_vertical, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeekDayVertical day = weekList.get(position);

        holder.tvDayName.setText(day.getDayName());
        holder.tvDate.setText(day.getDateString());

        // --- Logic to Disable Past Days ---
        final Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        // Check if the item date is strictly before midnight today
        boolean isPastDate = day.getDateMillis() < today.getTimeInMillis();

        // 1. Set Visual State (Highlighting and Disabling)
        if (day.isSelected()) {
            // Selected state takes priority
            holder.container.setBackgroundColor(ContextCompat.getColor(context, R.color.light_yellow));
            holder.container.setAlpha(1.0f);
        } else if (isPastDate) {
            // Past date state
            holder.container.setBackgroundColor(Color.TRANSPARENT);
            holder.container.setAlpha(0.4f); // Dim the past day
        } else {
            // Future or current day (not selected)
            holder.container.setBackgroundColor(Color.TRANSPARENT);
            holder.container.setAlpha(1.0f);
        }

        // 2. Set Clickability
        if (isPastDate) {
            holder.itemView.setOnClickListener(null); // Disable click handler
            holder.itemView.setClickable(false);
            holder.itemView.setFocusable(false);
        } else {
            // Enable click for today and future days
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onDayClick(day);
            });
            holder.itemView.setClickable(true);
            holder.itemView.setFocusable(true);
        }


    }

    @Override
    public int getItemCount() {
        return weekList.size();
    }

    public void updateWeek(List<WeekDayVertical> newList) {
        this.weekList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        LinearLayout container;
        TextView tvDayName, tvDate;
        LinearLayout tasksContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            container = itemView.findViewById(R.id.container_day_vertical);
            tvDayName = itemView.findViewById(R.id.tvDayNameVertical);
            tvDate = itemView.findViewById(R.id.tvDateVertical);

        }
    }
}