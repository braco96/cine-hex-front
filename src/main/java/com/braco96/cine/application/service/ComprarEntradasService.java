package com.braco96.cine.application.service;

import com.braco96.cine.domain.model.Compra;
import com.braco96.cine.domain.model.Entrada;
import com.braco96.cine.domain.model.Sesion;
import com.braco96.cine.domain.port.out.CompraRepository;
import com.braco96.cine.domain.port.out.SesionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ComprarEntradasService {

    private final SesionRepository sesionRepo;
    private final CompraRepository compraRepo;

    public ComprarEntradasService(SesionRepository sesionRepo, CompraRepository compraRepo) {
        this.sesionRepo = sesionRepo;
        this.compraRepo = compraRepo;
    }

    public Compra comprar(String sesionId, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("cantidad debe ser > 0");

        Optional<Sesion> opt = sesionRepo.findById(sesionId);
        Sesion sesion = opt.orElseThrow(() -> new IllegalArgumentException("Sesión no encontrada: " + sesionId));

        if (cantidad > sesion.plazasLibres()) {
            throw new IllegalStateException("No hay suficientes plazas para la sesión");
        }

        // Reservamos / vendemos
        sesion.venderEntradas(cantidad);
        sesionRepo.save(sesion);

        // Generamos entradas sencillas (numeración hipotética)
        List<Entrada> entradas = new ArrayList<>();
        int startNumber = sesion.getEntradasVendidas() - cantidad + 1;
        for (int i = 0; i < cantidad; i++) {
            entradas.add(new Entrada(null, sesion.getId(), startNumber + i, sesion.getPrecio()));
        }

        double total = entradas.stream().mapToDouble(Entrada::getPrecio).sum();
        Compra compra = new Compra(null, sesion.getId(), entradas, total);
        compraRepo.save(compra);
        return compra;
    }
}
