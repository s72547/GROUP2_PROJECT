package com.example.studentrevisiontracker;

public class Subject {
    public int id;
    public String name;
    public int targetHours;
    public String status;

    public Subject(int id, String name, int targetHours, String status) {
        this.id = id;
        this.name = name;
        this.targetHours = targetHours;
        this.status = status;
    }
}