package com.example.todolist;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

public class AddEditTaskActivity extends AppCompatActivity {
    private static final String TAG = "AddEditTaskActivity";

    private EditText editTitle, editDescription;
    private Spinner spinnerPriority;
    private DatabaseHelper dbHelper;
    private boolean isEditMode = false;
    private int taskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        Log.d(TAG, "onCreate: Activity created");

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        initViews();
        setupPrioritySpinner();

        dbHelper = new DatabaseHelper(this);

        // Check if this is edit mode
        if (getIntent().hasExtra("task_id")) {
            isEditMode = true;
            taskId = getIntent().getIntExtra("task_id", -1);
            setTitle("Edit Task");
            loadTaskData();
        } else {
            setTitle("Add Task");
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: Activity started");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Activity resumed");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Activity paused");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: Activity stopped");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Activity destroyed");
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private void initViews() {
        editTitle = findViewById(R.id.edit_title);
        editDescription = findViewById(R.id.edit_description);
        spinnerPriority = findViewById(R.id.spinner_priority);
    }

    private void setupPrioritySpinner() {
        String[] priorities = {"High", "Medium", "Low"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, priorities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);
        spinnerPriority.setSelection(1); // Default to Medium
    }

    private void loadTaskData() {
        Task task = dbHelper.getTask(taskId);
        if (task != null) {
            editTitle.setText(task.getTitle());
            editDescription.setText(task.getDescription());

            // Set priority spinner selection
            String[] priorities = {"High", "Medium", "Low"};
            for (int i = 0; i < priorities.length; i++) {
                if (priorities[i].equals(task.getPriority())) {
                    spinnerPriority.setSelection(i);
                    break;
                }
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.add_edit_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_save) {
            saveTask();
            return true;
        } else if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void saveTask() {
        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();

        if (title.isEmpty()) {
            editTitle.setError("Title is required");
            editTitle.requestFocus();
            return;
        }

        if (isEditMode) {
            Task task = dbHelper.getTask(taskId);
            if (task != null) {
                task.setTitle(title);
                task.setDescription(description);
                task.setPriority(priority);

                int rowsAffected = dbHelper.updateTask(task);
                if (rowsAffected > 0) {
                    Toast.makeText(this, "Task updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update task", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            Task newTask = new Task(title, description, priority);
            long id = dbHelper.addTask(newTask);

            if (id != -1) {
                Toast.makeText(this, "Task added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show();
            }
        }
    }
}