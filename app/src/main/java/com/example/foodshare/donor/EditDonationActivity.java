package com.example.foodshare.donor;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;

import java.util.ArrayList;

public class EditDonationActivity extends AppCompatActivity {

    EditText foodName, quantity, expiryDate, availableTime, price;
    Spinner spCategory;
    Button btnSave;

    DatabaseHelper db;
    int donationID;

    ArrayList<String> categoryList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_donation);

        db = new DatabaseHelper(this);

        donationID = getIntent().getIntExtra("DONATION_ID",-1);

        // 🔹 Bind UI
        foodName = findViewById(R.id.etFoodName);
        quantity = findViewById(R.id.etQuantity);
        expiryDate = findViewById(R.id.etExpiry);
        availableTime = findViewById(R.id.etTime);
        price = findViewById(R.id.etPrice);
        spCategory = findViewById(R.id.spCategory);

        // Load categories
        loadCategories();

        // Load donation data
        Cursor cursor = db.getDonationById(donationID);

        if(cursor.moveToFirst()){
            foodName.setText(cursor.getString(2));

            int categoryID = cursor.getInt(3);
            String categoryName = db.getCategoryName(categoryID);

            // Set spinner AFTER loading data
            setSpinnerSelection(categoryName);

            quantity.setText(String.valueOf(cursor.getInt(4)));
            expiryDate.setText(cursor.getString(5));
            availableTime.setText(cursor.getString(6));
            price.setText(String.valueOf(cursor.getDouble(8)));
        }

        cursor.close();

        // Hide Add button
        Button btnAdd = findViewById(R.id.btnAddDonation);
        btnAdd.setVisibility(View.GONE);

        // Save button
        btnSave = findViewById(R.id.btnSaveDonation);

        btnSave.setOnClickListener(v -> {

            String food = foodName.getText().toString().trim();
            String categoryName = spCategory.getSelectedItem().toString();

            String qtyText = quantity.getText().toString().trim();
            String priceText = price.getText().toString().trim();

            int qty = qtyText.isEmpty() ? 0 : Integer.parseInt(qtyText);
            double priceValue = priceText.isEmpty() ? 0 : Double.parseDouble(priceText);

            String expiry = expiryDate.getText().toString();
            String time = availableTime.getText().toString();

            int categoryID = db.getCategoryId(categoryName);

            boolean result = db.updateDonation(
                    donationID,
                    food,
                    categoryID,
                    qty,
                    expiry,
                    time,
                    priceValue
            );

            if(result){
                Toast.makeText(this,"Donation Updated",Toast.LENGTH_SHORT).show();
                finish();
            }else{
                Toast.makeText(this,"Update Failed",Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Load categories
    private void loadCategories(){
        categoryList = new ArrayList<>();

        Cursor cursor = db.getAllCategories();

        while(cursor.moveToNext()){
            categoryList.add(cursor.getString(1)); // CategoryName
        }

        cursor.close();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                categoryList);

        spCategory.setAdapter(adapter);
    }

    // Set selected category in Spinner
    private void setSpinnerSelection(String categoryName){
        for(int i = 0; i < categoryList.size(); i++){
            if(categoryList.get(i).equals(categoryName)){
                spCategory.setSelection(i);
                break;
            }
        }
    }
}