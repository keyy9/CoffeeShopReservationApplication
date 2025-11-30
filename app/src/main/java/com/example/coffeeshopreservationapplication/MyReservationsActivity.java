package com.example.coffeeshopreservationapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.Map;

public class MyReservationsActivity extends AppCompatActivity {

    private LinearLayout containerReservations;
    private CardView cardNoReservations;
    private Button btnBackToHome, btnNewReservation;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize views
        containerReservations = findViewById(R.id.containerReservations);
        cardNoReservations = findViewById(R.id.tvNoReservations);
        btnBackToHome = findViewById(R.id.btnBackToHome);
        btnNewReservation = findViewById(R.id.btnNewReservation);

        // Load reservations
        loadMyReservations();

        // Button listeners
        btnBackToHome.setOnClickListener(v -> {
            Intent intent = new Intent(MyReservationsActivity.this, ReservationFormActivity.class);
            startActivity(intent);
            finish();
        });

        btnNewReservation.setOnClickListener(v -> {
            Intent intent = new Intent(MyReservationsActivity.this, ReservationFormActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadMyReservations() {
        String userId = mAuth.getCurrentUser().getUid();

        db.collection("reservations")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        // No reservations found
                        cardNoReservations.setVisibility(View.VISIBLE);
                        containerReservations.setVisibility(View.GONE);
                    } else {
                        // Has reservations
                        cardNoReservations.setVisibility(View.GONE);
                        containerReservations.setVisibility(View.VISIBLE);
                        containerReservations.removeAllViews();

                        // Add each reservation as a card
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            addReservationCard(document);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MyReservationsActivity.this,
                            "Error loading reservations: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void addReservationCard(QueryDocumentSnapshot document) {
        // Get data
        String name = document.getString("name");
        String phone = document.getString("phoneNumber");
        String table = document.getString("tableNumber");
        String date = document.getString("date");
        String time = document.getString("time");
        Map<String, Object> menu = (Map<String, Object>) document.get("menu");

        // Create card view programmatically
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 32);
        cardView.setLayoutParams(cardParams);
        cardView.setCardElevation(8);
        cardView.setRadius(24);
        cardView.setContentPadding(40, 40, 40, 40);

        // Create inner layout
        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.VERTICAL);
        innerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // Title
        TextView tvTitle = new TextView(this);
        tvTitle.setText("🎫 Booking Confirmation");
        tvTitle.setTextSize(18);
        tvTitle.setTextColor(0xFF4A2C2A);
        tvTitle.setPadding(0, 0, 0, 32);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        innerLayout.addView(tvTitle);

        // Details
        addDetailRow(innerLayout, "👤 Name:", name);
        addDetailRow(innerLayout, "📱 Phone:", phone);
        addDetailRow(innerLayout, "🪑 Table:", "Table " + table);
        addDetailRow(innerLayout, "📅 Date:", date);
        addDetailRow(innerLayout, "🕐 Time:", time);

        // Menu items
        if (menu != null) {
            StringBuilder menuText = new StringBuilder("Menu:\n");
            for (Map.Entry<String, Object> entry : menu.entrySet()) {
                if (entry.getValue() instanceof Boolean && (Boolean) entry.getValue()) {
                    String itemName = entry.getKey().substring(0, 1).toUpperCase() +
                            entry.getKey().substring(1);
                    menuText.append("• ").append(itemName).append("\n");
                }
            }

            TextView tvMenu = new TextView(this);
            tvMenu.setText(menuText.toString());
            tvMenu.setTextSize(14);
            tvMenu.setTextColor(0xFF424242);
            tvMenu.setPadding(0, 16, 0, 0);
            innerLayout.addView(tvMenu);
        }

        // Status badge
        TextView tvStatus = new TextView(this);
        tvStatus.setText("✅ Confirmed");
        tvStatus.setTextSize(14);
        tvStatus.setTextColor(0xFF4CAF50);
        tvStatus.setPadding(0, 16, 0, 0);
        tvStatus.setTypeface(null, android.graphics.Typeface.BOLD);
        innerLayout.addView(tvStatus);

        cardView.addView(innerLayout);
        containerReservations.addView(cardView);
    }

    private void addDetailRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        row.setPadding(0, 8, 0, 8);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(14);
        tvLabel.setTextColor(0xFF757575);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        ));
        row.addView(tvLabel);

        TextView tvValue = new TextView(this);
        tvValue.setText(value);
        tvValue.setTextSize(14);
        tvValue.setTextColor(0xFF424242);
        tvValue.setTypeface(null, android.graphics.Typeface.BOLD);
        tvValue.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.5f
        ));
        row.addView(tvValue);

        parent.addView(row);
    }
}