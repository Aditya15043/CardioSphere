package com.miniproject.cardiosphere.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.miniproject.cardiosphere.MainActivity;
import com.miniproject.cardiosphere.R;
import com.miniproject.cardiosphere.model.HealthAnalysis;
import com.miniproject.cardiosphere.utils.DatabaseHelper;
import com.miniproject.cardiosphere.utils.SessionManager;

public class ProfileFragment extends Fragment {
    private EditText etAge, etWeight, etHeight, etMedical;
    private RadioGroup rgGender, rgSmoking;
    private Spinner spExerciseLevel;
    private Button btnSave;
    private DatabaseHelper db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        etAge = view.findViewById(R.id.et_age);
        etWeight = view.findViewById(R.id.et_weight);
        etHeight = view.findViewById(R.id.et_height);
        etMedical = view.findViewById(R.id.et_medical_history);
        rgGender = view.findViewById(R.id.rg_gender);
        rgSmoking = view.findViewById(R.id.rg_smoking);
        spExerciseLevel = view.findViewById(R.id.sp_exercise_level);
        btnSave = view.findViewById(R.id.btn_save_profile);

        db = new DatabaseHelper(getContext());
        session = new SessionManager(getContext());
        setupExerciseSpinner();

        String email = session.getUserEmail();
        if (email != null) {
            HealthAnalysis.UserProfile p = db.getUserProfile(email);
            if (p != null) {
                etAge.setText(String.valueOf(p.getAge()));
                etWeight.setText(String.valueOf(p.getWeight()));
                etHeight.setText(String.valueOf(p.getHeight()));
                etMedical.setText(p.getMedicalHistory());
                if ("Male".equalsIgnoreCase(p.getGender())) rgGender.check(R.id.rb_male);
                else if ("Female".equalsIgnoreCase(p.getGender())) rgGender.check(R.id.rb_female);
                else rgGender.check(R.id.rb_other);
                rgSmoking.check(p.isSmoking() ? R.id.rb_smoking_yes : R.id.rb_smoking_no);
                setExerciseSelection(p.getExerciseLevel());
            }
        }

        btnSave.setOnClickListener(v -> {
            try {
                String userEmail = session.getUserEmail();
                if (userEmail == null) {
                    Toast.makeText(getContext(), "Please log in again", Toast.LENGTH_SHORT).show();
                    return;
                }

                int age = Integer.parseInt(etAge.getText().toString().trim());
                double weight = Double.parseDouble(etWeight.getText().toString().trim());
                double height = Double.parseDouble(etHeight.getText().toString().trim());
                if (age <= 0 || weight <= 0 || height <= 0) {
                    Toast.makeText(getContext(), "Age, weight, and height must be positive", Toast.LENGTH_SHORT).show();
                    return;
                }

                String medical = etMedical.getText().toString().trim();
                int checked = rgGender.getCheckedRadioButtonId();
                String gender = "Other";
                if (checked == R.id.rb_male) gender = "Male";
                else if (checked == R.id.rb_female) gender = "Female";

                boolean smoking = rgSmoking.getCheckedRadioButtonId() == R.id.rb_smoking_yes;
                String exerciseLevel = (String) spExerciseLevel.getSelectedItem();

                HealthAnalysis.UserProfile profile = new HealthAnalysis.UserProfile(userEmail, age, weight, height, gender, smoking, exerciseLevel, medical);
                boolean ok = db.saveUserProfile(profile);
                Toast.makeText(getContext(), ok ? "Profile saved" : "Save failed", Toast.LENGTH_SHORT).show();
                ((MainActivity) requireActivity()).loadFragment(new HomeFragment());
            } catch (Exception e) {
                Toast.makeText(getContext(), "Please enter valid values", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void setupExerciseSpinner() {
        String[] levels = new String[]{"Low", "Medium", "High"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, levels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spExerciseLevel.setAdapter(adapter);
        spExerciseLevel.setSelection(1);
        rgSmoking.check(R.id.rb_smoking_no);
    }

    private void setExerciseSelection(String exerciseLevel) {
        if ("Low".equalsIgnoreCase(exerciseLevel)) spExerciseLevel.setSelection(0);
        else if ("High".equalsIgnoreCase(exerciseLevel)) spExerciseLevel.setSelection(2);
        else spExerciseLevel.setSelection(1);
    }
}
