package com.example.coffeeshopreservationapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class ReservationFormActivity extends AppCompatActivity {

    private EditText etFullName, etPhoneNumber;
    private Spinner spinnerTable, spinnerDate, spinnerTime;
    private Button btnNextToMenu, btnLogout, btnViewReservations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_form);

        // Initialize views
        etFullName = findViewById(R.id.etFullName);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        spinnerTable = findViewById(R.id.spinnerTable);
        spinnerDate = findViewById(R.id.spinnerDate);
        spinnerTime = findViewById(R.id.spinnerTime);
        btnNextToMenu = findViewById(R.id.btnNextToMenu);
        btnLogout = findViewById(R.id.btnLogout);
        btnViewReservations = findViewById(R.id.btnViewReservations);

        // Setup spinners
        setupSpinners();

        // Next button click
        btnNextToMenu.setOnClickListener(v -> validateAndProceed());

        // Logout button
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(ReservationFormActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        // View Reservations button
        btnViewReservations.setOnClickListener(v -> {
            Intent intent = new Intent(ReservationFormActivity.this, MyReservationsActivity.class);
            startActivity(intent);
        });
    }

    private void setupSpinners() {
        // Table numbers (1-15)
        String[] tables = new String[15];
        for (int i = 0; i < 15; i++) {
            tables[i] = "Table " + (i + 1);
        }
        ArrayAdapter<String> tableAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, tables);
        spinnerTable.setAdapter(tableAdapter);

        // Dates (next 7 days)
        String[] dates = {
                "2025-11-23", "2025-11-24", "2025-11-25", "2025-11-26",
                "2025-11-27", "2025-11-28", "2025-11-29"
        };
        ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, dates);
        spinnerDate.setAdapter(dateAdapter);

        // Time slots
        String[] times = {
                "08:00", "09:00", "10:00", "11:00", "12:00", "13:00",
                "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00"
        };
        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, times);
        spinnerTime.setAdapter(timeAdapter);
    }

    private void validateAndProceed() {
        String fullName = etFullName.getText().toString().trim();
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        String table = spinnerTable.getSelectedItem().toString();
        String date = spinnerDate.getSelectedItem().toString();
        String time = spinnerTime.getSelectedItem().toString();

        // Validation
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(phoneNumber)) {
            etPhoneNumber.setError("Phone number is required");
            return;
        }

        if (phoneNumber.length() < 10) {
            etPhoneNumber.setError("Enter a valid phone number");
            return;
        }

        // Pass data to MenuSelectionActivity
        Intent intent = new Intent(ReservationFormActivity.this, MenuSelectionActivity.class);
        intent.putExtra("fullName", fullName);
        intent.putExtra("phoneNumber", phoneNumber);
        intent.putExtra("table", table);
        intent.putExtra("date", date);
        intent.putExtra("time", time);
        startActivity(intent);
    }
}