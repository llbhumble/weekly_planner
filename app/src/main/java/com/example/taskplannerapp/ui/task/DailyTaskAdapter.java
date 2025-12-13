package com.example.taskplannerapp.ui.task;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;
import com.example.taskplannerapp.data.TaskRepository;

import java.util.List;

public class DailyTaskAdapter extends RecyclerView.Adapter<DailyTaskAdapter.ViewHolder> {

    private List<Task> tasks;
    private TaskRepository repository;

    public DailyTaskAdapter(List<Task> tasks, TaskRepository repository) {
        this.tasks = tasks;
        this.repository = repository;
    }

    public void updateTasks(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task_daily, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvTime.setText(task.getTime());

        // 🟥🟩 background color
        holder.itemView.setBackgroundColor(
                task.isDone()
                        ? Color.parseColor("#C8E6C9") // green
                        : Color.parseColor("#FFCDD2") // red
        );

        // Tap card -> toggle done
        holder.itemView.setOnClickListener(v -> {
            boolean newState = !task.isDone();
            task.setDone(newState);
            repository.setTaskDone(task.getId(), newState);
            notifyItemChanged(holder.getAdapterPosition());
        });

        // Delete
        holder.btnDelete.setOnClickListener(v -> {
            repository.deleteTask(task.getId());
            tasks.remove(holder.getAdapterPosition());
            notifyItemRemoved(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime;
        ImageButton btnDelete;



        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvTime = itemView.findViewById(R.id.tvTaskTime);
            btnDelete = itemView.findViewById(R.id.btnDelete);

        }
    }
}
