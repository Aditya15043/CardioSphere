package com.miniproject.cardiosphere.model;

public class EatingHabitsRecord {
    private String email;
    private String mealDescription;
    private int calories;
    private boolean hasFruits;
    private boolean hasVegetables;
    private boolean hasWholeGrains;
    private boolean hasFriedFood;
    private boolean hasProcessedFood;
    private boolean hasHighSugar;
    private String timestamp;

    public EatingHabitsRecord(String email, String mealDescription, int calories,
                             boolean hasFruits, boolean hasVegetables, boolean hasWholeGrains,
                             boolean hasFriedFood, boolean hasProcessedFood, boolean hasHighSugar,
                             String timestamp) {
        this.email = email;
        this.mealDescription = mealDescription;
        this.calories = calories;
        this.hasFruits = hasFruits;
        this.hasVegetables = hasVegetables;
        this.hasWholeGrains = hasWholeGrains;
        this.hasFriedFood = hasFriedFood;
        this.hasProcessedFood = hasProcessedFood;
        this.hasHighSugar = hasHighSugar;
        this.timestamp = timestamp;
    }

    public String getEmail() { return email; }
    public String getMealDescription() { return mealDescription; }
    public int getCalories() { return calories; }
    public boolean hasFruits() { return hasFruits; }
    public boolean hasVegetables() { return hasVegetables; }
    public boolean hasWholeGrains() { return hasWholeGrains; }
    public boolean hasFriedFood() { return hasFriedFood; }
    public boolean hasProcessedFood() { return hasProcessedFood; }
    public boolean hasHighSugar() { return hasHighSugar; }
    public String getTimestamp() { return timestamp; }
}

