package com.example.myapplication.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.database.SensorDatabaseHelper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class DataUploadForegroundService extends Service {

    private static final String TAG = "DataUploadService";
    private static final String CHANNEL_ID = "ForegroundServiceChannel";
    private static final int NOTIFICATION_ID = 1;
    private volatile boolean isRunning = false;

    private SensorDatabaseHelper dbHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        dbHelper = new SensorDatabaseHelper(this);
        Log.d(TAG, "Service created");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        // Crear notificación inicial
        Notification notification = createNotification("Preparing data...");
        startForeground(NOTIFICATION_ID, notification);
        isRunning = true;

        new Thread(() -> {
            try {
                // 1️⃣ Obtener datos de la base
                ArrayList<String> dataList = getDataFromDatabase();

                // 2️⃣ Convertir a archivo CSV
                File csvFile = createCsvFile(dataList);

                // 3️⃣ Simular envío al servidor
                for (int i = 0; i < dataList.size() && isRunning; i++) {
                    // Simulación de envío
                    Thread.sleep(500); // medio segundo por registro

                    // Actualizar notificación
                    updateNotification(i + 1, dataList.size());
                }

                Log.d(TAG, "Upload complete");

            } catch (Exception e) {
                Log.e(TAG, "Error uploading data", e);
            }

            Intent finishedIntent = new Intent("UPLOAD_COMPLETE");
            LocalBroadcastManager.getInstance(this).sendBroadcast(finishedIntent);

            stopForeground(true);
            stopSelf();

        }).start();

        return START_STICKY;
    }

    private ArrayList<String> getDataFromDatabase() {
        ArrayList<String> list = new ArrayList<>();
        Cursor cursor = dbHelper.getAllReadings();

        int valueIndex = cursor.getColumnIndex(SensorDatabaseHelper.COLUMN_VALUE);
        int timestampIndex = cursor.getColumnIndex(SensorDatabaseHelper.COLUMN_TIMESTAMP);

        if (cursor.moveToFirst()) {
            do {
                float value = cursor.getFloat(valueIndex);
                String timestamp = cursor.getString(timestampIndex);
                list.add(value + "," + timestamp);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    private File createCsvFile(ArrayList<String> dataList) throws IOException {
        File file = new File(getFilesDir(), "sensor_data.csv");
        FileWriter writer = new FileWriter(file);

        // Cabecera
        writer.append("Value,Timestamp\n");

        // Datos
        for (String line : dataList) {
            writer.append(line).append("\n");
        }

        writer.flush();
        writer.close();

        Log.d(TAG, "CSV file created: " + file.getAbsolutePath());
        return file;
    }

    private Notification createNotification(String content) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(TAG)
                .setContentText(content)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentIntent(pendingIntent)
                .build();
    }

    private void updateNotification(int progress, int total) {
        if (!isRunning) return;
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(TAG)
                .setContentText("Uploading " + progress + " / " + total)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setProgress(total, progress, false)
                .build();

        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.notify(NOTIFICATION_ID, notification);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Data Upload Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isRunning = false;
        Log.d(TAG, "Service destroyed");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

