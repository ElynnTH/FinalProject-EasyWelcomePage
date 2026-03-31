package com.example.foodshare.main;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;
import com.example.foodshare.donor.AddDonationActivity;
import com.example.foodshare.donor.MyDonationsActivity;
import com.example.foodshare.profile.ProfileActivity;
import com.example.foodshare.recipient.BrowsingActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainPage extends AppCompatActivity {

    BottomNavigationView bottomMenu;
    MaterialToolbar topMenu;
    Button btnMyDonation,btnFind,btnDonation;
    int personID;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_page);

        // Get PERSON_ID
        personID = getIntent().getIntExtra("PERSON_ID", -1);
        db = new DatabaseHelper(this);

        // Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup menus
        setupTopMenu();
        setupBottomMenu();
        updateNotificationBadge();
        explore();


    }
    private void explore(){
        btnDonation = findViewById(R.id.btnDonation);
        btnFind = findViewById(R.id.btnFind);
        btnMyDonation = findViewById(R.id.btnMyDonation);

        View.OnClickListener listener = v ->{
          int id = v.getId();

          if (id == R.id.btnDonation){
              openActivity(AddDonationActivity.class, true);
          }
          else if (id == R.id.btnFind){
              openActivity(BrowsingActivity.class,false);
          }
          else if (id == R.id.btnMyDonation){
              openActivity(MyDonationsActivity.class,true);
          }
        };
        btnDonation.setOnClickListener(listener);
        btnFind.setOnClickListener(listener);
        btnMyDonation.setOnClickListener(listener);

    }
    //TOP MENU
    private void setupTopMenu() {
        topMenu = findViewById(R.id.topMenu);

        topMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_add) {
                openActivity(AddDonationActivity.class, true);
                return true;
            } else if (id == R.id.menu_browse) {
                openActivity(BrowsingActivity.class, true);
                return true;
            } else if (id == R.id.btnMyDonations) {
                openActivity(MyDonationsActivity.class, true);
                return true;
            }
            return false;
        });
    }

    //BOTTOM MENU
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
//update red dot
    private void updateNotificationBadge() {

        if (bottomMenu == null) return;

        if (db.hasUnreadNotice(personID)) {
            com.google.android.material.badge.BadgeDrawable badge =
                    bottomMenu.getOrCreateBadge(R.id.menu_notifications);
            badge.setVisible(true);
            badge.setBackgroundColor(android.graphics.Color.RED);
        } else {
            bottomMenu.removeBadge(R.id.menu_notifications);
        }
    }

    //REUSABLE ACTIVITY NAVIGATION
    private void openActivity(Class<?> activityClass, boolean sendUserId) {

        Intent intent = new Intent(MainPage.this, activityClass);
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
        Intent intent = new Intent(MainPage.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationBadge();
    }
}

