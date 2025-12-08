package com.example.taskplannerapp.ui.task;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    public interface OnTaskDeleteListener {
        void onDelete(Task task);
    }

    private final Context context;
    private List<Task> taskList;


    private OnTaskSaveListener listener;




    public TaskAdapter(Context context, List<Task> taskList, OnTaskSaveListener listener) {
        this.context = context;
        this.taskList = taskList;

    }
    public interface OnTaskSaveListener {
        void onSave(Task task);
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails, tvTime;
        ImageButton btnSave;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDetails = itemView.findViewById(R.id.tvTaskDetails);
            tvTime = itemView.findViewById(R.id.tvTaskTime);
            btnSave = itemView.findViewById(R.id.btnSaveTask);
        }
    }

    @NonNull
    @Override
    public TaskAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskAdapter.ViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDetails.setText(task.getDetails());
        holder.tvTime.setText(task.getTime());

        // Optional: Color based on done or not
        int titleColor = ContextCompat.getColor(context,
                task.isDone() ? android.R.color.holo_green_dark : android.R.color.black
        );
        holder.tvTitle.setTextColor(titleColor);


        holder.btnSave.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSave(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void updateTasks(List<Task> newList) {
        this.taskList = newList;
        notifyDataSetChanged();
    }
}
