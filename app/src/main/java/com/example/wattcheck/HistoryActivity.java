package com.example.wattcheck;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Locale;
import android.content.Intent;
import android.content.DialogInterface;
import android.widget.AdapterView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

public class HistoryActivity extends AppCompatActivity {

    // Declare components
    String[] records;
    int[] billIds;

    ListView listViewHistory;
    TextView textEmpty;
    Button btnBack;

    protected Cursor cursor;
    DataHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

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

        // Connect Java with XML
        listViewHistory = findViewById(R.id.listViewHistory);
        textEmpty = findViewById(R.id.textEmpty);
        btnBack = findViewById(R.id.btnBack);

        // Access database
        dbHelper = new DataHelper(this);

        // Display message if list is empty
        listViewHistory.setEmptyView(textEmpty);

        // Display saved records
        RefreshList();

        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // Retrieve and display records
    public void RefreshList() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        cursor = db.rawQuery(
                "SELECT * FROM electricity_bill ORDER BY id DESC",
                null);

        records = new String[cursor.getCount()];
        billIds = new int[cursor.getCount()];

        cursor.moveToFirst();

        for (int i = 0; i < cursor.getCount(); i++) {

            cursor.moveToPosition(i);

            billIds[i] = cursor.getInt(0);

            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(5);

            records[i] = month + " - " +
                    String.format(Locale.US, "RM %.2f", finalCost);
        }

        cursor.close();

        listViewHistory.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                records));

        listViewHistory.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {

                    @Override
                    public void onItemClick(AdapterView<?> parent,
                                            View view, int position, long id) {

                        final int selection = billIds[position];

                        final CharSequence[] dialogitem = {
                                "View Bill",
                                "Edit Bill",
                                "Delete Bill"
                        };

                        AlertDialog.Builder builder =
                                new AlertDialog.Builder(HistoryActivity.this);

                        builder.setTitle("Select Option");

                        builder.setItems(dialogitem,
                                new DialogInterface.OnClickListener() {

                                    @Override
                                    public void onClick(DialogInterface dialog, int item) {

                                        switch (item) {

                                            case 0:
                                                Intent i = new Intent(
                                                        getApplicationContext(),
                                                        ViewBillActivity.class);

                                                i.putExtra("id", selection);
                                                startActivity(i);
                                                break;

                                            case 1:
                                                Intent in = new Intent(
                                                        getApplicationContext(),
                                                        EditBillActivity.class);

                                                in.putExtra("id", selection);
                                                startActivity(in);
                                                break;

                                            case 2:
                                                AlertDialog.Builder deleteDialog =
                                                        new AlertDialog.Builder(HistoryActivity.this);

                                                deleteDialog.setTitle("Delete Bill");

                                                deleteDialog.setMessage(
                                                        "Are you sure you want to delete this bill?");

                                                deleteDialog.setPositiveButton("Yes",
                                                        new DialogInterface.OnClickListener() {

                                                            @Override
                                                            public void onClick(DialogInterface dialog, int which) {

                                                                SQLiteDatabase db = dbHelper.getWritableDatabase();

                                                                db.execSQL("DELETE FROM electricity_bill WHERE id = ?",
                                                                        new Object[]{selection});

                                                                Toast.makeText(getApplicationContext(),
                                                                        "Bill Successfully Deleted",
                                                                        Toast.LENGTH_SHORT).show();

                                                                RefreshList();
                                                            }
                                                        });

                                                deleteDialog.setNegativeButton("Cancel", null);

                                                deleteDialog.show();
                                                break;
                                        }
                                    }
                                });

                        builder.setNegativeButton("Cancel", null);
                        builder.create().show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }
}
