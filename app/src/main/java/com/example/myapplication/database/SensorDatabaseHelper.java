package com.example.myapplication.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
public class SensorDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "sensor_data.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "sensor_readings";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_VALUE = "value";
    public static final String COLUMN_TIMESTAMP = "timestamp";

    public SensorDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);

        initializeIfEmpty();
    }

    // Crear la tabla
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_VALUE + " REAL, " +
                COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";
        db.execSQL(CREATE_TABLE);
    }

    // Actualizar la base de datos si cambia la versión
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Método para insertar un valor
    public void insertValue(float value) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_VALUE, value);
        db.insert(TABLE_NAME, null, cv);
        db.close();
    }

    // Método para obtener todas las lecturas
    public Cursor getAllReadings() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_TIMESTAMP + " DESC", null);
    }

    public void initializeIfEmpty() {
        SQLiteDatabase db = this.getWritableDatabase();

        // Revisar si hay registros
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NAME, null);
        if (cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            if (count == 0) {
                // Insertar registros simulados con timestamps pasados
                insertValueWithTimestamp(db, 120f, "2025-10-01 08:00:00");
                insertValueWithTimestamp(db, 2500f, "2025-10-02 08:05:00");
                insertValueWithTimestamp(db, 4800f, "2025-10-03 08:10:00");
                insertValueWithTimestamp(db, 300f, "2025-10-04 08:15:00");
                insertValueWithTimestamp(db, 4200f, "2025-10-05 08:20:00");
                insertValueWithTimestamp(db, 50f, "2025-10-06 08:25:00");
                insertValueWithTimestamp(db, 3600f, "2025-10-07 08:30:00");
                insertValueWithTimestamp(db, 150f, "2025-10-08 08:35:00");
                insertValueWithTimestamp(db, 480f, "2025-10-09 08:40:00");
                insertValueWithTimestamp(db, 5000f, "2025-10-10 08:45:00");
                insertValueWithTimestamp(db, 2700f, "2025-10-11 08:50:00");
                insertValueWithTimestamp(db, 1200f, "2025-10-12 08:55:00");
                insertValueWithTimestamp(db, 4000f, "2025-10-13 09:00:00");
                insertValueWithTimestamp(db, 90f, "2025-10-14 09:05:00");
                insertValueWithTimestamp(db, 3300f, "2025-10-15 09:10:00");
                insertValueWithTimestamp(db, 10f, "2025-10-16 09:15:00");
                insertValueWithTimestamp(db, 250f, "2025-10-17 09:20:00");
                insertValueWithTimestamp(db, 4700f, "2025-10-18 09:25:00");
                insertValueWithTimestamp(db, 800f, "2025-10-19 09:30:00");
                insertValueWithTimestamp(db, 3500f, "2025-10-20 09:35:00");
                insertValueWithTimestamp(db, 405f, "2025-10-21 08:40:00");
                insertValueWithTimestamp(db, 394f, "2025-10-22 08:45:00");
                insertValueWithTimestamp(db, 4120f, "2025-10-23 08:50:00");
                insertValueWithTimestamp(db, 275f, "2025-10-24 08:55:00");
                insertValueWithTimestamp(db, 350f, "2025-10-25 09:00:00");
                insertValueWithTimestamp(db, 4980f, "2025-10-26 09:05:00");
                insertValueWithTimestamp(db, 1500f, "2025-10-27 09:10:00");
                insertValueWithTimestamp(db, 420f, "2025-10-28 09:15:00");
                insertValueWithTimestamp(db, 3300f, "2025-10-29 09:20:00");
                insertValueWithTimestamp(db, 90f, "2025-10-30 09:25:00");
            }
        }
        cursor.close();
        db.close();
    }

    // Método auxiliar para insertar un valor con timestamp manual
    private void insertValueWithTimestamp(SQLiteDatabase db, float value, String timestamp) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_VALUE, value);
        cv.put(COLUMN_TIMESTAMP, timestamp);
        db.insert(TABLE_NAME, null, cv);
    }

}
