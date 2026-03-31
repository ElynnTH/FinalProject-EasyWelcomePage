package com.example.foodshare.main;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;
import com.example.foodshare.profile.ProfileActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class NotificateActivity extends AppCompatActivity {

    BottomNavigationView bottomMenu;
    RecyclerView recyclerNotices;

    DatabaseHelper db;
    int personID;

    ArrayList<NoticeItem> noticeList;
    NoticeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notificate);

        personID = getIntent().getIntExtra("PERSON_ID", -1);
        db = new DatabaseHelper(this);

        bottomMenu = findViewById(R.id.bottomMenu);
        recyclerNotices = findViewById(R.id.recyclerNotices);

        bottomMenu.setSelectedItemId(R.id.menu_notifications);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setupBottomMenu();
        noticeList = new ArrayList<>();
        adapter = new NoticeAdapter(noticeList,personID);

        recyclerNotices.setLayoutManager(new LinearLayoutManager(this));
        recyclerNotices.setAdapter(adapter);

        db.markNoticeAsRead(personID);
        loadNotices();
    }

    private void loadNotices() {
        noticeList.clear();

        Cursor cursor = db.getUserNotices(personID);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int noticeID = cursor.getInt(0);
                int personID = cursor.getInt(1);
                int donationID = cursor.getInt(2);
                String message = cursor.getString(3);
                int isRead = cursor.getInt(4);
                String createTime = cursor.getString(5);

                noticeList.add(new NoticeItem(
                        noticeID,
                        personID,
                        donationID,
                        message,
                        isRead,
                        createTime
                ));

            } while (cursor.moveToNext());

            cursor.close();
        }

        adapter.notifyDataSetChanged();
    }

    private void setupBottomMenu() {
        bottomMenu = findViewById(R.id.bottomMenu);

        bottomMenu.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_profile) {
                openActivity(ProfileActivity.class, true);
                return true;
            } else if (id == R.id.menu_notifications) {
                openActivity(NotificateActivity.class, true);
                return true;
            } else if (id == R.id.menu_logout) {
                logoutUser();
                return true;
            }else if (id == R.id.menu_home){
                openActivity(MainPage.class, true);
                return true;
            }
            return false;
        });
    }
    //REUSABLE ACTIVITY NAVIGATION
    private void openActivity(Class<?> activityClass, boolean sendUserId) {

        Intent intent = new Intent(NotificateActivity.this, activityClass);
        if (sendUserId) {
            intent.putExtra("PERSON_ID", personID);
        }
        startActivity(intent);
    }
    //SECURE LOGOUT
    private void logoutUser() {

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show();

        // Clear back stack // remove previous screens and start new flow
        Intent intent = new Intent(NotificateActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}