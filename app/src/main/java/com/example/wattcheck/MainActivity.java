
package com.example.wattcheck;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.database.sqlite.SQLiteDatabase;
import android.widget.Toast;

import java.util.Locale;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    // Declare components
    Spinner spinnerMonth;
    EditText editUnit;
    SeekBar seekRebate;
    TextView textRebate, textTotal, textFinal;
    Button btnCalculate, btnSave, btnHistory, btnAbout;
    DataHelper dbHelper;

    double totalCharges, finalCost;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        // Connect Java with XML
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnit = findViewById(R.id.editUnit);
        seekRebate = findViewById(R.id.seekRebate);
        textRebate = findViewById(R.id.textRebate);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);
        dbHelper = new DataHelper(this);
        dbHelper.getWritableDatabase();

        // Display months in Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(adapter);

        // Display rebate percentage
        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        textRebate.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate button
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });

// Save Bill button
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBill();
            }
        });

        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        HistoryActivity.class);

                startActivity(intent);
            }
        });

        // About button
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        AboutActivity.class);

                startActivity(intent);
            }
        });
    }

    // Electricity bill calculation
    public boolean calculateBill() {

        String input = editUnit.getText().toString().trim();

        // Check empty input
        if (input.isEmpty()) {
            editUnit.setError("Please enter electricity usage");
            return false;
        }

        int unit;

        try {
            unit = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editUnit.setError("Please enter a valid unit");
            return false;
        }

        // Check minimum and maximum unit
        if (unit < 1 || unit > 1000) {
            editUnit.setError("Unit must be between 1 and 1000");
            return false;
        }

        editUnit.setError(null);

        int rebate = seekRebate.getProgress();


        // Block 1
        if (unit <= 200) {
            totalCharges = unit * 0.218;
        }

        // Block 2
        else if (unit <= 300) {
            totalCharges = (200 * 0.218)
                    + ((unit - 200) * 0.334);
        }

        // Block 3
        else if (unit <= 600) {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((unit - 300) * 0.516);
        }

        // Block 4
        else {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((unit - 600) * 0.546);
        }

        // Calculate final cost after rebate
        finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        // Display results
        textTotal.setText(String.format(
                Locale.US, "RM %.2f", totalCharges));

        textFinal.setText(String.format(
                Locale.US, "RM %.2f", finalCost));

        return true;
    }


    public void saveBill() {

        // Validate input and calculate bill
        if (!calculateBill()) {
            return;
        }

        // Get input values
        String month = spinnerMonth.getSelectedItem().toString();
        int unit = Integer.parseInt(editUnit.getText().toString().trim());
        int rebate = seekRebate.getProgress();

        // Access database
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Insert data into database
        db.execSQL("INSERT INTO electricity_bill " +
                        "(month, unit, rebate, total_charges, final_cost) " +
                        "VALUES (?, ?, ?, ?, ?)",
                new Object[]{month, unit, rebate, totalCharges, finalCost});

        // Display success message
        Toast.makeText(getApplicationContext(),
                "Bill Successfully Saved",
                Toast.LENGTH_SHORT).show();
    }

}
