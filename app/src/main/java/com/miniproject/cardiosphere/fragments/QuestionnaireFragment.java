package com.miniproject.cardiosphere.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.miniproject.cardiosphere.MainActivity;
import com.miniproject.cardiosphere.R;
import com.miniproject.cardiosphere.model.HealthAnalysis;
import com.miniproject.cardiosphere.model.HeartRateRecord;
import com.miniproject.cardiosphere.model.QuestionnaireResponse;
import com.miniproject.cardiosphere.utils.DatabaseHelper;
import com.miniproject.cardiosphere.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QuestionnaireFragment extends Fragment {
    private EditText q1_age, q5_height, q6_weight, q15_systolic, q17_total, q18_hdl;
    private RadioGroup q2_sex, q3_smoke, q4_diabetes, q9_family, q12_bp, q13_mi, q14_stroke;
    private RadioGroup q16_bp_med, q19_statins, q20_ckd, q21_sleep;
    private Spinner q7_exercise, q8_fruits, q10_stress;
    private CheckBox q11_none, q11_chest_exert, q11_chest_rest, q11_breath, q11_palpitations, q11_dizziness;
    private Button btnSubmit;
    private DatabaseHelper db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_questionnaire, container, false);
        db = new DatabaseHelper(requireContext());
        session = new SessionManager(requireContext());

        // find views
        q1_age = view.findViewById(R.id.q1_age);
        q2_sex = view.findViewById(R.id.q2_sex);
        q3_smoke = view.findViewById(R.id.q3_smoke);
        q4_diabetes = view.findViewById(R.id.q4_diabetes);
        q5_height = view.findViewById(R.id.q5_height);
        q6_weight = view.findViewById(R.id.q6_weight);
        q7_exercise = view.findViewById(R.id.q7_exercise);
        q8_fruits = view.findViewById(R.id.q8_fruits);
        q9_family = view.findViewById(R.id.q9_family);
        q10_stress = view.findViewById(R.id.q10_stress);
        q11_none = view.findViewById(R.id.q11_none);
        q11_chest_exert = view.findViewById(R.id.q11_chest_exert);
        q11_chest_rest = view.findViewById(R.id.q11_chest_rest);
        q11_breath = view.findViewById(R.id.q11_breath);
        q11_palpitations = view.findViewById(R.id.q11_palpitations);
        q11_dizziness = view.findViewById(R.id.q11_dizziness);
        q12_bp = view.findViewById(R.id.q12_bp);
        q13_mi = view.findViewById(R.id.q13_mi);
        q14_stroke = view.findViewById(R.id.q14_stroke);

        q15_systolic = view.findViewById(R.id.q15_systolic);
        q16_bp_med = view.findViewById(R.id.q16_bp_med);
        q17_total = view.findViewById(R.id.q17_total_chol);
        q18_hdl = view.findViewById(R.id.q18_hdl);
        q19_statins = view.findViewById(R.id.q19_statins);
        q20_ckd = view.findViewById(R.id.q20_ckd);
        q21_sleep = view.findViewById(R.id.q21_sleep);

        btnSubmit = view.findViewById(R.id.btn_submit_q);

        // setup spinners
        setupSpinners();

        // symptoms "None" behavior: if None checked, disable others; if others checked, uncheck None
        q11_none.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                q11_chest_exert.setChecked(false);
                q11_chest_rest.setChecked(false);
                q11_breath.setChecked(false);
                q11_palpitations.setChecked(false);
                q11_dizziness.setChecked(false);
            }
        });
        CompoundButton.OnCheckedChangeListener anySymptomChecked = (b, checked) -> {
            if (checked) q11_none.setChecked(false);
        };
        q11_chest_exert.setOnCheckedChangeListener(anySymptomChecked);
        q11_chest_rest.setOnCheckedChangeListener(anySymptomChecked);
        q11_breath.setOnCheckedChangeListener(anySymptomChecked);
        q11_palpitations.setOnCheckedChangeListener(anySymptomChecked);
        q11_dizziness.setOnCheckedChangeListener(anySymptomChecked);

        btnSubmit.setOnClickListener(v -> onSubmit());

        return view;
    }

    private void setupSpinners() {
        // q7 exercise options
        String[] exerciseOpts = new String[] {"0 days", "1–2 days", "3–4 days", "5–7 days"};
        ArrayAdapter<String> ad1 = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, exerciseOpts);
        ad1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        q7_exercise.setAdapter(ad1);

        // q8 fruits
        String[] fruitsOpts = new String[] {"0", "1–2", "3–4", "5+"};
        ArrayAdapter<String> ad2 = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, fruitsOpts);
        ad2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        q8_fruits.setAdapter(ad2);

        // q10 stress
        String[] stressOpts = new String[] {"Never", "Sometimes", "Often"};
        ArrayAdapter<String> ad3 = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, stressOpts);
        ad3.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        q10_stress.setAdapter(ad3);
    }

    private void onSubmit() {
        // validate required fields (1,2,3,4,5,6,7,8,9,10,11 (can be none),12,13,14)
        if (TextUtils.isEmpty(q1_age.getText())) { toast("Please enter age"); return; }
        if (q2_sex.getCheckedRadioButtonId() == -1) { toast("Select sex"); return; }
        if (q3_smoke.getCheckedRadioButtonId() == -1) { toast("Select smoking status"); return; }
        if (q4_diabetes.getCheckedRadioButtonId() == -1) { toast("Select diabetes status"); return; }
        if (TextUtils.isEmpty(q5_height.getText())) { toast("Enter height"); return; }
        if (TextUtils.isEmpty(q6_weight.getText())) { toast("Enter weight"); return; }
        if (q7_exercise.getSelectedItem() == null) { toast("Select exercise frequency"); return; }
        if (q8_fruits.getSelectedItem() == null) { toast("Select fruit/veg servings"); return; }
        if (q9_family.getCheckedRadioButtonId() == -1) { toast("Select family history"); return; }
        if (q10_stress.getSelectedItem() == null) { toast("Select stress frequency"); return; }
        // symptoms: at least one (none allowed)
        if (!q11_none.isChecked() && !q11_chest_exert.isChecked() && !q11_chest_rest.isChecked()
                && !q11_breath.isChecked() && !q11_palpitations.isChecked() && !q11_dizziness.isChecked()) {
            toast("Select symptom response (choose None if none)");
            return;
        }
        if (q12_bp.getCheckedRadioButtonId() == -1) { toast("Select blood pressure history"); return; }
        if (q13_mi.getCheckedRadioButtonId() == -1) { toast("Select heart attack history"); return; }
        if (q14_stroke.getCheckedRadioButtonId() == -1) { toast("Select stroke history"); return; }

        // parse values
        QuestionnaireResponse r = new QuestionnaireResponse();
        r.age = parseIntOr(-1, q1_age.getText().toString().trim());
        r.sex = radioTextFor(q2_sex);
        r.currentSmoker = "Yes".equals(radioTextFor(q3_smoke));
        r.diabetes = "Yes".equals(radioTextFor(q4_diabetes));
        r.heightCm = parseDoubleOr(-1, q5_height.getText().toString().trim());
        r.weightKg = parseDoubleOr(-1, q6_weight.getText().toString().trim());
        r.exerciseFreq = (String) q7_exercise.getSelectedItem();
        r.fruitsServings = (String) q8_fruits.getSelectedItem();
        r.familyHistoryEarly = radioTextFor(q9_family);
        r.stressFreq = (String) q10_stress.getSelectedItem();

        List<String> symptoms = new ArrayList<>();
        if (q11_none.isChecked()) symptoms.add("None");
        if (q11_chest_exert.isChecked()) symptoms.add("Chest pain on exertion");
        if (q11_chest_rest.isChecked()) symptoms.add("Chest pain at rest");
        if (q11_breath.isChecked()) symptoms.add("Shortness of breath");
        if (q11_palpitations.isChecked()) symptoms.add("Palpitations");
        if (q11_dizziness.isChecked()) symptoms.add("Dizziness or fainting");
        r.symptoms = symptoms;

        r.hypertension = "Yes".equals(radioTextFor(q12_bp));
        r.heartAttack = "Yes".equals(radioTextFor(q13_mi));
        r.stroke = "Yes".equals(radioTextFor(q14_stroke));

        // optional
        r.systolic = parseIntOr(-1, q15_systolic.getText().toString().trim());
        r.bpMedication = radioTextFor(q16_bp_med);
        r.totalCholesterol = parseIntOr(-1, q17_total.getText().toString().trim());
        r.hdl = parseIntOr(-1, q18_hdl.getText().toString().trim());
        r.cholMedication = radioTextFor(q19_statins);
        r.chronicKidneyDisease = radioTextFor(q20_ckd);
        r.sleepApnea = radioTextFor(q21_sleep);

        String email = session.getUserEmail();
        if (email == null) {
            toast("Please log in again");
            return;
        }

        String medicalHistory = buildMedicalHistory(r);
        HealthAnalysis.UserProfile profile = new HealthAnalysis.UserProfile(
                email,
                r.age,
                r.weightKg,
                r.heightCm,
                r.sex,
                r.currentSmoker,
                exerciseLevelFor(r.exerciseFreq),
                medicalHistory
        );

        boolean profileSaved = db.saveUserProfile(profile);
        boolean heartSaved = true;
        if (r.systolic > 0) {
            String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            heartSaved = db.saveHeartRate(new HeartRateRecord(email, -1, r.systolic, -1, ts));
        }

        if (profileSaved && heartSaved) {
            toast("Responses saved");
            ((MainActivity) requireActivity()).loadFragmentWithBackStack(new AnalysisFragment());
        } else {
            toast("Could not save responses");
        }
    }

    // ---- small helpers ----
    private String radioTextFor(RadioGroup rg) {
        int id = rg.getCheckedRadioButtonId();
        if (id == -1) return null;
        RadioButton rb = rg.findViewById(id);
        if (rb == null) return null;
        return rb.getText().toString();
    }

    private int parseIntOr(int def, String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    private double parseDoubleOr(double def, String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }

    private void toast(String msg) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }

    private String exerciseLevelFor(String exerciseFreq) {
        if ("0 days".equals(exerciseFreq) || "1-2 days".equals(exerciseFreq) || "1–2 days".equals(exerciseFreq)) {
            return "Low";
        }
        if ("5-7 days".equals(exerciseFreq) || "5–7 days".equals(exerciseFreq)) {
            return "High";
        }
        return "Medium";
    }

    private String buildMedicalHistory(QuestionnaireResponse r) {
        List<String> notes = new ArrayList<>();
        if (r.diabetes) notes.add("Diabetes/high blood sugar");
        if (r.hypertension) notes.add("Hypertension");
        if (r.heartAttack) notes.add("Previous heart attack");
        if (r.stroke) notes.add("Previous stroke");
        if ("Yes".equals(r.familyHistoryEarly)) notes.add("Family history of early heart disease");
        if ("Often".equals(r.stressFreq)) notes.add("Frequent high stress");
        if (r.totalCholesterol > 0) notes.add("Total cholesterol: " + r.totalCholesterol);
        if (r.hdl > 0) notes.add("HDL: " + r.hdl);
        if ("Yes".equals(r.bpMedication)) notes.add("Taking blood pressure medication");
        if ("Yes".equals(r.cholMedication)) notes.add("Taking cholesterol medication");
        if ("Yes".equals(r.chronicKidneyDisease)) notes.add("Chronic kidney disease");
        if ("Yes".equals(r.sleepApnea)) notes.add("Sleep apnea/snoring");
        if (r.symptoms != null && !r.symptoms.isEmpty() && !r.symptoms.contains("None")) {
            notes.add("Symptoms: " + TextUtils.join(", ", r.symptoms));
        }
        return TextUtils.join("; ", notes);
    }
}
