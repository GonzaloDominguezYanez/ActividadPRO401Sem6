package com.example.aplicacionsemana6;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng ubicacionActual;

    private final List<LatLng> historialUbicaciones = new ArrayList<>();
    private TextView textUltimasUbicaciones;

    private DatabaseReference databaseUbicaciones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        databaseUbicaciones = FirebaseDatabase.getInstance().getReference("ubicaciones");
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        Button buttonGuardar = findViewById(R.id.buttonGuardarUbicacion);
        textUltimasUbicaciones = findViewById(R.id.textUltimasUbicaciones);

        buttonGuardar.setOnClickListener(v -> {

            String id = databaseUbicaciones.push().getKey();
            if (id != null) {
                databaseUbicaciones.child(id).setValue(new Ubicacion(
                        ubicacionActual.latitude,
                        ubicacionActual.longitude,
                        System.currentTimeMillis()
                ));
            }
            if (ubicacionActual != null) {
                // Guardar en historial (máximo 3)
                if (historialUbicaciones.size() == 3) {
                    historialUbicaciones.remove(0);
                }
                historialUbicaciones.add(ubicacionActual);

                // Mostrar en TextView
                StringBuilder sb = new StringBuilder("Últimas ubicaciones:\n");
                for (int i = historialUbicaciones.size() - 1; i >= 0; i--) {
                    LatLng loc = historialUbicaciones.get(i);
                    sb.append(String.format(Locale.getDefault(),
                            "• Lat: %.5f, Lon: %.5f\n", loc.latitude, loc.longitude));
                }
                textUltimasUbicaciones.setText(sb.toString());
            } else {
                Toast.makeText(this, "Ubicación no disponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                ubicacionActual = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.addMarker(new MarkerOptions().position(ubicacionActual).title("Tu ubicación"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacionActual, 15));
            } else {
                Toast.makeText(this, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show();
            }
        });
    }
}