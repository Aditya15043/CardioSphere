package com.miniproject.cardiosphere.model;

public class HeartRateRecord {
    private String email;
    private int heartRate;
    private int systolic;
    private int diastolic;
    private String timestamp;

    public HeartRateRecord(String email, int heartRate, int systolic, int diastolic, String timestamp) {
        this.email = email;
        this.heartRate = heartRate;
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.timestamp = timestamp;
    }

    public String getEmail() { return email; }
    public int getHeartRate() { return heartRate; }
    public int getSystolic() { return systolic; }
    public int getDiastolic() { return diastolic; }
    public String getTimestamp() { return timestamp; }
}