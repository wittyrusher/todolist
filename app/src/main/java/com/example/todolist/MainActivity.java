package com.example.todolist;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskUpdateListener {
    private static final String TAG = "MainActivity";

    private RecyclerView recyclerView;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private DatabaseHelper dbHelper;
    private TextView emptyView;
    private TextView statsView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "onCreate: Activity created");

        initViews();
        setupRecyclerView();
        setupFAB();

        dbHelper = new DatabaseHelper(this);
        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Activity resumed");
        loadTasks();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Activity paused");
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
        recyclerView = findViewById(R.id.recycler_view_tasks);
        emptyView = findViewById(R.id.text_empty_view);
        statsView = findViewById(R.id.text_stats);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
    }

    private void setupFAB() {
        FloatingActionButton fab = findViewById(R.id.fab_add_task);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            startActivity(intent);
        });
    }

    private void loadTasks() {
        taskList = dbHelper.getAllTasks();

        if (taskAdapter == null) {
            taskAdapter = new TaskAdapter(taskList, this);
            recyclerView.setAdapter(taskAdapter);
        } else {
            taskAdapter.notifyDataSetChanged();
        }

        updateUI();
        updateStats();
    }

    private void updateUI() {
        if (taskList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }

    private void updateStats() {
        int totalTasks = taskList.size();
        int completedTasks = 0;

        for (Task task : taskList) {
            if (task.isCompleted()) {
                completedTasks++;
            }
        }

        String statsText = "Total: " + totalTasks + " | Completed: " + completedTasks +
                " | Pending: " + (totalTasks - completedTasks);
        statsView.setText(statsText);
    }

    @Override
    public void onTaskUpdated() {
        loadTasks();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete_completed) {
            deleteCompletedTasks();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void deleteCompletedTasks() {
        for (Task task : taskList) {
            if (task.isCompleted()) {
                dbHelper.deleteTask(task.getId());
            }
        }
        loadTasks();
    }
}