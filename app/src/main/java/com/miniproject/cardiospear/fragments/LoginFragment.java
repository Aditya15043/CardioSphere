package com.miniproject.cardiospear.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.miniproject.cardiospear.MainActivity;
import com.miniproject.cardiospear.R;
import com.miniproject.cardiospear.utils.DatabaseHelper;
import com.miniproject.cardiospear.utils.SessionManager;

public class LoginFragment extends Fragment {
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvSignup;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        dbHelper = new DatabaseHelper(getContext());
        sessionManager = new SessionManager(getContext());

        etEmail = view.findViewById(R.id.et_email);
        etPassword = view.findViewById(R.id.et_password);
        btnLogin = view.findViewById(R.id.btn_login);
        tvSignup = view.findViewById(R.id.tv_signup);

        btnLogin.setOnClickListener(v -> handleLogin());

        tvSignup.setOnClickListener(v -> {
            ((MainActivity) getActivity()).loadFragment(new SignupFragment());
        });

        return view;
    }

    private void handleLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.checkUser(email, password)) {
            sessionManager.createLoginSession(email);
            Toast.makeText(getContext(), "Login successful!", Toast.LENGTH_SHORT).show();
            ((MainActivity) requireActivity()).onLoginSuccess();
        } else {
            Toast.makeText(getContext(), "Invalid credentials", Toast.LENGTH_SHORT).show();
        }
    }
}
