package com.example.sample;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class Register extends AppCompatActivity {

    private EditText emailET, passwordET, confirmET;
    private Button signupBtn;
    private TextView goToLogin;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);  // Make sure your signup XML has the correct IDs

        auth = FirebaseAuth.getInstance();

        // CONNECT XML ITEMS - IDs should match activity_signup.xml
        emailET = findViewById(R.id.signupEmail);
        passwordET = findViewById(R.id.signupPassword);
        confirmET = findViewById(R.id.signupConfirm);
        signupBtn = findViewById(R.id.btnSignup);
        goToLogin = findViewById(R.id.goToLogin);

        // Go back to login page
        goToLogin.setOnClickListener(v ->
                startActivity(new Intent(Register.this, Login.class))
        );

        // REGISTER BUTTON
        signupBtn.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String email = emailET.getText().toString().trim();
        String password = passwordET.getText().toString().trim();
        String confirm = confirmET.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(Register.this, "Fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(Register.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(Register.this, "Registration Successful!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(Register.this, Login.class));
                        finish();
                    } else {
                        Toast.makeText(Register.this,
                                "Error: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
