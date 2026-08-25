package com.miniproject.cardiosphere.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.miniproject.cardiosphere.R;
import com.miniproject.cardiosphere.model.HealthAnalysis;
import com.miniproject.cardiosphere.utils.AIHealthPredictor;
import com.miniproject.cardiosphere.utils.SessionManager;

public class AnalysisFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analysis, container, false);

        TextView tvRiskLevel = view.findViewById(R.id.tv_risk_level);
        TextView tvRiskScore = view.findViewById(R.id.tv_risk_score);
        TextView tvRiskFactors = view.findViewById(R.id.tv_risk_factors);
        TextView tvRecommendations = view.findViewById(R.id.tv_recommendations);

        SessionManager session = new SessionManager(requireContext());
        String email = session.getUserEmail();
        if (email == null) {
            Toast.makeText(getContext(), "Please log in again", Toast.LENGTH_SHORT).show();
            return view;
        }

        HealthAnalysis analysis = new AIHealthPredictor().analyzeHeartHealth(requireContext(), email);
        tvRiskLevel.setText("Risk level: " + analysis.getRiskLevel());
        tvRiskScore.setText("Risk score: " + String.format("%.0f%%", analysis.getRiskPercentage()));
        tvRiskFactors.setText(joinList("Risk factors", analysis.getRiskFactors()));
        tvRecommendations.setText(joinList("Recommendations", analysis.getRecommendations()));

        return view;
    }

    private String joinList(String title, java.util.List<String> items) {
        StringBuilder builder = new StringBuilder(title).append(":\n");
        for (String item : items) {
            builder.append("- ").append(item).append("\n");
        }
        return builder.toString().trim();
    }
}
