package com.example.foodshare.main;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;

public class RequestDecisionActivity extends AppCompatActivity {

    TextView txtFoodTitle, txtFoodPrice, txtFoodQuantity, txtFoodStatus;
    TextView txtRequester, txtRequestDate, txtRequestType, txtRequestNote;
    EditText etDecisionReason;
    Button btnApprove, btnDecline;
    TextView txtDecisionStatus;

    int personID;
    int donationID;
    int requestID = -1;

    DatabaseHelper db;

    String currentRequestStatus = "";
    String currentDonationStatus = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_decision);

        txtDecisionStatus = findViewById(R.id.txtDecisionStatus);
        personID = getIntent().getIntExtra("PERSON_ID", -1);
        donationID = getIntent().getIntExtra("DONATION_ID", -1);

        db = new DatabaseHelper(this);

        txtFoodTitle = findViewById(R.id.txtFoodTitle);
        txtFoodPrice = findViewById(R.id.txtFoodPrice);
        txtFoodQuantity = findViewById(R.id.txtFoodQuantity);
        txtFoodStatus = findViewById(R.id.txtFoodStatus);

        txtRequester = findViewById(R.id.txtRequester);
        txtRequestDate = findViewById(R.id.txtRequestDate);
        txtRequestType = findViewById(R.id.txtRequestType);
        txtRequestNote = findViewById(R.id.txtRequestNote);

        etDecisionReason = findViewById(R.id.etDecisionReason);
        btnApprove = findViewById(R.id.btnApprove);
        btnDecline = findViewById(R.id.btnDecline);

        loadLatestRequest();

        btnApprove.setOnClickListener(v -> {
            if(requestID == -1){
                Toast.makeText(this, "No pending request found", Toast.LENGTH_SHORT).show();
                return;
            }

            String decisionReason = etDecisionReason.getText().toString().trim();

            boolean requestUpdated = db.updateRequestDecision(requestID, "Approved", decisionReason);
            boolean donationUpdated = db.updateDonationStatus(donationID, "Reserved");

            if(requestUpdated && donationUpdated){

                currentRequestStatus = "Approved";
                currentDonationStatus = "Reserved";

                txtFoodStatus.setText("Status: Reserved");
                txtFoodStatus.setTextColor(Color.parseColor("#D32F2F"));

                txtDecisionStatus.setText("Approved");
                txtDecisionStatus.setTextColor(Color.parseColor("#2E7D32"));
                txtDecisionStatus.setVisibility(View.VISIBLE);

                btnApprove.setVisibility(View.GONE);
                btnDecline.setVisibility(View.GONE);

                etDecisionReason.setEnabled(false);

                int recipientId = db.getRequestRecipientId(requestID);
                String foodTitle = txtFoodTitle.getText().toString().trim();
                String donorName = db.getPersonName(personID);

                String noticeMessage = donorName + " approved your request for " + foodTitle;
                db.createNotice(recipientId, donationID, noticeMessage);


                Toast.makeText(this, "Request approved", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to approve request", Toast.LENGTH_SHORT).show();
            }
        });

        btnDecline.setOnClickListener(v -> {
            if(requestID == -1){
                Toast.makeText(this, "No pending request found", Toast.LENGTH_SHORT).show();
                return;
            }

            String decisionReason = etDecisionReason.getText().toString().trim();

            boolean requestUpdated = db.updateRequestDecision(requestID, "Declined", decisionReason);
            boolean donationUpdated = db.updateDonationStatus(donationID, "Available");

            if(requestUpdated && donationUpdated){

                currentRequestStatus = "Declined";
                currentDonationStatus = "Available";

                txtFoodStatus.setText("Status: Available");
                txtFoodStatus.setTextColor(Color.parseColor("#2E7D32"));

                txtDecisionStatus.setText("Declined");
                txtDecisionStatus.setTextColor(Color.parseColor("#D32F2F"));
                txtDecisionStatus.setVisibility(View.VISIBLE);

                btnApprove.setVisibility(View.GONE);
                btnDecline.setVisibility(View.GONE);

                etDecisionReason.setEnabled(false);
                int recipientId = db.getRequestRecipientId(requestID);
                String foodTitle = txtFoodTitle.getText().toString().trim();
                String donorName = db.getPersonName(personID);

                String noticeMessage = donorName + " declined your request for " + foodTitle;
                db.createNotice(recipientId, donationID, noticeMessage);

                Toast.makeText(this,"Request Declined",Toast.LENGTH_SHORT).show();

            }else{
                Toast.makeText(this,"Error updating request",Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadLatestRequest(){
        Cursor cursor = db.getLatestRequestByDonationId(donationID);

        if(cursor != null && cursor.moveToFirst()){
            requestID = cursor.getInt(0);
            String requestType = cursor.getString(1);
            currentRequestStatus = cursor.getString(2);
            String requestDate = cursor.getString(3);
            String note = cursor.getString(4);
            String decisionNote = cursor.getString(5);
            String firstName = cursor.getString(6);
            String lastName = cursor.getString(7);
            String foodName = cursor.getString(8);

            txtFoodTitle.setText(foodName == null ? "" : foodName);

            String fullName;
            if(lastName == null || lastName.trim().isEmpty()){
                fullName = firstName == null ? "" : firstName;
            } else {
                fullName = firstName + " " + lastName;
            }
            txtRequester.setText("Requester: " + fullName);

            txtRequestDate.setText("Request Date: " + requestDate);
            txtRequestType.setText("Request Type: " + requestType);
            txtRequestNote.setText("Recipient Note: " +
                    (note == null || note.trim().isEmpty() ? "none" : note));

            if(decisionNote != null && !decisionNote.trim().isEmpty()){
                etDecisionReason.setText(decisionNote);
            }else{
                etDecisionReason.setText("");
            }
        }

        if(cursor != null){
            cursor.close();
        }

        loadDonationInfo();
        updateActionState();
    }

    private void loadDonationInfo(){
        Cursor cursor = db.getDonationById(donationID);

        if(cursor != null && cursor.moveToFirst()){
            int quantity = cursor.getInt(4);
            String priceType = cursor.getString(7);
            double price = cursor.getDouble(8);
            currentDonationStatus = cursor.getString(9);

            txtFoodQuantity.setText("Quantity: " + quantity);

            if("FREE".equalsIgnoreCase(priceType)){
                txtFoodPrice.setText("Price: FREE");
            } else {
                txtFoodPrice.setText("Price: $" + price);
            }

            txtFoodStatus.setText("Status: " + currentDonationStatus);

            if("Pending".equalsIgnoreCase(currentDonationStatus)){
                txtFoodStatus.setTextColor(Color.parseColor("#F57C00"));
            } else if("Reserved".equalsIgnoreCase(currentDonationStatus)){
                txtFoodStatus.setTextColor(Color.parseColor("#D32F2F"));
            } else {
                txtFoodStatus.setTextColor(Color.parseColor("#2E7D32"));
            }
        }

        if(cursor != null){
            cursor.close();
        }
    }

    private void updateActionState(){
        if("Pending".equalsIgnoreCase(currentDonationStatus) &&
                "Pending".equalsIgnoreCase(currentRequestStatus)) {

            btnApprove.setVisibility(View.VISIBLE);
            btnDecline.setVisibility(View.VISIBLE);
            etDecisionReason.setEnabled(true);
            txtDecisionStatus.setVisibility(View.GONE);

        } else {
            btnApprove.setVisibility(View.GONE);
            btnDecline.setVisibility(View.GONE);
            etDecisionReason.setEnabled(false);
            txtDecisionStatus.setVisibility(View.VISIBLE);

            if("Approved".equalsIgnoreCase(currentRequestStatus)){
                txtDecisionStatus.setText("Approved");
                txtDecisionStatus.setTextColor(Color.parseColor("#2E7D32"));
            } else if("Declined".equalsIgnoreCase(currentRequestStatus)){
                txtDecisionStatus.setText("Declined");
                txtDecisionStatus.setTextColor(Color.parseColor("#D32F2F"));
            } else {
                txtDecisionStatus.setVisibility(View.GONE);
            }
        }
    }
}