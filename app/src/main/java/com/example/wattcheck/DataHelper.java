
package com.example.wattcheck;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DataHelper extends SQLiteOpenHelper {

    // Database Name
    private static final String DATABASE_NAME = "wattcheck.db";

    // Database Version
    private static final int DATABASE_VERSION = 1;

    // Create Constructor for DataHelper
    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create Table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE electricity_bill (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT NOT NULL, " +
                "unit INTEGER NOT NULL, " +
                "rebate INTEGER NOT NULL, " +
                "total_charges REAL NOT NULL, " +
                "final_cost REAL NOT NULL);";

        Log.d("Data", "onCreate: " + sql);

        db.execSQL(sql);
    }

    // Upgrade Database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
}

