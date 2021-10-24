package com.braco96.cine.domain.model;

import java.util.UUID;

public class Entrada {
    private final String id;
    private final String sesionId;
    private final int numero;
    private final double precio;

    public Entrada(String id, String sesionId, int numero, double precio) {
        this.id = id == null ? UUID.randomUUID().toString() : id;
        this.sesionId = sesionId;
        this.numero = numero;
        this.precio = precio;
    }

    public String getId() { return id; }
    public String getSesionId() { return sesionId; }
    public int getNumero() { return numero; }
    public double getPrecio() { return precio; }
}
