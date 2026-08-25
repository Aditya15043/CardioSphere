package com.miniproject.cardiosphere.model;



import java.util.List;

public class HealthAnalysis {
    private String riskLevel;
    private double riskPercentage;
    private List<String> riskFactors;
    private List<String> recommendations;

    public HealthAnalysis(String riskLevel, double riskPercentage,
                          List<String> riskFactors, List<String> recommendations) {
        this.riskLevel = riskLevel;
        this.riskPercentage = riskPercentage;
        this.riskFactors = riskFactors;
        this.recommendations = recommendations;
    }

    public String getRiskLevel() { return riskLevel; }
    public double getRiskPercentage() { return riskPercentage; }
    public List<String> getRiskFactors() { return riskFactors; }
    public List<String> getRecommendations() { return recommendations; }

    // UserProfile.java
    public static class UserProfile {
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
}