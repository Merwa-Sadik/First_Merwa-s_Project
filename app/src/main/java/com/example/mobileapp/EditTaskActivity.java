package com.example.mobileapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;

public class EditTaskActivity extends AppCompatActivity {

    private EditText etCourse, etTitle, etDescription, etDeadline;
    private Button btnUpdateTask;
    private DatabaseHelper dbHelper;
    private int taskId;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        etCourse = findViewById(R.id.etEditCourse);
        etTitle = findViewById(R.id.etEditTitle);
        etDescription = findViewById(R.id.etEditDescription);
        etDeadline = findViewById(R.id.etEditDeadline);
        btnUpdateTask = findViewById(R.id.btnUpdateTask);

        dbHelper = new DatabaseHelper(this);
        calendar = Calendar.getInstance();

        // Get data passed from TaskListActivity
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            taskId = extras.getInt("ID");
            etTitle.setText(extras.getString("TITLE"));
            etDescription.setText(extras.getString("DESC"));
            etDeadline.setText(extras.getString("DEADLINE"));
            etCourse.setText(extras.getString("COURSE"));
        }

        // --- Date Picker Logic ---
        etDeadline.setOnClickListener(v -> showDatePicker());
        etDeadline.setFocusable(false);

        btnUpdateTask.setOnClickListener(v -> updateTask());
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            etDeadline.setText(date);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String deadline = etDeadline.getText().toString().trim();
        String course = etCourse.getText().toString().trim();

        if (title.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Title and Deadline are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.updateTask(taskId, title, description, deadline, course)) {
            Toast.makeText(this, "Task Updated Successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
        }
    }
}
