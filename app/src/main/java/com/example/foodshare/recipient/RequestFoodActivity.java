package com.example.foodshare.recipient;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RequestFoodActivity extends AppCompatActivity {

    TextView txtFoodName, txtCategory, txtQuantity, txtExpiry, txtTime, txtPrice,
            txtDonorName, txtDonorPhone, txtDonorAddress;
    Spinner spRequestType;
    EditText etNote;
    Button btnSubmitRequest;

    DatabaseHelper db;
    int personID, donationID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_request_food);

        personID = getIntent().getIntExtra("PERSON_ID", -1);
        donationID = getIntent().getIntExtra("DONATION_ID", -1);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        txtFoodName = findViewById(R.id.txtFoodName);
        txtCategory = findViewById(R.id.txtCategory);
        txtQuantity = findViewById(R.id.txtQuantity);
        txtExpiry = findViewById(R.id.txtExpiry);
        txtTime = findViewById(R.id.txtTime);
        txtPrice = findViewById(R.id.txtPrice);
        txtDonorName = findViewById(R.id.txtDonorName);
        txtDonorPhone = findViewById(R.id.txtDonorPhone);
        txtDonorAddress = findViewById(R.id.txtDonorAddress);
        spRequestType = findViewById(R.id.spRequestType);
        etNote = findViewById(R.id.etNote);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);

        String[] options = {"Pick-up", "Delivery"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                options
        );
        spRequestType.setAdapter(adapter);

        loadDonationDetails();

        btnSubmitRequest.setOnClickListener(v -> {

            String currentStatus = db.getDonationStatus(donationID);

            if(!"Available".equalsIgnoreCase(currentStatus)){
                Toast.makeText(this, "This item is no longer available", Toast.LENGTH_LONG).show();
                return;
            }

            if(db.hasPendingRequest(donationID, personID)){
                Toast.makeText(this, "You already have a pending request for this item", Toast.LENGTH_LONG).show();
                return;
            }

            String requestType = spRequestType.getSelectedItem().toString();
            String note = etNote.getText().toString().trim();
            String requestDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

            boolean requestResult = db.submitRequest(donationID, personID, requestType, requestDate, note);

            if(requestResult){

                boolean statusResult = db.updateDonationStatus(donationID,"Pending");

                if(statusResult){

                    int donorID = db.getDonationOwner(donationID);

                    String requesterName = db.getPersonName(personID);
                    String foodTitle = db.getDonationFoodName(donationID);

                    String noticeMessage = requesterName + " requested your food item: " + foodTitle;

                    db.createNotice(
                            donorID,
                            donationID,
                            noticeMessage
                    );

                    Toast.makeText(this,"Request submitted successfully",Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            if(requestResult){
                boolean statusResult = db.updateDonationStatus(donationID, "Pending");

                if(statusResult){
                    Toast.makeText(this, "Request submitted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Request saved, but failed to update donation status", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "Failed to submit request", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadDonationDetails(){
        Cursor cursor = db.getDonationDetailsForRecipient(donationID);

        if(cursor != null && cursor.moveToFirst()){
            String foodName = cursor.getString(2);
            int quantity = cursor.getInt(4);
            String expiry = cursor.getString(5);
            String availableTime = cursor.getString(6);
            String priceType = cursor.getString(7);
            double price = cursor.getDouble(8);
            String firstName = cursor.getString(10);
            String lastName = cursor.getString(11);
            String phone = cursor.getString(12);
            String address = cursor.getString(13);
            String categoryName = cursor.getString(14);

            txtFoodName.setText(foodName);
            txtCategory.setText("Category: " + categoryName);
            txtQuantity.setText("Quantity: " + quantity);
            txtExpiry.setText("Expiry date: " + expiry);
            txtTime.setText("Available time: " + availableTime);
            txtDonorName.setText("Donor: " + firstName + " " + lastName);
            txtDonorPhone.setText("Phone: " + (phone == null ? "" : phone));
            txtDonorAddress.setText("Address: " + (address == null ? "" : address));

            if("FREE".equalsIgnoreCase(priceType)){
                txtPrice.setText("FREE");
            } else {
                txtPrice.setText("Discount: $" + price);
            }
        }

        if(cursor != null){
            cursor.close();
        }
    }
}