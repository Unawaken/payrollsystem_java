package com.mycompany.mavenproject3;

import javafx.beans.property.SimpleStringProperty;

public class AttendanceRecord {
    private final SimpleStringProperty day;
    private final SimpleStringProperty timeIn;
    private final SimpleStringProperty timeOut;
    private final SimpleStringProperty cutoff;

    public AttendanceRecord(String day, String timeIn, String timeOut, String cutoff) {
        this.day = new SimpleStringProperty(day);
        this.timeIn = new SimpleStringProperty(timeIn);
        this.timeOut = new SimpleStringProperty(timeOut);
        this.cutoff = new SimpleStringProperty(cutoff);
    }

    public String getDay() { return day.get(); }
    public String getTimeIn() { return timeIn.get(); }
    public String getTimeOut() { return timeOut.get(); }
    public String getCutoff() { return cutoff.get(); }
}