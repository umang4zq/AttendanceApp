package com.example.attendanceapp;

public class DateModel {
    private final int day;
    private String headerName; // For "Sun", "Mon", etc.
    private String attendanceStatus;

    public DateModel(int day) {
        this.day = day;
        this.attendanceStatus = "None";
    }

    public DateModel(String headerName) { // For weekday header
        this.day = -1;
        this.headerName = headerName;
        this.attendanceStatus = "Header";
    }

    public boolean isHeader() {
        return day == -1;
    }

    public int getDay() { return day; }
    public String getHeaderName() { return headerName; }
    public String getAttendanceStatus() { return attendanceStatus; }
    public void setAttendanceStatus(String status) { this.attendanceStatus = status; }
}
