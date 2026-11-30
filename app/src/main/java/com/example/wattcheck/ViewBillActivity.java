package com.example.wattcheck;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class ViewBillActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;

    TextView textViewMonth, textViewUnit, textViewRebate;
    TextView textViewTotal, textViewFinal;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bill);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    int padding = (int) (24 *
                            getResources().getDisplayMetrics().density);

                    v.setPadding(systemBars.left + padding,
                            systemBars.top + padding,
                            systemBars.right + padding,
                            systemBars.bottom + padding);

                    return insets;
                });

        // Access database
        dbHelper = new DataHelper(this);

        // Connect Java with XML
        textViewMonth = findViewById(R.id.textViewMonth);
        textViewUnit = findViewById(R.id.textViewUnit);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewFinal = findViewById(R.id.textViewFinal);
        btnBack = findViewById(R.id.btnBack);

        // Get selected bill ID
        int id = getIntent().getIntExtra("id", -1);

        // Retrieve selected record
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        cursor = db.rawQuery(
                "SELECT * FROM electricity_bill WHERE id = ?",
                new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {

            textViewMonth.setText(
                    "Month: " + cursor.getString(1));

            textViewUnit.setText(
                    "Electricity Usage: " +
                            cursor.getInt(2) + " kWh");

            textViewRebate.setText(
                    "Rebate: " + cursor.getInt(3) + "%");

            textViewTotal.setText(String.format(
                    Locale.US, "RM %.2f", cursor.getDouble(4)));

            textViewFinal.setText(String.format(
                    Locale.US, "RM %.2f", cursor.getDouble(5)));

        } else {
            cursor.close();

            Toast.makeText(this, "Bill not found",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        cursor.close();

        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
