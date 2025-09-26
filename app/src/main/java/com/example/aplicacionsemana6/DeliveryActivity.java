package com.example.aplicacionsemana6;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import java.util.Locale;

public class DeliveryActivity extends AppCompatActivity {

    EditText editTextMonto;
    Button buttonCalcular;
    TextView textResultado;
    FusedLocationProviderClient fusedLocationClient;

    // Coordenadas de Plaza de Armas de Villa Alemana
    final double latBodega = -33.0425;
    final double lonBodega = -71.3656;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery);

        editTextMonto = findViewById(R.id.editTextMonto);
        buttonCalcular = findViewById(R.id.buttonCalcular);
        textResultado = findViewById(R.id.textResultado);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        buttonCalcular.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
                return;
            }

            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    double latUsuario = location.getLatitude();
                    double lonUsuario = location.getLongitude();

                    double distanciaKm = calcularDistancia(latUsuario, lonUsuario, latBodega, lonBodega);

                    String montoStr = editTextMonto.getText().toString().trim();
                    if (montoStr.isEmpty()) {
                        Toast.makeText(this, "Ingresa el monto de la compra", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double montoCompra = Double.parseDouble(montoStr);
                    double costoDespacho = calcularDespacho(montoCompra, distanciaKm);

                    String resultado = String.format(Locale.getDefault(),
                            "Distancia: %.2f km\nCosto del despacho: $%,.0f",
                            distanciaKm, costoDespacho);

                    textResultado.setText(resultado);
                } else {
                    Toast.makeText(this, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private double calcularDistancia(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // Radio de la Tierra en km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private double calcularDespacho(double monto, double distanciaKm) {
        if (monto >= 50000 && distanciaKm <= 20) {
            return 0;
        } else if (monto >= 25000) {
            return distanciaKm * 150;
        } else {
            return distanciaKm * 300;
        }
    }
}