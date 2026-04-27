package com.example.attendanceapp;

public class PdfStudentRow {

    public String rollNo;
    public String name;
    public long present;
    public long absent;
    public long percentage;

    public PdfStudentRow(String rollNo, String name, long present, long absent, long percentage) {
        this.rollNo = rollNo == null ? "" : rollNo;
        this.name = name == null ? "" : name;
        this.present = present;
        this.absent = absent;
        this.percentage = percentage;
    }

    @Override
    public String toString() {
        return "PdfStudentRow{" +
                "rollNo='" + rollNo + '\'' +
                ", name='" + name + '\'' +
                ", present=" + present +
                ", absent=" + absent +
                ", percentage=" + percentage +
                '}';
    }
}
