package com.example.mobileapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvTotalTasks, tvCompletedTasks;
    private LinearLayout containerTodayTasks, containerUpcomingTasks;
    private DatabaseHelper dbHelper;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI
        tvTotalTasks = findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = findViewById(R.id.tvCompletedTasks);
        containerTodayTasks = findViewById(R.id.containerTodayTasks);
        containerUpcomingTasks = findViewById(R.id.containerUpcomingTasks);
        
        Button btnViewTasks = findViewById(R.id.btnViewTasks);
        Button btnAddTask = findViewById(R.id.btnAddTask);
        btnLogout = findViewById(R.id.btnLogout);

        dbHelper = new DatabaseHelper(this);

        btnViewTasks.setOnClickListener(v -> {
            startActivity(new Intent(this, TaskListActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(this, AddTaskActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // --- Logout Logic ---
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear the stack and go to Login screen
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        refreshDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        // 1. Update Counts
        int total = dbHelper.getTasksCount();
        int completed = dbHelper.getCount(1);
        tvTotalTasks.setText(String.valueOf(total));
        tvCompletedTasks.setText(String.valueOf(completed));

        // 2. Refresh Today's Tasks Section
        containerTodayTasks.removeAllViews();
        Cursor todayCursor = dbHelper.getTasksForToday();
        if (todayCursor.getCount() == 0) {
            addEmptyMessage(containerTodayTasks, "No tasks for today!");
        } else {
            while (todayCursor.moveToNext()) {
                String title = todayCursor.getString(todayCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE));
                addTaskRow(containerTodayTasks, title);
            }
        }
        todayCursor.close();

        // 3. Refresh Upcoming Tasks Section
        containerUpcomingTasks.removeAllViews();
        Cursor upcomingCursor = dbHelper.getUpcomingTasks();
        if (upcomingCursor.getCount() == 0) {
            addEmptyMessage(containerUpcomingTasks, "No upcoming tasks.");
        } else {
            while (upcomingCursor.moveToNext()) {
                String title = upcomingCursor.getString(upcomingCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE));
                String date = upcomingCursor.getString(upcomingCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEADLINE));
                addTaskRow(containerUpcomingTasks, title + " - " + date);
            }
        }
        upcomingCursor.close();
    }

    private void addTaskRow(LinearLayout container, String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(16);
        textView.setTextColor(Color.parseColor("#202124")); // textPrimary
        textView.setPadding(20, 20, 20, 20);
        
        // Add a small divider
        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2));
        divider.setBackgroundColor(Color.parseColor("#EEEEEE"));

        container.addView(textView);
        container.addView(divider);
    }

    private void addEmptyMessage(LinearLayout container, String message) {
        TextView textView = new TextView(this);
        textView.setText(message);
        textView.setTextColor(Color.GRAY);
        textView.setPadding(20, 20, 20, 20);
        container.addView(textView);
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Exit UniPlanner")
                .setMessage("Are you sure you want to close the app?")
                .setPositiveButton("Yes", (dialog, which) -> finish())
                .setNegativeButton("No", null)
                .show();
    }
}
