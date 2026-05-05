package com.example.mobileapp;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etCourse, etTitle, etDescription, etDeadline;
    private Button btnSubmitTask;
    private DatabaseHelper dbHelper;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        etCourse = findViewById(R.id.etCourse);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDeadline = findViewById(R.id.etDeadline);
        btnSubmitTask = findViewById(R.id.btnSubmitTask);

        dbHelper = new DatabaseHelper(this);
        calendar = Calendar.getInstance();

        // --- Date Picker Logic ---
        etDeadline.setOnClickListener(v -> showDatePicker());
        etDeadline.setFocusable(false); // Prevent keyboard from opening

        btnSubmitTask.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            
            // Format for database: YYYY-MM-DD
            String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            etDeadline.setText(date);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTask() {
        String course = etCourse.getText().toString().trim();
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String deadline = etDeadline.getText().toString().trim();

        if (title.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Title and Deadline are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.insertTask(title, desc, deadline, course)) {
            scheduleNotification(title);
            Toast.makeText(this, "Task Saved & Reminder Set!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void scheduleNotification(String title) {
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("title", title);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, (int) System.currentTimeMillis(), intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        
        // Schedule for 8:00 AM on the deadline day
        calendar.set(Calendar.HOUR_OF_DAY, 8);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }
}
