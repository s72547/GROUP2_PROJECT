package com.example.studentrevisiontracker;

public class StudySession {
    private int id, subjectId;
    private String date, notes, status;
    private double duration;

    public StudySession(int id, int subjectId, String date, double duration, String notes, String status) {
        this.id = id;
        this.subjectId = subjectId;
        this.date = date;
        this.duration = duration;
        this.notes = notes;
        this.status = status;
    }

    public int getId() { return id; }
    public String getDate() { return date; }
    public double getDuration() { return duration; }
    public String getNotes() { return notes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}