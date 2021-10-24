package com.braco96.cine.domain.port.out;

import com.braco96.cine.domain.model.Sesion;

import java.util.List;
import java.util.Optional;

public interface SesionRepository {
    Optional<Sesion> findById(String id);
    List<Sesion> findAll();
    void save(Sesion sesion);
}
