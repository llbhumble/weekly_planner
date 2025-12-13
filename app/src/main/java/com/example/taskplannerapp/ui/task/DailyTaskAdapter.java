package com.example.taskplannerapp.ui.task;

import android.content.Context;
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

public class DailyTaskAdapter
        extends RecyclerView.Adapter<DailyTaskAdapter.ViewHolder> {

    private final Context context;
    private final List<Task> tasks;
    private final TaskRepository repository;

    public DailyTaskAdapter(
            Context context,
            List<Task> tasks,
            TaskRepository repository
    ) {
        this.context = context;
        this.tasks = tasks;
        this.repository = repository;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_task_daily, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvTime.setText(task.getTime());

        // ✅ COLOR BY DONE / UNDONE
        holder.itemView.setBackgroundColor(
                task.isDone()
                        ? Color.parseColor("#E8F5E9") // green
                        : Color.parseColor("#FDECEA") // red
        );

        holder.btnDelete.setOnClickListener(v -> {
            repository.deleteTask(task.getId());
            tasks.remove(position);
            notifyItemRemoved(position);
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
