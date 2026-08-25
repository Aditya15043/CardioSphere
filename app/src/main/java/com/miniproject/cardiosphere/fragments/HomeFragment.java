package com.miniproject.cardiosphere.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.miniproject.cardiosphere.MainActivity;
import com.miniproject.cardiosphere.R;
import com.miniproject.cardiosphere.utils.SessionManager;

public class HomeFragment extends Fragment {
    private TextView tvWelcome;
    private CardView cvHeartRate, cvEatingHabits, cvProfile, cvAnalysis;
    private BottomNavigationView bottomNav;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        sessionManager = new SessionManager(getContext());

        tvWelcome = view.findViewById(R.id.tv_welcome);
        cvEatingHabits = view.findViewById(R.id.cv_eating_habits);
        cvProfile = view.findViewById(R.id.cv_profile);
        cvAnalysis = view.findViewById(R.id.cv_analysis);


        tvWelcome.setText("Welcome to CardioSphere!");

        setupClickListeners();

        return view;
    }

    private void setupClickListeners() {

        cvEatingHabits.setOnClickListener(v ->
                ((MainActivity) requireActivity()).showQuestionnaire()
        );

        cvProfile.setOnClickListener(v ->
                ((MainActivity) requireActivity()).loadFragmentWithBackStack(new ProfileFragment())
        );

        cvAnalysis.setOnClickListener(v ->
                ((MainActivity) requireActivity()).loadFragmentWithBackStack(new EatingHabitsFragment())
        );
    }
}
