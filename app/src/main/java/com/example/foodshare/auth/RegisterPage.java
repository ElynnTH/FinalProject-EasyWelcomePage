package com.example.foodshare.auth;

import android.annotation.SuppressLint;
import android.content.Intent;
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
import com.example.foodshare.database.DatabaseHelper;
import com.example.foodshare.main.MainActivity;

public class RegisterPage extends AppCompatActivity {
    EditText etName, etEmail, etPassword, etConfirmPassword;
    Button btnRegister;
    DatabaseHelper db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);


//DataHelper
        db = new DatabaseHelper(this);
        etPassword.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (etPassword.getRight() - etPassword.getCompoundDrawables()[2].getBounds().width())) {
                    etPassword.performClick();
                    if (etPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                        // SHOW
                        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    } else {
                        // HIDE
                        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    }
                    etPassword.setSelection(etPassword.getText().length());
                    return true;
                }
            }
            return false;
        });
        btnRegister.setOnClickListener(view -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirm = etConfirmPassword.getText().toString();
            //Empty check
            if(name.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()){
                Toast.makeText(this,"Please fill all fields",Toast.LENGTH_LONG).show();
                return;
            }
            //Name validation
            if(name.length() < 2 || !name.matches("[a-zA-Z ]+")){
                Toast.makeText(this,"Name must contain only letters",Toast.LENGTH_LONG).show();
                return;
            }
            //Email validation
            if(!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()){
                Toast.makeText(this,"Invalid email format",Toast.LENGTH_LONG).show();
                return;
            }
            //Password validation
            if(password.length() < 6){
                Toast.makeText(this,"Password must be at least 6 characters",Toast.LENGTH_LONG).show();
                return;
            }
            if(!password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")){
                Toast.makeText(this,"Password must contain letters and numbers",Toast.LENGTH_LONG).show();
                return;
            }
            //Confirm password
            if(!password.equals(confirm)){
                Toast.makeText(this,"Passwords do not match",Toast.LENGTH_LONG).show();
                return;
            }
            //Email exists
            if(db.checkEmail(email)){
                Toast.makeText(this,"Email already registered",Toast.LENGTH_LONG).show();
                return;
            }

            //Split name
            String[] parts = name.split(" ");
            String firstName = parts[0];
            String lastName = parts.length > 1 ? parts[1] : "";

            boolean success = db.registerUser(firstName,lastName,email,password);

            if(success){
                Toast.makeText(this,"User Registered!",Toast.LENGTH_LONG).show();
                finish();
            }else {
                Toast.makeText(this,"Registration Failed!",Toast.LENGTH_LONG).show();
            }

        });
        TextView txtLogin = findViewById(R.id.txtLogin);

        txtLogin.setOnClickListener(view -> {
            Intent intent = new Intent(RegisterPage.this, MainActivity.class);
            startActivity(intent);
        });
    }
}