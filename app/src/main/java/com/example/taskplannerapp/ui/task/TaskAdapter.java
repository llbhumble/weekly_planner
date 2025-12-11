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
        Task task = taskList.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDetails.setText(task.getDetails() == null ? "" : task.getDetails());
        holder.tvTime.setText(task.getTime() == null ? "" : task.getTime());
        holder.cbDone.setOnCheckedChangeListener(null); // remove old listener
        holder.cbDone.setChecked(task.isDone());

        // background color: green for done, red for undone
        holder.container.setBackgroundColor(task.isDone() ? Color.parseColor("#C8E6C9") : Color.parseColor("#FFCDD2"));

        // when checkbox toggled, update DB and UI immediately
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // update model
            task.setDone(isChecked);

            // persist
            repository.setTaskDone(task.getId(), isChecked);

            // update background
            holder.container.setBackgroundColor(isChecked ? Color.parseColor("#C8E6C9") : Color.parseColor("#FFCDD2"));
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
