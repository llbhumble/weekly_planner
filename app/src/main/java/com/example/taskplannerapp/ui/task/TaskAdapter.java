package com.example.taskplannerapp.ui.task;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    public interface OnTaskDeleteListener {
        void onDelete(Task task);
    }

    private Context context;
    private List<Task> taskList;
    private OnTaskDeleteListener listener;

    public TaskAdapter(Context context, List<Task> taskList, OnTaskDeleteListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails, tvTime;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDetails = itemView.findViewById(R.id.tvTaskDetails);
            tvTime = itemView.findViewById(R.id.tvTaskTime);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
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
        Task task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvDetails.setText(task.getDetails());
        holder.tvTime.setText(task.getTime());

        // Set title color: green if done, red if not (optional: use task.getMood or done flag)
        // For now, default black
        holder.tvTitle.setTextColor(context.getResources().getColor(android.R.color.black));

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}
