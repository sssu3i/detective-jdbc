package com.detective.model;

public class Case {
    private int id;
    private int detectiveId;
    private String title;
    private String status;
    private int priority;

    public Case() {}

    public Case(int detectiveId, String title, String status, int priority) {
        this.detectiveId = detectiveId;
        this.title = title;
        this.status = status;
        this.priority = priority;
    }

    public Case(int id, int detectiveId, String title, String status, int priority) {
        this.id = id;
        this.detectiveId = detectiveId;
        this.title = title;
        this.status = status;
        this.priority = priority;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getDetectiveId() { return detectiveId; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    @Override
    public String toString() {
        return "Case{id=" + id + ", title='" + title +
                "', status='" + status + "', priority=" + priority + "}";
    }
}