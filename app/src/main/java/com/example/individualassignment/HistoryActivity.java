package com.example.individualassignment.ui;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.individualassignment.R;
import com.example.individualassignment.database.DatabaseHelper;
import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper dbHelper;
    private ArrayList<String> idList;
    private ArrayList<String> monthList;
    private ArrayList<Double> costList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(R.string.title_history);

        listView = findViewById(R.id.listViewBills);
        dbHelper = new DatabaseHelper(this);
        loadHistoryList();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("RECORD_ID", idList.get(position));
            startActivity(intent);
        });

        View rootView = findViewById(android.R.id.content);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            androidx.core.graphics.Insets systemBars = windowInsets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        if (getSupportActionBar() != null) getSupportActionBar().setTitle(R.string.title_history);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistoryList();
    }

    private void loadHistoryList() {
        idList = new ArrayList<>();
        monthList = new ArrayList<>();
        costList = new ArrayList<>();

        Cursor cursor = dbHelper.getAllData();
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No records found.", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                idList.add(cursor.getString(0));       // Index 0 must be ID primary key
                monthList.add(cursor.getString(1));    // Index 1 must be Month column
                costList.add(cursor.getDouble(5));     // Index 5 must be Final Cost column
            }
        }
        cursor.close();

        BillAdapter adapter = new BillAdapter(this, monthList, costList);
        listView.setAdapter(adapter);
    }

    private static class BillAdapter extends ArrayAdapter<String> {
        private final Context context;
        private final ArrayList<String> months;
        private final ArrayList<Double> costs;

        public BillAdapter(Context context, ArrayList<String> months, ArrayList<Double> costs) {
            super(context, R.layout.list_item_bill, months);
            this.context = context;
            this.months = months;
            this.costs = costs;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.list_item_bill, parent, false);
            }
            TextView tvMonth = convertView.findViewById(R.id.tvListMonth);
            TextView tvCost = convertView.findViewById(R.id.tvListFinalCost);

            tvMonth.setText(months.get(position));
            tvCost.setText(String.format(Locale.getDefault(), "RM %.2f", costs.get(position)));
            return convertView;
        }
    }
}