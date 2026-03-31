package com.example.foodshare.main;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.foodshare.R;
import com.example.foodshare.auth.RegisterPage;
import com.example.foodshare.database.DatabaseHelper;
import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    TextView txtRegister;
    Button btnLogin;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Douglas Food Share");



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        txtRegister = findViewById(R.id.txtRegister);
        btnLogin = findViewById(R.id.btnLogin);

        db = new DatabaseHelper(this);

        // AUTO LOGIN
        checkAutoLogin();

        // Toggle password visibility
        setupPasswordToggle();

        // Login button
        btnLogin.setOnClickListener(view -> handleLogin());

        // Go to register
        txtRegister.setOnClickListener(view -> {
            startActivity(new Intent(MainActivity.this, RegisterPage.class));
        });
    }

    // AUTO LOGIN
    private void checkAutoLogin() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            int personID = prefs.getInt("PERSON_ID", -1);

            Intent intent = new Intent(MainActivity.this, MainPage.class);
            intent.putExtra("PERSON_ID", personID);
            startActivity(intent);
            finish(); // prevent going back
        }
    }

    // Password toggle
    @SuppressLint("ClickableViewAccessibility")
    private void setupPasswordToggle() {
        etPassword.setOnTouchListener((v, event) -> {

            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (etPassword.getCompoundDrawables()[2] != null &&
                        event.getRawX() >= (etPassword.getRight() -
                                etPassword.getCompoundDrawables()[2].getBounds().width())) {
                    if (etPassword.getInputType() ==
                            (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                        etPassword.setInputType(InputType.TYPE_CLASS_TEXT |
                                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    } else {
                        etPassword.setInputType(InputType.TYPE_CLASS_TEXT |
                                InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    }
                    etPassword.setSelection(etPassword.getText().length());
                    return true;
                }
            }
            return false;
        });
    }

    // HANDLE LOGIN
    private void handleLogin() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean userExists = db.checkUser(email, password);

        if (userExists) {

            int personID = db.loginUser(email, password);

            // SAVE SESSION
            saveUserSession(personID);

            Toast.makeText(this, "Login Success!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(MainActivity.this, MainPage.class);
            intent.putExtra("PERSON_ID", personID);
            startActivity(intent);
            finish(); //prevent back to login

        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
    }

    // SAVE LOGIN SESSION
    private void saveUserSession(int personID) {

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putBoolean("isLoggedIn", true);
        editor.putInt("PERSON_ID", personID);

        editor.apply();
    }
}