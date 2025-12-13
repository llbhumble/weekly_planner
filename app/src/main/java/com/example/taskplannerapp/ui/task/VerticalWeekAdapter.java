package com.example.taskplannerapp.ui.task;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;
import com.example.taskplannerapp.data.TaskRepository;

import java.util.Calendar;
import java.util.List;

public class VerticalWeekAdapter
        extends RecyclerView.Adapter<VerticalWeekAdapter.ViewHolder> {

    private final List<WeekDayVertical> week;
    private final TaskRepository repository;
    private final OnDayClickListener listener;

    public interface OnDayClickListener {
        void onDayClick(long dateMillis);
    }

    public VerticalWeekAdapter(
            List<WeekDayVertical> week,
            TaskRepository repository,
            OnDayClickListener listener
    ) {
        this.week = week;
        this.repository = repository;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_week_vertical, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        WeekDayVertical day = week.get(position);

        holder.tvDayName.setText(day.getDayName());
        holder.tvDate.setText(day.getDateString());

        long today = todayMillis();
        boolean isPast = day.getDateMillis() < today;

        // ---------- PAST DAY HANDLING ----------
        if (isPast) {
            holder.container.setAlpha(0.35f);
            holder.container.setClickable(false);
            holder.recyclerDailyTasks.setVisibility(View.GONE);
        } else {
            holder.container.setAlpha(1f);
            holder.recyclerDailyTasks.setVisibility(View.VISIBLE);

            holder.container.setOnClickListener(v ->
                    listener.onDayClick(day.getDateMillis())
            );
        }

        // ---------- DAILY TASK LIST ----------
        List<Task> tasks = repository.getTasksForDate(day.getDateMillis());
        DailyTaskAdapter dailyAdapter =
                new DailyTaskAdapter(holder.itemView.getContext(), tasks, repository);

        holder.recyclerDailyTasks.setLayoutManager(
                new LinearLayoutManager(holder.itemView.getContext())
        );
        holder.recyclerDailyTasks.setAdapter(dailyAdapter);
    }

    @Override
    public int getItemCount() {
        return week.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        LinearLayout container;
        TextView tvDayName, tvDate;
        RecyclerView recyclerDailyTasks;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.container_day_vertical);
            tvDayName = itemView.findViewById(R.id.tvDayNameVertical);
            tvDate = itemView.findViewById(R.id.tvDateVertical);
            recyclerDailyTasks = itemView.findViewById(R.id.recycler_daily_tasks);
        }
    }

    private long todayMillis() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
