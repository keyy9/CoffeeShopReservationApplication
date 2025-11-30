package com.example.coffeeshopreservationapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.ArrayList;

public class BookingSummaryActivity extends AppCompatActivity {

    private TextView tvSummaryTitle, tvName, tvPhone, tvTable, tvDate, tvTime, tvMenu;
    private Button btnBackToHome, btnNewReservation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_summary);

        // Initialize views
        tvSummaryTitle = findViewById(R.id.tvSummaryTitle);
        tvName = findViewById(R.id.tvName);
        tvPhone = findViewById(R.id.tvPhone);
        tvTable = findViewById(R.id.tvTable);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvMenu = findViewById(R.id.tvMenu);
        btnBackToHome = findViewById(R.id.btnBackToHome);
        btnNewReservation = findViewById(R.id.btnNewReservation);

        // Get data from intent
        Intent intent = getIntent();
        String fullName = intent.getStringExtra("fullName");
        String phoneNumber = intent.getStringExtra("phoneNumber");
        String table = intent.getStringExtra("table");
        String date = intent.getStringExtra("date");
        String time = intent.getStringExtra("time");
        HashMap<String, Boolean> menuMap = (HashMap<String, Boolean>)
                intent.getSerializableExtra("menuMap");

        // Display reservation details
        tvName.setText("Name: " + fullName);
        tvPhone.setText("Phone: " + phoneNumber);
        tvTable.setText("Table: " + table);
        tvDate.setText("Date: " + date);
        tvTime.setText("Time: " + time);

        // Format menu items
        StringBuilder menuItems = new StringBuilder("Menu Items:\n");
        ArrayList<String> selectedItems = new ArrayList<>();

        if (menuMap != null) {
            if (menuMap.get("espresso")) selectedItems.add("Espresso");
            if (menuMap.get("latte")) selectedItems.add("Latte");
            if (menuMap.get("cappuccino")) selectedItems.add("Cappuccino");
            if (menuMap.get("mocha")) selectedItems.add("Mocha");
            if (menuMap.get("americano")) selectedItems.add("Americano");
            if (menuMap.get("croissant")) selectedItems.add("Croissant");
            if (menuMap.get("muffin")) selectedItems.add("Muffin");
            if (menuMap.get("cookie")) selectedItems.add("Cookie");
            if (menuMap.get("brownie")) selectedItems.add("Brownie");
            if (menuMap.get("cheesecake")) selectedItems.add("Cheesecake");
        }

        if (selectedItems.isEmpty()) {
            menuItems.append("No items selected");
        } else {
            for (int i = 0; i < selectedItems.size(); i++) {
                menuItems.append("• ").append(selectedItems.get(i));
                if (i < selectedItems.size() - 1) {
                    menuItems.append("\n");
                }
            }
        }

        tvMenu.setText(menuItems.toString());

        // Back to home button
        btnBackToHome.setOnClickListener(v -> {
            Intent homeIntent = new Intent(BookingSummaryActivity.this,
                    MyReservationsActivity.class);
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(homeIntent);
            finish();
        });

        // New reservation button
        btnNewReservation.setOnClickListener(v -> {
            Intent newIntent = new Intent(BookingSummaryActivity.this,
                    ReservationFormActivity.class);
            startActivity(newIntent);
            finish();
        });
    }
}