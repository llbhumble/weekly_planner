package com.example.taskplannerapp.ui.task;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;

import java.util.List;

public class VerticalWeekAdapter extends RecyclerView.Adapter<VerticalWeekAdapter.ViewHolder> {

    public interface OnDayClickListener {
        void onDayClick(WeekDayVertical day);
    }

    private Context context;
    private List<WeekDayVertical> weekList;
    private OnDayClickListener listener;

    public VerticalWeekAdapter(Context context,
                               List<WeekDayVertical> weekList,
                               OnDayClickListener listener) {

        this.context = context;
        this.weekList = weekList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_week_vertical, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeekDayVertical day = weekList.get(position);

        holder.tvDayName.setText(day.getDayName());
        holder.tvDate.setText(day.getDateString());

        // highlight selected date
        if (day.isSelected()) {
            holder.container.setBackgroundColor(context.getColor(R.color.light_yellow));
        } else {
            holder.container.setBackgroundColor(Color.TRANSPARENT);
        }

        // click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDayClick(day);
        });
    }

    @Override
    public int getItemCount() {
        return weekList.size();
    }

    // when week changes (DatePicker or clicking)
    public void updateWeek(List<WeekDayVertical> newList) {
        this.weekList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        LinearLayout container;
        TextView tvDayName, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            container = itemView.findViewById(R.id.container_day_vertical);
            tvDayName = itemView.findViewById(R.id.tvDayNameVertical);
            tvDate = itemView.findViewById(R.id.tvDateVertical);
        }
    }
}
