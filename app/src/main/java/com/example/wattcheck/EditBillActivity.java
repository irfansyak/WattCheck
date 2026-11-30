package com.example.wattcheck;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class EditBillActivity extends AppCompatActivity {

    // Declare components
    Spinner spinnerMonth;
    EditText editUnit;
    SeekBar seekRebate;
    TextView textRebate, textTotal, textFinal;
    Button btnCalculate, btnUpdate, btnBack;

    DataHelper dbHelper;
    protected Cursor cursor;

    int billId;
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
        setContentView(R.layout.activity_edit_bill);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Access database
        dbHelper = new DataHelper(this);

        // Connect Java with XML
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnit = findViewById(R.id.editUnit);
        seekRebate = findViewById(R.id.seekRebate);
        textRebate = findViewById(R.id.textRebate);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnBack = findViewById(R.id.btnBack);

        // Display months in Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months);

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

        // Get selected bill ID
        billId = getIntent().getIntExtra("id", -1);

        // Retrieve existing bill information
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        cursor = db.rawQuery(
                "SELECT * FROM electricity_bill WHERE id = ?",
                new String[]{String.valueOf(billId)});

        if (cursor.moveToFirst()) {

            String month = cursor.getString(1);

            spinnerMonth.setSelection(adapter.getPosition(month));

            editUnit.setText(cursor.getString(2));

            seekRebate.setProgress(cursor.getInt(3));

            textRebate.setText(
                    "Rebate: " + cursor.getInt(3) + "%");

            totalCharges = cursor.getDouble(4);
            finalCost = cursor.getDouble(5);

            textTotal.setText(String.format(
                    Locale.US, "RM %.2f", totalCharges));

            textFinal.setText(String.format(
                    Locale.US, "RM %.2f", finalCost));

        } else {
            cursor.close();

            Toast.makeText(this, "Bill not found",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        cursor.close();

        // Calculate button
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });

        // Update button
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateBill();
            }
        });

        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // Electricity bill calculation
    public boolean calculateBill() {

        String input = editUnit.getText().toString().trim();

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

        if (unit < 1 || unit > 1000) {
            editUnit.setError("Unit must be between 1 and 1000");
            return false;
        }

        editUnit.setError(null);

        int rebate = seekRebate.getProgress();

        if (unit <= 200) {
            totalCharges = unit * 0.218;
        }

        else if (unit <= 300) {
            totalCharges = (200 * 0.218)
                    + ((unit - 200) * 0.334);
        }

        else if (unit <= 600) {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((unit - 300) * 0.516);
        }

        else {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((unit - 600) * 0.546);
        }

        finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        textTotal.setText(String.format(
                Locale.US, "RM %.2f", totalCharges));

        textFinal.setText(String.format(
                Locale.US, "RM %.2f", finalCost));

        return true;
    }

    // Update existing bill
    public void updateBill() {

        if (!calculateBill()) {
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int unit = Integer.parseInt(editUnit.getText().toString().trim());
        int rebate = seekRebate.getProgress();

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL("UPDATE electricity_bill SET " +
                        "month = ?, unit = ?, rebate = ?, " +
                        "total_charges = ?, final_cost = ? " +
                        "WHERE id = ?",
                new Object[]{month, unit, rebate,
                        totalCharges, finalCost, billId});

        Toast.makeText(getApplicationContext(),
                "Bill Successfully Updated",
                Toast.LENGTH_SHORT).show();

        finish();
    }
}
