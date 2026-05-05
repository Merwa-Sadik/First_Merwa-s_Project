package com.example.mobileapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private List<Task> allTasks; 
    private DatabaseHelper dbHelper;
    private EditText etSearch;
    private Button btnAll, btnToday, btnUpcoming;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        dbHelper = new DatabaseHelper(this);
        allTasks = new ArrayList<>();

        etSearch = findViewById(R.id.etSearch);
        btnAll = findViewById(R.id.btnAll);
        btnToday = findViewById(R.id.btnToday);
        btnUpcoming = findViewById(R.id.btnUpcoming);
        
        recyclerView = findViewById(R.id.recyclerViewTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TaskAdapter(this, new ArrayList<>(), new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onEditClick(Task task) {
                Intent intent = new Intent(TaskListActivity.this, EditTaskActivity.class);
                intent.putExtra("ID", task.getId());
                intent.putExtra("TITLE", task.getTitle());
                intent.putExtra("DESC", task.getDescription());
                intent.putExtra("DEADLINE", task.getDeadline());
                intent.putExtra("COURSE", task.getCourse());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Task task) {
                showDeleteDialog(task);
            }

            @Override
            public void onDoneClick(Task task) {
                if (dbHelper.updateTaskStatus(task.getId(), 1)) {
                    loadTasks();
                    Toast.makeText(TaskListActivity.this, "Task Marked as Done!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        recyclerView.setAdapter(adapter);

        btnAll.setOnClickListener(v -> {
            setActiveFilter(btnAll);
            adapter.updateList(allTasks);
        });

        btnToday.setOnClickListener(v -> {
            setActiveFilter(btnToday);
            filterListByDate("today");
        });

        btnUpcoming.setOnClickListener(v -> {
            setActiveFilter(btnUpcoming);
            filterListByDate("upcoming");
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchTasks(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        allTasks.clear();
        Cursor cursor = dbHelper.getAllTasks();
        if (cursor.moveToFirst()) {
            do {
                allTasks.add(new Task(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEADLINE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COURSE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STATUS))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter.updateList(allTasks);
        setActiveFilter(btnAll);
    }

    private void searchTasks(String query) {
        List<Task> filtered = new ArrayList<>();
        for (Task task : allTasks) {
            if (task.getTitle().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(task);
            }
        }
        adapter.updateList(filtered);
    }

    private void filterListByDate(String type) {
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        List<Task> filtered = new ArrayList<>();
        
        for (Task task : allTasks) {
            if (type.equals("today") && task.getDeadline().equals(todayDate)) {
                filtered.add(task);
            } else if (type.equals("upcoming") && task.getDeadline().compareTo(todayDate) > 0) {
                filtered.add(task);
            }
        }
        adapter.updateList(filtered);
    }

    private void setActiveFilter(Button active) {
        btnAll.setBackgroundTintList(getColorStateList(R.color.white));
        btnAll.setTextColor(getColor(R.color.textSecondary));
        btnToday.setBackgroundTintList(getColorStateList(R.color.white));
        btnToday.setTextColor(getColor(R.color.textSecondary));
        btnUpcoming.setBackgroundTintList(getColorStateList(R.color.white));
        btnUpcoming.setTextColor(getColor(R.color.textSecondary));

        active.setBackgroundTintList(getColorStateList(R.color.colorPrimary));
        active.setTextColor(getColor(R.color.white));
    }

    private void showDeleteDialog(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteTask(task.getId())) {
                        loadTasks();
                        Toast.makeText(this, "Task Deleted", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
