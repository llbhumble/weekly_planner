package com.example.taskplannerapp.ui.home;

import com.example.taskplannerapp.data.Task;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;

import java.util.Calendar;
import java.util.List;

public class WeekAdapter extends RecyclerView.Adapter<WeekAdapter.ViewHolder> {

    private List<WeekDay> weekDays;
    private Calendar calendar;

    public WeekAdapter(List<WeekDay> weekDays, Calendar calendar) {
        this.weekDays = weekDays;
        this.calendar = calendar;   // ✅ now it is properly assigned
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_week_day, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeekDay day = weekDays.get(position);

        holder.dayText.setText(day.getDayName());
        holder.dateText.setText(day.getDate());

        holder.tasksLayout.removeAllViews();

        for (Task task : day.getTasks()) {
            TextView t = new TextView(holder.itemView.getContext());
            t.setText(task.getTitle());
            t.setTextSize(14f);
            t.setTextColor(task.isDone() ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));
            holder.tasksLayout.addView(t);
        }

        // highlight today
        Calendar today = Calendar.getInstance();
        boolean isToday =
                today.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                        today.get(Calendar.MONTH) == calendar.get(Calendar.MONTH) &&
                        today.get(Calendar.DAY_OF_MONTH) == Integer.parseInt(day.getDate());

        holder.container.setBackgroundColor(
                isToday ? Color.parseColor("#FFEB3B") : Color.TRANSPARENT
        );
    }

    @Override
    public int getItemCount() {
        return weekDays.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout container;
        TextView dayText, dateText;
        LinearLayout tasksLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = (LinearLayout) itemView;
            dayText = itemView.findViewById(R.id.text_day);
            dateText = itemView.findViewById(R.id.text_date);
            tasksLayout = itemView.findViewById(R.id.layout_tasks);
        }
    }
}
