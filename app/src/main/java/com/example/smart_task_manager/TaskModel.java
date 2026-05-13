package com.example.smart_task_manager;

public class TaskModel {

    private String id;
    private String text;
    private boolean isCompleted; // ✅ NEW

    public TaskModel() {}

    public TaskModel(String id, String text) {
        this.id = id;
        this.text = text;
        this.isCompleted = false; // default
    }

    public TaskModel(String id, String text, boolean isCompleted) {
        this.id = id;
        this.text = text;
        this.isCompleted = isCompleted;
    }

    public String getId() { return id; }
    public String getText() { return text; }
    public boolean isCompleted() { return isCompleted; }

    public void setId(String id) { this.id = id; }
    public void setText(String text) { this.text = text; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
}