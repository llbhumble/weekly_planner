package com.example.taskplannerapp.ui.task;

import android.app.AlertDialog;
import android.content.Context;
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

import java.util.List;

public class VerticalWeekAdapter extends RecyclerView.Adapter<VerticalWeekAdapter.ViewHolder> {

    public interface OnAddClickListener {
        void onAddRequested(long dateMillis);
    }

    private final Context context;
    private List<WeekDayVertical> week;
    private final TaskRepository repo;
    private final OnAddClickListener addListener;
    RecyclerView recyclerDailyTasks;
    public VerticalWeekAdapter(Context context,
                               List<WeekDayVertical> week,
                               TaskRepository repo,
                               OnAddClickListener addListener) {
        this.context = context;
        this.week = week;
        this.repo = repo;
        this.addListener = addListener;
    }

    @NonNull
    @Override
    public VerticalWeekAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_week_vertical, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VerticalWeekAdapter.ViewHolder holder, int position) {
        WeekDayVertical day = week.get(position);
        holder.tvDayName.setText(day.getDayName());
        holder.tvDate.setText(day.getDateString());

        // load tasks for this date
        List<Task> tasksForDay =
                repo.getTasksForDate(day.getDateMillis());

        DailyTaskAdapter dailyAdapter =
                new DailyTaskAdapter(tasksForDay, repo);

        holder.recyclerDaily.setAdapter(dailyAdapter);

        // set up the inner recycler
        dailyAdapter = new DailyTaskAdapter(tasksForDay,repo);
        holder.recyclerDaily.setLayoutManager(new LinearLayoutManager(context));
        holder.recyclerDaily.setAdapter(dailyAdapter);

        // make the header clickable to request adding a task
        holder.container.setOnClickListener(v -> {
            if (addListener != null) addListener.onAddRequested(day.getDateMillis());
        });
    }

    @Override
    public int getItemCount() {
        return week == null ? 0 : week.size();
    }

    public void updateWeek(List<WeekDayVertical> newWeek) {
        this.week = newWeek;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        LinearLayout container;
        TextView tvDayName, tvDate;
        RecyclerView recyclerDaily;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.container_day_vertical);
            tvDayName = itemView.findViewById(R.id.tvDayNameVertical);
            tvDate = itemView.findViewById(R.id.tvDateVertical);
            recyclerDaily = itemView.findViewById(R.id.recycler_daily_tasks);
            // optimize nested recycler:
            recyclerDaily.setNestedScrollingEnabled(false);
        }
    }
}
