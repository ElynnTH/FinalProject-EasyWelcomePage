package com.example.foodshare.profile;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.icu.util.Calendar;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.foodshare.R;
import com.example.foodshare.auth.RegisterPage;
import com.example.foodshare.database.DatabaseHelper;
import com.example.foodshare.main.MainActivity;

public class ProfileActivity extends AppCompatActivity {
    EditText etFirstName, etLastName, etDOB, etPhone, etAddress;
    Button btnSave;
    DatabaseHelper db;
    ImageView imgAvatar;
    Uri selectedImageUri;
    String oldAvatar;
    int personID;
    ActivityResultLauncher<Intent> imagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        personID = getIntent().getIntExtra("PERSON_ID",-1);

        if (personID == -1) {
            Toast.makeText(this, "Invalid user ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
// change avatar
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        getContentResolver().takePersistableUriPermission(
                                imageUri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                        imgAvatar.setImageURI(imageUri);
                        selectedImageUri = imageUri;
                    }
                }
        );
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = new DatabaseHelper(this);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etDOB = findViewById(R.id.etDOB);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        imgAvatar = findViewById(R.id.imgAvatar);

        btnSave = findViewById(R.id.btnSaveProfile);

        loadProfile();
        btnSave.setOnClickListener(view -> {

            String first = etFirstName.getText().toString().trim();
            String last = etLastName.getText().toString().trim();
            String dob = etDOB.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            //First Name
            if(first.isEmpty() || !first.matches("[a-zA-Z]+")){
                etFirstName.setError("Enter valid first name");
                etFirstName.requestFocus();
                return;
            }
            //Last Name
            if(!last.isEmpty() && !last.matches("[a-zA-Z]+")){
                etLastName.setError("Only letters allowed");
                etLastName.requestFocus();
                return;
            }
            //DOB
            if(dob.isEmpty()){
                etDOB.setError("Enter date of birth");
                etDOB.requestFocus();
                return;
            }
            //Phone
            if(phone.isEmpty() || !phone.matches("\\d{10,15}")){
                etPhone.setError("Enter valid phone (10-15 digits)");
                etPhone.requestFocus();
                return;
            }
            //Address
            if(address.isEmpty()){
                etAddress.setError("Enter address");
                etAddress.requestFocus();
                return;
            }
            //Update
            String avatar = selectedImageUri != null ? selectedImageUri.toString() : null;
            boolean updated = db.updateProfile(personID, first, last, dob, phone, address, avatar);

            if (updated) {
                Toast.makeText(this,"Profile Updated",Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this,"Update failed",Toast.LENGTH_SHORT).show();
            }
        });
        // Calendar
        etDOB.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        etDOB.setText(date);
                    },
                    year, month, day
            );

            datePickerDialog.show();
        });
        // choose avatar
        imgAvatar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            imagePicker.launch(intent);

        });
    }
    private void loadProfile(){

        Cursor cursor = db.getUserProfile(personID);

        if(cursor != null && cursor.moveToFirst()){

            etFirstName.setText(cursor.getString(cursor.getColumnIndexOrThrow("FirstName")));
            etLastName.setText(cursor.getString(cursor.getColumnIndexOrThrow("LastName")));
            etDOB.setText(cursor.getString(cursor.getColumnIndexOrThrow("DOB")));
            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("Phone")));
            etAddress.setText(cursor.getString(cursor.getColumnIndexOrThrow("Address")));

            int avatarIndex = cursor.getColumnIndex("Avatar");
            if (avatarIndex != -1) {
                oldAvatar = cursor.getString(avatarIndex);

                if (oldAvatar != null && !oldAvatar.isEmpty()) {
                    imgAvatar.setImageURI(Uri.parse(oldAvatar));
                }
            }

        } else {
            Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
        }

        if(cursor != null) cursor.close();
    }


}