package com.miniproject.cardiosphere.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.miniproject.cardiosphere.model.HeartRateRecord;
import com.miniproject.cardiosphere.model.EatingHabitsRecord;
import com.miniproject.cardiosphere.model.HealthAnalysis;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "CardioSphere.db";
    private static final int DATABASE_VERSION = 2;
    private static final String PASSWORD_HASH_PREFIX = "sha256:";

    // Tables
    private static final String TABLE_USERS = "users";
    private static final String TABLE_PROFILES = "profiles";
    private static final String TABLE_HEART_RATE = "heart_rate";
    private static final String TABLE_EATING_HABITS = "eating_habits";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL)");

        // Profiles table
        db.execSQL("CREATE TABLE " + TABLE_PROFILES + " (" +
                "email TEXT PRIMARY KEY," +
                "age INTEGER," +
                "weight REAL," +
                "height REAL," +
                "gender TEXT," +
                "smoking INTEGER," +
                "exercise_level TEXT," +
                "medical_history TEXT)");

        // Heart rate table
        db.execSQL("CREATE TABLE " + TABLE_HEART_RATE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "email TEXT," +
                "heart_rate INTEGER," +
                "systolic INTEGER," +
                "diastolic INTEGER," +
                "timestamp TEXT)");

        // Eating habits table
        db.execSQL("CREATE TABLE " + TABLE_EATING_HABITS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "email TEXT," +
                "meal_description TEXT," +
                "calories INTEGER," +
                "has_fruits INTEGER," +
                "has_vegetables INTEGER," +
                "has_whole_grains INTEGER," +
                "has_fried_food INTEGER," +
                "has_processed_food INTEGER," +
                "has_high_sugar INTEGER," +
                "timestamp TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            return;
        }
    }

    public boolean addUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", hashPassword(password));

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT password FROM " + TABLE_USERS +
                " WHERE email=?", new String[]{email});
        boolean exists = false;
        if (cursor.moveToFirst()) {
            String storedPassword = cursor.getString(0);
            String hashedPassword = hashPassword(password);
            exists = hashedPassword.equals(storedPassword);

            if (!exists && password.equals(storedPassword)) {
                exists = true;
                ContentValues values = new ContentValues();
                values.put("password", hashedPassword);
                db.update(TABLE_USERS, values, "email=?", new String[]{email});
            }
        }
        cursor.close();
        return exists;
    }

    public boolean saveUserProfile(HealthAnalysis.UserProfile profile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", profile.getEmail());
        values.put("age", profile.getAge());
        values.put("weight", profile.getWeight());
        values.put("height", profile.getHeight());
        values.put("gender", profile.getGender());
        values.put("smoking", profile.isSmoking() ? 1 : 0);
        values.put("exercise_level", profile.getExerciseLevel());
        values.put("medical_history", profile.getMedicalHistory());

        long result = db.insertWithOnConflict(TABLE_PROFILES, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
        return result != -1;
    }

    public HealthAnalysis.UserProfile getUserProfile(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PROFILES + " WHERE email=?",
                new String[]{email});

        HealthAnalysis.UserProfile profile = null;
        if (cursor.moveToFirst()) {
            int emailIndex = cursor.getColumnIndex("email");
            int ageIndex = cursor.getColumnIndex("age");
            int weightIndex = cursor.getColumnIndex("weight");
            int heightIndex = cursor.getColumnIndex("height");
            int genderIndex = cursor.getColumnIndex("gender");
            int smokingIndex = cursor.getColumnIndex("smoking");
            int exerciseIndex = cursor.getColumnIndex("exercise_level");
            int medicalIndex = cursor.getColumnIndex("medical_history");

            profile = new HealthAnalysis.UserProfile(
                    cursor.getString(emailIndex),
                    cursor.getInt(ageIndex),
                    cursor.getDouble(weightIndex),
                    cursor.getDouble(heightIndex),
                    cursor.getString(genderIndex),
                    cursor.getInt(smokingIndex) == 1,
                    cursor.getString(exerciseIndex),
                    cursor.getString(medicalIndex)
            );
        }
        cursor.close();
        return profile;
    }

    public boolean saveHeartRate(HeartRateRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", record.getEmail());
        values.put("heart_rate", record.getHeartRate());
        values.put("systolic", record.getSystolic());
        values.put("diastolic", record.getDiastolic());
        values.put("timestamp", record.getTimestamp());

        long result = db.insert(TABLE_HEART_RATE, null, values);
        return result != -1;
    }

    public List<HeartRateRecord> getHeartRateHistory(String email, int limit) {
        List<HeartRateRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HEART_RATE +
                        " WHERE email=? ORDER BY id DESC LIMIT ?",
                new String[]{email, String.valueOf(limit)});

        while (cursor.moveToNext()) {
            int emailIndex = cursor.getColumnIndex("email");
            int hrIndex = cursor.getColumnIndex("heart_rate");
            int sysIndex = cursor.getColumnIndex("systolic");
            int diaIndex = cursor.getColumnIndex("diastolic");
            int timeIndex = cursor.getColumnIndex("timestamp");

            records.add(new HeartRateRecord(
                    cursor.getString(emailIndex),
                    cursor.getInt(hrIndex),
                    cursor.getInt(sysIndex),
                    cursor.getInt(diaIndex),
                    cursor.getString(timeIndex)
            ));
        }
        cursor.close();
        return records;
    }

    public boolean saveEatingHabits(EatingHabitsRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", record.getEmail());
        values.put("meal_description", record.getMealDescription());
        values.put("calories", record.getCalories());
        values.put("has_fruits", record.hasFruits() ? 1 : 0);
        values.put("has_vegetables", record.hasVegetables() ? 1 : 0);
        values.put("has_whole_grains", record.hasWholeGrains() ? 1 : 0);
        values.put("has_fried_food", record.hasFriedFood() ? 1 : 0);
        values.put("has_processed_food", record.hasProcessedFood() ? 1 : 0);
        values.put("has_high_sugar", record.hasHighSugar() ? 1 : 0);
        values.put("timestamp", record.getTimestamp());

        long result = db.insert(TABLE_EATING_HABITS, null, values);
        return result != -1;
    }

    public List<EatingHabitsRecord> getEatingHabitsHistory(String email, int limit) {
        List<EatingHabitsRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EATING_HABITS +
                        " WHERE email=? ORDER BY id DESC LIMIT ?",
                new String[]{email, String.valueOf(limit)});

        while (cursor.moveToNext()) {
            int emailIndex = cursor.getColumnIndex("email");
            int mealIndex = cursor.getColumnIndex("meal_description");
            int calIndex = cursor.getColumnIndex("calories");
            int fruitIndex = cursor.getColumnIndex("has_fruits");
            int vegIndex = cursor.getColumnIndex("has_vegetables");
            int grainIndex = cursor.getColumnIndex("has_whole_grains");
            int friedIndex = cursor.getColumnIndex("has_fried_food");
            int processedIndex = cursor.getColumnIndex("has_processed_food");
            int sugarIndex = cursor.getColumnIndex("has_high_sugar");
            int timeIndex = cursor.getColumnIndex("timestamp");

            records.add(new EatingHabitsRecord(
                    cursor.getString(emailIndex),
                    cursor.getString(mealIndex),
                    cursor.getInt(calIndex),
                    cursor.getInt(fruitIndex) == 1,
                    cursor.getInt(vegIndex) == 1,
                    cursor.getInt(grainIndex) == 1,
                    cursor.getInt(friedIndex) == 1,
                    cursor.getInt(processedIndex) == 1,
                    cursor.getInt(sugarIndex) == 1,
                    cursor.getString(timeIndex)
            ));
        }
        cursor.close();
        return records;
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(PASSWORD_HASH_PREFIX);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }
}
