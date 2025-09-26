package com.example.aplicacionsemana6;

public class Ubicacion {
    public double latitud;
    public double longitud;
    public long timestamp;

    public Ubicacion() {} // Requerido por Firebase

    public Ubicacion(double latitud, double longitud, long timestamp) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.timestamp = timestamp;
    }
}
