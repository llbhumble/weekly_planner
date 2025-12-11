package com.example.taskplannerapp.ui.task;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;
import com.example.taskplannerapp.data.TaskRepository;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    private final Context context;
    private List<Task> taskList;
    private final TaskRepository repository;

    // Define colors as constants for cleanliness and efficiency
    private final int doneColor = Color.parseColor("#C8E6C9"); // Light Green
    private final int undoneColor = Color.parseColor("#FFCDD2"); // Light Red

    public TaskAdapter(Context context, List<Task> taskList, TaskRepository repository) {
        this.context = context;
        this.taskList = taskList;
        this.repository = repository;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout container;
        CheckBox cbDone;
        TextView tvTitle, tvDetails, tvTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.container_task);
            cbDone = itemView.findViewById(R.id.cbTaskDone);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDetails = itemView.findViewById(R.id.tvTaskDetails);
            tvTime = itemView.findViewById(R.id.tvTaskTime);
        }
    }

    @NonNull
    @Override
    public TaskAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskAdapter.ViewHolder holder, int position) {
        // Use position to safely retrieve the task
        Task task = taskList.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDetails.setText(task.getDetails() == null ? "" : task.getDetails());
        holder.tvTime.setText(task.getTime() == null ? "" : task.getTime());

        // Remove old listener before setting checked state to avoid unwanted triggers
        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(task.isDone());

        // Set initial background color based on current done state
        holder.container.setBackgroundColor(task.isDone() ? doneColor : undoneColor);

        // Listener for state change
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {

            // 1. Update the local model immediately
            task.setDone(isChecked);

            // 2. Update the background color immediately (UI Thread is safe)
            holder.container.setBackgroundColor(isChecked ? doneColor : undoneColor);

            // 3. Persist to database on a separate thread (CRITICAL FIX)
            new Thread(() -> {
                repository.setTaskDone(task.getId(), isChecked);
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return taskList == null ? 0 : taskList.size();
    }

    // update list and refresh
    public void updateTasks(List<Task> newList) {
        this.taskList = newList;
        notifyDataSetChanged();
    }
}