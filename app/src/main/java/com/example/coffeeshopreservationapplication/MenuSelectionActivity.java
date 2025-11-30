package com.example.coffeeshopreservationapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class MenuSelectionActivity extends AppCompatActivity {

    private CheckBox cbEspresso, cbLatte, cbCappuccino, cbMocha, cbAmericano;
    private CheckBox cbCroissant, cbMuffin, cbCookie, cbBrownie, cbCheesecake;
    private Button btnSubmitReservation;

    private String fullName, phoneNumber, table, date, time;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_selection);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Get data from previous activity
        Intent intent = getIntent();
        fullName = intent.getStringExtra("fullName");
        phoneNumber = intent.getStringExtra("phoneNumber");
        table = intent.getStringExtra("table");
        date = intent.getStringExtra("date");
        time = intent.getStringExtra("time");

        // Initialize views - Coffee
        cbEspresso = findViewById(R.id.cbEspresso);
        cbLatte = findViewById(R.id.cbLatte);
        cbCappuccino = findViewById(R.id.cbCappuccino);
        cbMocha = findViewById(R.id.cbMocha);
        cbAmericano = findViewById(R.id.cbAmericano);

        // Initialize views - Pastries
        cbCroissant = findViewById(R.id.cbCroissant);
        cbMuffin = findViewById(R.id.cbMuffin);
        cbCookie = findViewById(R.id.cbCookie);
        cbBrownie = findViewById(R.id.cbBrownie);
        cbCheesecake = findViewById(R.id.cbCheesecake);

        btnSubmitReservation = findViewById(R.id.btnSubmitReservation);

        // Submit button
        btnSubmitReservation.setOnClickListener(v -> checkAvailabilityAndSubmit());
    }

    private void checkAvailabilityAndSubmit() {
        // Extract table number from "Table X" format
        String tableNumber = table.replace("Table ", "");

        // Check if table is already booked for this date and time
        db.collection("reservations")
                .whereEqualTo("tableNumber", tableNumber)
                .whereEqualTo("date", date)
                .whereEqualTo("time", time)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            // Table is available, proceed with booking
                            submitReservation();
                        } else {
                            // Table is already booked
                            Toast.makeText(MenuSelectionActivity.this,
                                    "Table already booked for this slot. Please choose another time or table.",
                                    Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(MenuSelectionActivity.this,
                                "Error checking availability: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void submitReservation() {
        // Collect menu selections
        Map<String, Boolean> menu = new HashMap<>();
        menu.put("espresso", cbEspresso.isChecked());
        menu.put("latte", cbLatte.isChecked());
        menu.put("cappuccino", cbCappuccino.isChecked());
        menu.put("mocha", cbMocha.isChecked());
        menu.put("americano", cbAmericano.isChecked());
        menu.put("croissant", cbCroissant.isChecked());
        menu.put("muffin", cbMuffin.isChecked());
        menu.put("cookie", cbCookie.isChecked());
        menu.put("brownie", cbBrownie.isChecked());
        menu.put("cheesecake", cbCheesecake.isChecked());

        // Create reservation object
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("name", fullName);
        reservation.put("phoneNumber", phoneNumber);
        reservation.put("tableNumber", table.replace("Table ", ""));
        reservation.put("date", date);
        reservation.put("time", time);
        reservation.put("menu", menu);
        reservation.put("userId", mAuth.getCurrentUser().getUid());
        reservation.put("timestamp", System.currentTimeMillis());

        // Save to Firestore
        db.collection("reservations")
                .add(reservation)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(MenuSelectionActivity.this,
                            "Reservation successful!", Toast.LENGTH_SHORT).show();

                    // Navigate to summary
                    Intent intent = new Intent(MenuSelectionActivity.this,
                            BookingSummaryActivity.class);
                    intent.putExtra("fullName", fullName);
                    intent.putExtra("phoneNumber", phoneNumber);
                    intent.putExtra("table", table);
                    intent.putExtra("date", date);
                    intent.putExtra("time", time);
                    intent.putExtra("menuMap", (HashMap<String, Boolean>) menu);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MenuSelectionActivity.this,
                            "Error saving reservation: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}