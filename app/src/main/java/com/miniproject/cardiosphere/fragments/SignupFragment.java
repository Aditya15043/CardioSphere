package com.miniproject.cardiosphere.fragments;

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
import com.miniproject.cardiosphere.MainActivity;
import com.miniproject.cardiosphere.R;
import com.miniproject.cardiosphere.utils.DatabaseHelper;

public class SignupFragment extends Fragment {
    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnSignup;
    private TextView tvLogin;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        etName = view.findViewById(R.id.et_name);
        etEmail = view.findViewById(R.id.et_email);
        etPassword = view.findViewById(R.id.et_password);
        etConfirmPassword = view.findViewById(R.id.et_confirm_password);
        btnSignup = view.findViewById(R.id.btn_signup);
        tvLogin = view.findViewById(R.id.tv_login);

        dbHelper = new DatabaseHelper(getContext());

        btnSignup.setOnClickListener(v -> handleSignup());
        tvLogin.setOnClickListener(v -> ((MainActivity) getActivity()).loadFragment(new LoginFragment()));

        return view;
    }
    private void handleSignup() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(getContext(), "Passwords don't match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(getContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.addUser(name, email, password)) {
            Toast.makeText(getContext(), "Account created successfully!", Toast.LENGTH_SHORT).show();
            ((MainActivity) getActivity()).loadFragment(new LoginFragment());
        } else {
            Toast.makeText(getContext(), "Email already exists", Toast.LENGTH_SHORT).show();
        }
    }
}