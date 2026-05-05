package com.example.mobileapp;

public class Task {
    private int id;
    private String title;
    private String description;
    private String deadline;
    private String course;
    private int status; // 0 = Pending, 1 = Completed

    public Task(int id, String title, String description, String deadline, String course, int status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.course = course;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDeadline() { return deadline; }
    public String getCourse() { return course; }
    public int getStatus() { return status; }
}
