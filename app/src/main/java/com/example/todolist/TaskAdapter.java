package com.example.todolist;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private List<Task> taskList;
    private Context context;
    private DatabaseHelper dbHelper;
    private OnTaskUpdateListener listener;

    public interface OnTaskUpdateListener {
        void onTaskUpdated();
    }

    public TaskAdapter(List<Task> taskList, Context context) {
        this.taskList = taskList;
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
        if (context instanceof OnTaskUpdateListener) {
            this.listener = (OnTaskUpdateListener) context;
        }
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.titleText.setText(task.getTitle());
        holder.descriptionText.setText(task.getDescription());
        holder.dateText.setText(task.getDateCreated());
        holder.priorityText.setText(task.getPriority());
        holder.completedCheckBox.setChecked(task.isCompleted());

        // Set priority color
        int priorityColor = getPriorityColor(task.getPriority());
        holder.priorityText.setTextColor(priorityColor);

        // Strike through completed tasks
        if (task.isCompleted()) {
            holder.titleText.setPaintFlags(holder.titleText.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.descriptionText.setPaintFlags(holder.descriptionText.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.titleText.setPaintFlags(holder.titleText.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.descriptionText.setPaintFlags(holder.descriptionText.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Checkbox change listener
        holder.completedCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            dbHelper.updateTask(task);
            notifyItemChanged(position);
            if (listener != null) {
                listener.onTaskUpdated();
            }
        });

        // Edit button click
        holder.editButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddEditTaskActivity.class);
            intent.putExtra("task_id", task.getId());
            intent.putExtra("is_edit_mode", true);
            context.startActivity(intent);
        });

        // Delete button click
        holder.deleteButton.setOnClickListener(v -> {
            dbHelper.deleteTask(task.getId());
            taskList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, taskList.size());
            Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onTaskUpdated();
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    private int getPriorityColor(String priority) {
        switch (priority) {
            case "High":
                return ContextCompat.getColor(context, android.R.color.holo_red_dark);
            case "Medium":
                return ContextCompat.getColor(context, android.R.color.holo_orange_dark);
            case "Low":
                return ContextCompat.getColor(context, android.R.color.holo_green_dark);
            default:
                return ContextCompat.getColor(context, android.R.color.black);
        }
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        public TextView titleText, descriptionText, dateText, priorityText;
        public CheckBox completedCheckBox;
        public ImageButton editButton, deleteButton;

        public TaskViewHolder(View view) {
            super(view);
            titleText = view.findViewById(R.id.text_title);
            descriptionText = view.findViewById(R.id.text_description);
            dateText = view.findViewById(R.id.text_date);
            priorityText = view.findViewById(R.id.text_priority);
            completedCheckBox = view.findViewById(R.id.checkbox_completed);
            editButton = view.findViewById(R.id.button_edit);
            deleteButton = view.findViewById(R.id.button_delete);
        }
    }
}