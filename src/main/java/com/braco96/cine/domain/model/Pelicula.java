package com.braco96.cine.domain.model;

public class Pelicula {
    private final String id;
    private final String titulo;
    public Pelicula(String id, String titulo) {
        this.id = id;
        this.titulo = titulo;
    }
    public String getId() { return id; }
    public String getTitulo() { return titulo; }
}
