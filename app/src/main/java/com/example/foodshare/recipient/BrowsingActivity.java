package com.example.foodshare.recipient;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;

import java.util.ArrayList;

public class BrowsingActivity extends AppCompatActivity {

    EditText etSearch;
    ImageButton btnSearch;
    Button btnRequestHistory;
    RecyclerView recyclerBrowse;

    DatabaseHelper db;
    ArrayList<BrowseDonation> donationList;
    RecipientBrowseAdapter adapter;

    int personID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_browsing);

        personID = getIntent().getIntExtra("PERSON_ID", -1);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnRequestHistory = findViewById(R.id.btnRequestHistory);
        recyclerBrowse = findViewById(R.id.recyclerBrowse);

        donationList = new ArrayList<>();
        adapter = new RecipientBrowseAdapter(donationList, personID);

        recyclerBrowse.setLayoutManager(new LinearLayoutManager(this));
        recyclerBrowse.setAdapter(adapter);

        loadDonations("");

        btnSearch.setOnClickListener(v -> {
            String keyword = etSearch.getText().toString().trim();
            loadDonations(keyword);
        });

        btnRequestHistory.setOnClickListener(v -> {
            Intent intent = new Intent(BrowsingActivity.this, RequestHistoryActivity.class);
            intent.putExtra("PERSON_ID", personID);
            startActivity(intent);
        });
    }

    private void loadDonations(String keyword){
        donationList.clear();

        Cursor cursor;
        //no keyword, available list and remove owner's item
        if(keyword == null || keyword.trim().isEmpty()){
            cursor = db.getAvailableDonationsExcept(personID);
        }else{
            //with keyword, search + exclude owner
            cursor = db.searchAvailableDonations(keyword, personID);
        }

        if(cursor != null){
            while(cursor.moveToNext()){
                int donationID = cursor.getInt(0);
                int donorPersonID = cursor.getInt(1);
                String foodName = cursor.getString(2);
                String expiryDate = cursor.getString(5);
                String availableTime = cursor.getString(6);
                String priceType = cursor.getString(7);
                double price = cursor.getDouble(8);
                String status = cursor.getString(9);
                String firstName = cursor.getString(10);
                String lastName = cursor.getString(11);
                String categoryName = cursor.getString(12);
                int quantity = cursor.getInt(4);

                donationList.add(new BrowseDonation(
                        donationID,
                        donorPersonID,
                        foodName,
                        categoryName,
                        quantity,
                        expiryDate,
                        availableTime,
                        priceType,
                        price,
                        status,
                        firstName + " " + lastName
                ));
            }
            cursor.close();
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDonations(etSearch.getText().toString().trim());
    }
}