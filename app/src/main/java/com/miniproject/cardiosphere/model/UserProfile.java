package com.miniproject.cardiosphere.model;

public class UserProfile {
    private String email;
    private int age;
    private double weight;
    private double height;
    private String gender;
    private boolean smoking;
    private String exerciseLevel;
    private String medicalHistory;

    public UserProfile(String email, int age, double weight, double height,
                       String gender, boolean smoking, String exerciseLevel, String medicalHistory) {
        this.email = email;
        this.age = age;
        this.weight = weight;
        this.height = height;
        this.gender = gender;
        this.smoking = smoking;
        this.exerciseLevel = exerciseLevel;
        this.medicalHistory = medicalHistory;
    }

    public String getEmail() { return email; }
    public int getAge() { return age; }
    public double getWeight() { return weight; }
    public double getHeight() { return height; }
    public String getGender() { return gender; }
    public boolean isSmoking() { return smoking; }
    public String getExerciseLevel() { return exerciseLevel; }
    public String getMedicalHistory() { return medicalHistory; }
}