package com.example.individualassignment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.individualassignment.R;
import com.example.individualassignment.database.DatabaseHelper;
import com.example.individualassignment.utils.TariffCalculator;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebateVal, tvResultTotalCharges, tvResultFinalCost;
    private LinearLayout layoutOutput;
    private DatabaseHelper dbHelper;

    private final String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        if (getSupportActionBar() != null) getSupportActionBar().setTitle(R.string.title_calculator);

        dbHelper = new DatabaseHelper(this);
        initializeViews();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.custom_spinner_item, months);
        adapter.setDropDownViewResource(R.layout.custom_spinner_item);
        spinnerMonth.setAdapter(adapter);

        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateVal.setText(progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        findViewById(R.id.btnCalculate).setOnClickListener(v -> processCalculation());
        findViewById(R.id.btnGoToHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnGoToAbout).setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));
    }

    private void initializeViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebateVal = findViewById(R.id.tvRebateVal);
        tvResultTotalCharges = findViewById(R.id.tvResultTotalCharges);
        tvResultFinalCost = findViewById(R.id.tvResultFinalCost);
        layoutOutput = findViewById(R.id.layoutOutput);
    }

    private void processCalculation() {
        String unitsStr = etUnits.getText().toString().trim();

        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter consumption units");
            return;
        }

        double units = Double.parseDouble(unitsStr);
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must range cleanly between 1 and 1000");
            return;
        }

        String selectedMonth = spinnerMonth.getSelectedItem().toString();
        double rebate = sbRebate.getProgress();

        double totalCharges = TariffCalculator.calculateTotalCharges(units);
        double finalCost = TariffCalculator.calculateFinalCost(totalCharges, rebate);

        tvResultTotalCharges.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
        tvResultFinalCost.setText(String.format(Locale.getDefault(), "Final Cost (After Rebate): RM %.2f", finalCost));
        layoutOutput.setVisibility(View.VISIBLE);

        boolean isSaved = dbHelper.insertData(selectedMonth, units, totalCharges, rebate, finalCost);
        if (isSaved) {
            Toast.makeText(MainActivity.this, "Calculation successfully logged locally!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(MainActivity.this, "Database entry error occurred.", Toast.LENGTH_SHORT).show();
        }
    }
}