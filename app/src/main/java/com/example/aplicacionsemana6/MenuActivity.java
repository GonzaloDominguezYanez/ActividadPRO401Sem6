package com.example.aplicacionsemana6;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    Button buttonDespacho, buttonUbicacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        buttonDespacho = findViewById(R.id.buttonDespacho);
        buttonUbicacion = findViewById(R.id.buttonUbicacion);

        buttonDespacho.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, DeliveryActivity.class);
            startActivity(intent);
        });

        buttonUbicacion.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, MapsActivity.class);
            startActivity(intent);
        });
    }
}