package com.example.foodshare.donor;
import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;

import java.util.ArrayList;

public class MyDonationsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Donation> donationList;

    DonationAdapter adapter;
    DatabaseHelper db;

    int personID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_donations);

        recyclerView = findViewById(R.id.donationRecycler);

        db = new DatabaseHelper(this);

        personID = getIntent().getIntExtra("PERSON_ID", -1);

        donationList = new ArrayList<>();

        adapter = new DonationAdapter(donationList, true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        loadDonation();
    }
        private void loadDonation(){
            donationList.clear();
            Cursor cursor=db.getUserDonations(personID);
            if(cursor != null){

                while(cursor.moveToNext()){

                    int id = cursor.getInt(0);
                    String foodName = cursor.getString(2);
                    int categoryID = cursor.getInt(3);
                    String category = db.getCategoryName(categoryID);
                    int quantity = cursor.getInt(4);
                    String expiry = cursor.getString(5);
                    String priceType = cursor.getString(7);
                    double price = cursor.getDouble(8);
                    donationList.add(new Donation(
                            id, foodName, category, quantity, expiry, price, priceType
                    ));
                }

                cursor.close();
            }
            adapter.notifyDataSetChanged();

        }
    @Override
    protected  void onResume(){
        super.onResume();
        loadDonation();

    }
    }

