package com.example.foodshare.donor;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;

import java.util.ArrayList;

public class AddDonationActivity extends AppCompatActivity {

    EditText etFoodName, etQuantity, etExpiry, etTime, etPrice;
    Spinner spCategory;
    Button btnAddDonation;

    DatabaseHelper db;
    int personID;

    ArrayList<String> categoryList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_donation);

        db = new DatabaseHelper(this);

        // Get PERSON_ID
        personID = getIntent().getIntExtra("PERSON_ID",-1);

        // 🔹 Bind UI
        etFoodName = findViewById(R.id.etFoodName);
        etQuantity = findViewById(R.id.etQuantity);
        etExpiry = findViewById(R.id.etExpiry);
        etTime = findViewById(R.id.etTime);
        etPrice = findViewById(R.id.etPrice);
        spCategory = findViewById(R.id.spCategory);

        btnAddDonation = findViewById(R.id.btnAddDonation);

        // Load category into Spinner
        loadCategories();

        // Button Click
        btnAddDonation.setOnClickListener(v -> {

            String foodName = etFoodName.getText().toString().trim();
            String expiry = etExpiry.getText().toString().trim();
            String time = etTime.getText().toString().trim();

            String quantityText = etQuantity.getText().toString().trim();
            String priceText = etPrice.getText().toString().trim();

            String categoryName = spCategory.getSelectedItem().toString();

            // Validation
            if(foodName.isEmpty()){
                Toast.makeText(this, "Please enter food name", Toast.LENGTH_SHORT).show();
                return;
            }

            //  Safe convert
            int quantity = quantityText.isEmpty() ? 0 : Integer.parseInt(quantityText);
            double price = priceText.isEmpty() ? 0 : Double.parseDouble(priceText);

            // Price type
            String priceType = price == 0 ? "FREE" : "DISCOUNT";

            // Get Category ID from DB
            int categoryID = db.getCategoryId(categoryName);

            // Insert
            boolean result = db.addDonation(
                    personID,
                    foodName,
                    categoryID,
                    quantity,
                    expiry,
                    time,
                    priceType,
                    price
            );

            if(result){
                Toast.makeText(this,"Donation Added",Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this,"Error adding donation",Toast.LENGTH_SHORT).show();
            }

        });
    }

    // Load categories (DB → Spinner)
    private void loadCategories(){
        categoryList = new ArrayList<>();

        Cursor cursor = db.getAllCategories();

        if(cursor.getCount() == 0){
            // fallback (in case DB empty)
            categoryList.add("Food");
            categoryList.add("Drink");
            categoryList.add("Bakery");
        } else {
            while(cursor.moveToNext()){
                categoryList.add(cursor.getString(1)); // CategoryName
            }
        }

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                categoryList);

        spCategory.setAdapter(adapter);
    }
}