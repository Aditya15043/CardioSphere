package com.miniproject.cardiosphere.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.miniproject.cardiosphere.R;
import com.miniproject.cardiosphere.model.EatingHabitsRecord;
import com.miniproject.cardiosphere.utils.DatabaseHelper;
import com.miniproject.cardiosphere.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EatingHabitsFragment extends Fragment {
    private EditText etMealDesc, etCalories;
    private CheckBox cbFruits, cbVeg, cbWhole, cbFried, cbProcessed, cbSugar;
    private Button btnSave;
    private DatabaseHelper db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_eating_habits, container, false);

        etMealDesc = view.findViewById(R.id.et_meal_desc);
        etCalories = view.findViewById(R.id.et_calories);
        cbFruits = view.findViewById(R.id.cb_fruits);
        cbVeg = view.findViewById(R.id.cb_veg);
        cbWhole = view.findViewById(R.id.cb_whole);
        cbFried = view.findViewById(R.id.cb_fried);
        cbProcessed = view.findViewById(R.id.cb_processed);
        cbSugar = view.findViewById(R.id.cb_sugar);
        btnSave = view.findViewById(R.id.btn_save_meal);

        db = new DatabaseHelper(getContext());
        session = new SessionManager(getContext());

        btnSave.setOnClickListener(v -> {
            try {
                String email = session.getUserEmail();
                if (email == null) {
                    Toast.makeText(getContext(), "Please log in again", Toast.LENGTH_SHORT).show();
                    return;
                }

                String desc = etMealDesc.getText().toString().trim();
                if (desc.isEmpty()) {
                    Toast.makeText(getContext(), "Enter meal description", Toast.LENGTH_SHORT).show();
                    return;
                }

                int calories = Integer.parseInt(etCalories.getText().toString().trim());
                if (calories < 0) {
                    Toast.makeText(getContext(), "Calories cannot be negative", Toast.LENGTH_SHORT).show();
                    return;
                }

                String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                EatingHabitsRecord record = new EatingHabitsRecord(
                        email,
                        desc,
                        calories,
                        cbFruits.isChecked(),
                        cbVeg.isChecked(),
                        cbWhole.isChecked(),
                        cbFried.isChecked(),
                        cbProcessed.isChecked(),
                        cbSugar.isChecked(),
                        ts
                );

                boolean saved = db.saveEatingHabits(record);
                Toast.makeText(getContext(), saved ? "Meal saved" : "Save failed", Toast.LENGTH_SHORT).show();
                if (saved) {
                    etMealDesc.setText("");
                    etCalories.setText("");
                    cbFruits.setChecked(false);
                    cbVeg.setChecked(false);
                    cbWhole.setChecked(false);
                    cbFried.setChecked(false);
                    cbProcessed.setChecked(false);
                    cbSugar.setChecked(false);
                }
            } catch (Exception e) {
                Toast.makeText(getContext(), "Enter calories as number", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}
