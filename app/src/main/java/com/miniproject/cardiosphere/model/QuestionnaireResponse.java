package com.miniproject.cardiosphere.model;

import java.io.Serializable;
import java.util.List;

public class QuestionnaireResponse implements Serializable {
    // required questions
    public int age;
    public String sex;
    public boolean currentSmoker;
    public boolean diabetes;
    public double heightCm;
    public double weightKg;
    public String exerciseFreq;
    public String fruitsServings;
    public String familyHistoryEarly;
    public String stressFreq;
    public List<String> symptoms;
    public boolean hypertension;
    public boolean heartAttack;
    public boolean stroke;

    // optional
    public int systolic;
    public String bpMedication;
    public int totalCholesterol;
    public int hdl;
    public String cholMedication;
    public String chronicKidneyDisease;
    public String sleepApnea;

    // convenience
    public double bmi() {
        if (heightCm > 0) return weightKg / Math.pow(heightCm / 100.0, 2);
        return -1;
    }
}
