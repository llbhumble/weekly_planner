package com.example.taskplannerapp.ui.task;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import java.util.List;

public class VerticalWeekAdapter extends RecyclerView.Adapter<VerticalWeekAdapter.ViewHolder> {

    public interface OnDayClickListener {
        void onDayClick(WeekDayVertical day);
    }

    private List<WeekDayVertical> week;
    private OnDayClickListener listener;

    public VerticalWeekAdapter(List<WeekDayVertical> week, OnDayClickListener listener) {
        this.week = week;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDay, tvDate;
        public ViewHolder(View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tvDayVertical);
            tvDate = itemView.findViewById(R.id.tvDateVertical);
        }
    }

    @NonNull
    @Override
    public VerticalWeekAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_week_vertical, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VerticalWeekAdapter.ViewHolder holder, int position) {
        WeekDayVertical day = week.get(position);
        holder.tvDay.setText(day.getDayName());
        holder.tvDate.setText(day.getDate());
        holder.itemView.setOnClickListener(v -> listener.onDayClick(day));
    }

    @Override
    public int getItemCount() {
        return week.size();
    }
}
