package com.example.foodshare.recipient;

import android.database.Cursor;
import android.os.Bundle;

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

public class RequestHistoryActivity extends AppCompatActivity {

    RecyclerView recyclerRequestHistory;
    ArrayList<RequestItem> requestList;
    RequestHistoryAdapter adapter;
    DatabaseHelper db;

    int personID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_request_history);

        personID = getIntent().getIntExtra("PERSON_ID", -1);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        recyclerRequestHistory = findViewById(R.id.recyclerRequestHistory);

        requestList = new ArrayList<>();
        adapter = new RequestHistoryAdapter(requestList);

        recyclerRequestHistory.setLayoutManager(new LinearLayoutManager(this));
        recyclerRequestHistory.setAdapter(adapter);

        loadRequests();
    }

    private void loadRequests(){
        requestList.clear();

        Cursor cursor = db.getRecipientRequests(personID);

        if(cursor != null){
            while(cursor.moveToNext()){
                int requestID = cursor.getInt(0);
                int donationID = cursor.getInt(1);
                String requestType = cursor.getString(3);
                String requestStatus = cursor.getString(4);
                String requestDate = cursor.getString(5);
                String note = cursor.getString(6);

                String foodName = cursor.getString(7);
                int quantity = cursor.getInt(8);
                String expiryDate = cursor.getString(9);
                String priceType = cursor.getString(10);
                double price = cursor.getDouble(11);
                String availableTime = cursor.getString(12);
                String donorName = cursor.getString(13) + " " + cursor.getString(14);
                String categoryName = cursor.getString(15);

                requestList.add(new RequestItem(
                        requestID,
                        donationID,
                        foodName,
                        categoryName,
                        quantity,
                        expiryDate,
                        availableTime,
                        priceType,
                        price,
                        donorName,
                        requestType,
                        requestStatus,
                        requestDate,
                        note
                ));
            }
            cursor.close();
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRequests();
    }
}