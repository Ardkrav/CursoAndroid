package com.example.myapplication;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.myapplication.database.SensorDatabaseHelper;
import com.example.myapplication.services.DataUploadForegroundService;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private Button returnButton;
    private Button sendButton;
    private Button clearButton;

    private ListView historyListView;

    private SensorDatabaseHelper dbHelper;

    private ArrayList<String> listItems;

    private boolean isServiceRunning = false;

    private final BroadcastReceiver uploadCompleteReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            sendButton.setText("▶ Send");

            returnButton.setEnabled(true);
            clearButton.setEnabled(true);
            isServiceRunning = false;
            Log.i("Send()", "Servicio finalizado, botón reactivado");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.history_activity);

        dbHelper = new SensorDatabaseHelper(this);

        // == CONFIGURAR BOTONES ==
        sendButton = findViewById(R.id.sendButton);
        returnButton = findViewById(R.id.returnButton);
        clearButton = findViewById(R.id.clearButton);

        // Enviar información
        sendButton.setOnClickListener(v -> {
            send();
        });

        // Volver a la actividad principal
        returnButton.setOnClickListener(v -> {
            Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
            startActivity(intent);
        });

        clearButton.setOnClickListener(v -> {
            clearHistory();
        });

        // == MOSTRAR HISTORIAL ==
        historyListView = findViewById(R.id.historyListView);

        loadHistory();
    }

    private void loadHistory() {
        Cursor cursor = dbHelper.getAllReadings();
        listItems = new ArrayList<>();

        TextView noDataTextView = findViewById(R.id.noDataTextView);
        noDataTextView.setVisibility(View.GONE);

        int valueIndex = cursor.getColumnIndex(SensorDatabaseHelper.COLUMN_VALUE);
        int timestampIndex = cursor.getColumnIndex(SensorDatabaseHelper.COLUMN_TIMESTAMP);

        if (valueIndex == -1 || timestampIndex == -1) {
            // Algo salió mal con la base de datos
            listItems.add("Error de base de datos");
            cursor.close();
            return;
        }

        if (cursor.moveToFirst()) {
            do {
                float value = cursor.getFloat(valueIndex);
                String timestamp = cursor.getString(timestampIndex);
                listItems.add("Value: " + value + " | " + timestamp);
            } while (cursor.moveToNext());
            clearButton.setEnabled(true);
            sendButton.setEnabled(true);
        } else {
            noDataTextView.setVisibility(View.VISIBLE);
            clearButton.setEnabled(false);
            sendButton.setEnabled(false);
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listItems
        );

        historyListView.setAdapter(adapter);
    }

    private void clearHistory() {
        // Crear el AlertDialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirm ")
                .setMessage("Clear history?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.delete(SensorDatabaseHelper.TABLE_NAME, null, null);
                    db.close();

                    loadHistory();

                    dialog.dismiss();
                })
                .setNegativeButton("No", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setCancelable(false)
                .show();
    }

    private void send() {
        if (!isServiceRunning) {
            // ===== Iniciar servicio =====
            if (listItems == null || listItems.isEmpty()) {
                Log.w("Send()", "No data");
                return;
            }

            sendButton.setText("■ Stop"); // Cambiar texto
            returnButton.setEnabled(false);
            clearButton.setEnabled(false);
            Log.i("Send()", "Sending data...");

            Intent serviceIntent = new Intent(this, DataUploadForegroundService.class);
            serviceIntent.putStringArrayListExtra("data_list", listItems);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }

            isServiceRunning = true;

        } else {
            // ===== Detener servicio =====
            Intent serviceIntent = new Intent(this, DataUploadForegroundService.class);
            stopService(serviceIntent);

            sendButton.setText("▶ Send"); // Restaurar texto
            returnButton.setEnabled(true); // Restaurar botón
            clearButton.setEnabled(true);
            isServiceRunning = false;
            Log.i("Send()", "Service stopped by user");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        LocalBroadcastManager.getInstance(this).registerReceiver(
                uploadCompleteReceiver,
                new IntentFilter("UPLOAD_COMPLETE")
        );
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(uploadCompleteReceiver);
    }

}
