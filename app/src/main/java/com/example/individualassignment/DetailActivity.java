package com.example.individualassignment.ui;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.individualassignment.R;
import com.example.individualassignment.database.DatabaseHelper;
import com.example.individualassignment.utils.TariffCalculator;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private String recordId;
    private TextView detMonth, detUnits, detTotalCharges, detRebate, detFinalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        if (getSupportActionBar() != null) getSupportActionBar().setTitle(R.string.title_detail);

        dbHelper = new DatabaseHelper(this);
        recordId = getIntent().getStringExtra("RECORD_ID");

        detMonth = findViewById(R.id.detMonth);
        detUnits = findViewById(R.id.detUnits);
        detTotalCharges = findViewById(R.id.detTotalCharges);
        detRebate = findViewById(R.id.detRebate);
        detFinalCost = findViewById(R.id.detFinalCost);

        if (recordId == null || recordId.isEmpty()) {
            Toast.makeText(this, "Error: Invalid Record Data ID.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateDetails();

        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDeletion());
        findViewById(R.id.btnEdit).setOnClickListener(v -> triggerEditDialog());
    }

    private void populateDetails() {
        Cursor cursor = dbHelper.getDataById(recordId);
        if (cursor != null && cursor.moveToFirst()) {
            detMonth.setText("Month: " + cursor.getString(1));
            detUnits.setText(String.format(Locale.getDefault(), "Usage Volume: %.1f kWh", cursor.getDouble(2)));
            detTotalCharges.setText(String.format(Locale.getDefault(), "Base Charges: RM %.2f", cursor.getDouble(3)));
            detRebate.setText(String.format(Locale.getDefault(), "Deducted Rebate: %.0f%%", cursor.getDouble(4)));
            detFinalCost.setText(String.format(Locale.getDefault(), "Final Balance: RM %.2f", cursor.getDouble(5)));
            cursor.close();
        } else {
            Toast.makeText(this, "Failed to retrieve details from local database.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void triggerEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modify Consumption Units");

        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String updatedUnitsStr = input.getText().toString().trim();
            if (!updatedUnitsStr.isEmpty()) {
                double updatedUnits = Double.parseDouble(updatedUnitsStr);
                if (updatedUnits < 1 || updatedUnits > 1000) {
                    Toast.makeText(this, "Valid threshold ranges between 1 and 1000.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Cursor cursor = dbHelper.getDataById(recordId);
                if (cursor != null && cursor.moveToFirst()) {
                    String month = cursor.getString(1);
                    double rebate = cursor.getDouble(4);
                    cursor.close();

                    double newCharges = TariffCalculator.calculateTotalCharges(updatedUnits);
                    double newFinalCost = TariffCalculator.calculateFinalCost(newCharges, rebate);

                    dbHelper.updateData(recordId, month, updatedUnits, newCharges, rebate, newFinalCost);
                    Toast.makeText(this, "Record revised successfully.", Toast.LENGTH_SHORT).show();
                    populateDetails();
                }
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void confirmDeletion() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Deletion")
                .setMessage("Are you certain you want to erase this database record permanently?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteData(recordId);
                    Toast.makeText(this, "Record successfully erased.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}