package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.SensorDatabaseHelper;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor lightSensor;
    private TextView sensorValueView;
    private TextView errorTextView;
    private TextView successTextView;

    private SensorDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new SensorDatabaseHelper(this);

        Button addRegistryButton = findViewById(R.id.addRegistryButton);
        Button viewHistoryButton = findViewById(R.id.viewHistoryButton);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }

        // == CONFIGURAR BOTONES ==
        // Agregar registro
        addRegistryButton.setOnClickListener(v -> {
            addRegistry();
        });

        // Ver historial
        viewHistoryButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // == CONFIGURAR LECTURA DE SENSOR ==
        // Inicializar lectura del sensor de luz
        sensorValueView = findViewById(R.id.sensorValueView);

        errorTextView = findViewById(R.id.errorTextView);

        successTextView = findViewById(R.id.successTextView);

        // Inicializar el SensorManager
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // Obtener el sensor de luz
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);

        if (lightSensor == null) {
            // Si no se obtiene valor del sensor, deshabilita agregar registro.
            errorTextView.setText("Sensor not available");
            errorTextView.setVisibility(View.VISIBLE);
            sensorValueView.setText("0");
            addRegistryButton.setEnabled(false);
        }
    }

    // Registrar el listener cuando la actividad está visible
    @Override
    protected void onResume() {
        super.onResume();
        if (lightSensor != null) {
            sensorManager.registerListener((SensorEventListener) this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    // Quitar el listener cuando la app se pausa
    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    // Actualizar el TextView cuando cambia el valor del sensor
    @Override
    public void onSensorChanged(SensorEvent event) {
        float value = event.values[0];
        sensorValueView.setText(""+value);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Pendiente
    }

    private void addRegistry() {
        String currentValueText = (String) sensorValueView.getText();
        try {
            float value = Float.parseFloat(currentValueText);
            dbHelper.insertValue(value);

            successTextView.setText("Registry added "+value);
            successTextView.setVisibility(View.VISIBLE);

            // Ocultar después de 3 segundos (3000 milisegundos)
            new android.os.Handler().postDelayed(
                    () -> successTextView.setVisibility(View.GONE),
                    3000
            );
        } catch (Exception e) {
            errorTextView.setText("Couldn't add registry");
            errorTextView.setVisibility(View.VISIBLE);

            // Ocultar después de 3 segundos (3000 milisegundos)
            new android.os.Handler().postDelayed(
                    () -> errorTextView.setVisibility(View.GONE),
                    3000
            );
            e.printStackTrace();
        }
    }
}