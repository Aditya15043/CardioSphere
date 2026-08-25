 package com.miniproject.cardiosphere.utils;

import android.content.Context;

import com.miniproject.cardiosphere.model.HeartRateRecord;
import com.miniproject.cardiosphere.model.HealthAnalysis;
import com.miniproject.cardiosphere.model.EatingHabitsRecord;

import java.util.ArrayList;
import java.util.List;

public class AIHealthPredictor {

    public HealthAnalysis analyzeHeartHealth(Context context, String email) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);

        HealthAnalysis.UserProfile profile = dbHelper.getUserProfile(email);
        List<HeartRateRecord> heartRates = dbHelper.getHeartRateHistory(email, 10);
        List<EatingHabitsRecord> meals = dbHelper.getEatingHabitsHistory(email, 10);

        double riskScore = calculateRiskScore(profile, heartRates, meals);
        String riskLevel = getRiskLevel(riskScore);
        List<String> riskFactors = identifyRiskFactors(profile, heartRates, meals);
        List<String> recommendations = generateRecommendations(profile, heartRates, meals, riskFactors);

        return new HealthAnalysis(riskLevel, riskScore, riskFactors, recommendations);
    }

    private double calculateRiskScore(HealthAnalysis.UserProfile profile, List<HeartRateRecord> heartRates,
                                      List<EatingHabitsRecord> meals) {
        double score = 0.0;   

        if (profile != null) {
            if (profile.getAge() > 65) score += 20;
            else if (profile.getAge() > 50) score += 15;
            else if (profile.getAge() > 40) score += 10;
            else score += 5;

            double bmi = profile.getWeight() / Math.pow(profile.getHeight() / 100, 2);
            if (bmi > 30) score += 15;
            else if (bmi > 25) score += 10;
            else if (bmi < 18.5) score += 8;

            if (profile.isSmoking()) score += 15;

            if (profile.getExerciseLevel().equals("Low")) score += 10;
            else if (profile.getExerciseLevel().equals("Medium")) score += 5;
        }

        if (heartRates != null && !heartRates.isEmpty()) {
            double avgHeartRate = 0;
            double avgSystolic = 0;
            double avgDiastolic = 0;
            int heartRateCount = 0;
            int systolicCount = 0;
            int diastolicCount = 0;

            for (HeartRateRecord record : heartRates) {
                if (record.getHeartRate() > 0) {
                    avgHeartRate += record.getHeartRate();
                    heartRateCount++;
                }
                if (record.getSystolic() > 0) {
                    avgSystolic += record.getSystolic();
                    systolicCount++;
                }
                if (record.getDiastolic() > 0) {
                    avgDiastolic += record.getDiastolic();
                    diastolicCount++;
                }
            }

            if (heartRateCount > 0) avgHeartRate /= heartRateCount;
            if (systolicCount > 0) avgSystolic /= systolicCount;
            if (diastolicCount > 0) avgDiastolic /= diastolicCount;

            if (heartRateCount > 0 && (avgHeartRate > 100 || avgHeartRate < 60)) score += 10;
            if ((systolicCount > 0 && avgSystolic > 140) || (diastolicCount > 0 && avgDiastolic > 90)) score += 10;
        }

        if (meals != null && !meals.isEmpty()) {
            int unhealthyCount = 0;
            int healthyCount = 0;

            for (EatingHabitsRecord meal : meals) {
                if (meal.hasFriedFood()) unhealthyCount++;
                if (meal.hasProcessedFood()) unhealthyCount++;
                if (meal.hasHighSugar()) unhealthyCount++;
                if (meal.hasFruits()) healthyCount++;
                if (meal.hasVegetables()) healthyCount++;
            }

            double unhealthyRatio = (double) unhealthyCount / meals.size();
            double healthyRatio = (double) healthyCount / meals.size();

            if (unhealthyRatio > 0.5) score += 15;
            else if (unhealthyRatio > 0.3) score += 10;

            if (healthyRatio < 0.3) score += 5;
        }

        return Math.min(100, score);
    }

    private String getRiskLevel(double score) {
        if (score < 30) return "Low";
        else if (score < 60) return "Moderate";
        else return "High";
    }

    private List<String> identifyRiskFactors(HealthAnalysis.UserProfile profile, List<HeartRateRecord> heartRates,
                                             List<EatingHabitsRecord> meals) {
        List<String> factors = new ArrayList<>();

        if (profile != null) {
            if (profile.getAge() > 50) factors.add("Age over 50 years");

            double bmi = profile.getWeight() / Math.pow(profile.getHeight() / 100, 2);
            if (bmi > 25) factors.add("Overweight or obese (BMI: " + String.format("%.1f", bmi) + ")");

            if (profile.isSmoking()) factors.add("Smoking habit");
            if (profile.getExerciseLevel().equals("Low")) factors.add("Sedentary lifestyle");
        }

        if (heartRates != null && !heartRates.isEmpty()) {
            double avgSystolic = 0;
            double avgDiastolic = 0;
            int systolicCount = 0;
            int diastolicCount = 0;
            for (HeartRateRecord record : heartRates) {
                if (record.getSystolic() > 0) {
                    avgSystolic += record.getSystolic();
                    systolicCount++;
                }
                if (record.getDiastolic() > 0) {
                    avgDiastolic += record.getDiastolic();
                    diastolicCount++;
                }
            }
            if (systolicCount > 0) avgSystolic /= systolicCount;
            if (diastolicCount > 0) avgDiastolic /= diastolicCount;

            if ((systolicCount > 0 && avgSystolic > 140) || (diastolicCount > 0 && avgDiastolic > 90)) {
                factors.add("High blood pressure");
            }
        }

        if (meals != null && !meals.isEmpty()) {
            int unhealthyMeals = 0;
            for (EatingHabitsRecord meal : meals) {
                if (meal.hasFriedFood() || meal.hasProcessedFood() || meal.hasHighSugar()) {
                    unhealthyMeals++;
                }
            }

            if ((double) unhealthyMeals / meals.size() > 0.4) {
                factors.add("Poor dietary habits");
            }
        }

        if (factors.isEmpty()) {
            factors.add("No major risk factors identified");
        }

        return factors;
    }

    private List<String> generateRecommendations(HealthAnalysis.UserProfile profile, List<HeartRateRecord> heartRates,
                                                 List<EatingHabitsRecord> meals, List<String> riskFactors) {
        List<String> recommendations = new ArrayList<>();

        if (profile != null) {
            if (profile.isSmoking()) {
                recommendations.add("Quit smoking immediately. Consider nicotine replacement therapy or counseling.");
            }

            double bmi = profile.getWeight() / Math.pow(profile.getHeight() / 100, 2);
            if (bmi > 25) {
                recommendations.add("Aim for gradual weight loss through balanced diet and regular exercise.");
            }

            if (profile.getExerciseLevel().equals("Low")) {
                recommendations.add("Start with 30 minutes of moderate exercise 5 days a week. Walking, swimming, or cycling are great options.");
            }
        }

        if (heartRates != null && !heartRates.isEmpty()) {
            double avgSystolic = 0;
            int systolicCount = 0;
            for (HeartRateRecord record : heartRates) {
                if (record.getSystolic() > 0) {
                    avgSystolic += record.getSystolic();
                    systolicCount++;
                }
            }
            if (systolicCount > 0) avgSystolic /= systolicCount;

            if (systolicCount > 0 && avgSystolic > 140) {
                recommendations.add("Monitor blood pressure regularly. Consider consulting a cardiologist for hypertension management.");
            }
        }

        recommendations.add("Eat a heart-healthy diet: Include more fruits, vegetables, whole grains, and lean proteins.");
        recommendations.add("Limit sodium intake to less than 2,300mg per day.");
        recommendations.add("Reduce stress through meditation, yoga, or deep breathing exercises.");
        recommendations.add("Get 7-8 hours of quality sleep each night.");
        recommendations.add("Schedule regular check-ups with your healthcare provider.");

        return recommendations;
    }
}
