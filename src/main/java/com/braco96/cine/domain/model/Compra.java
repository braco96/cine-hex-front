package com.braco96.cine.domain.model;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Compra {
    private final String id;
    private final String sesionId;
    private final List<Entrada> entradas;
    private final double total;

    public Compra(String id, String sesionId, List<Entrada> entradas, double total) {
        this.id = id == null ? UUID.randomUUID().toString() : id;
        this.sesionId = sesionId;
        this.entradas = Collections.unmodifiableList(entradas);
        this.total = total;
    }

    public String getId() { return id; }
    public String getSesionId() { return sesionId; }
    public List<Entrada> getEntradas() { return entradas; }
    public double getTotal() { return total; }
}
