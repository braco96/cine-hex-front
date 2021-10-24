package com.braco96.cine.domain.model;

import java.util.Objects;
import java.util.UUID;

public class Sesion {
    private final String id;
    private final Pelicula pelicula;
    private final int capacidad;
    private int entradasVendidas;
    private final double precio;

    public Sesion(String id, Pelicula pelicula, int capacidad, int entradasVendidas, double precio) {
        this.id = id == null ? UUID.randomUUID().toString() : id;
        this.pelicula = Objects.requireNonNull(pelicula);
        this.capacidad = capacidad;
        this.entradasVendidas = entradasVendidas;
        this.precio = precio;
    }

    public String getId() { return id; }
    public Pelicula getPelicula() { return pelicula; }
    public int getCapacidad() { return capacidad; }
    public int getEntradasVendidas() { return entradasVendidas; }
    public double getPrecio() { return precio; }

    public int plazasLibres() {
        return capacidad - entradasVendidas;
    }

    public void venderEntradas(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("cantidad debe ser > 0");
        if (cantidad > plazasLibres()) throw new IllegalStateException("No hay suficientes plazas");
        entradasVendidas += cantidad;
    }
}
