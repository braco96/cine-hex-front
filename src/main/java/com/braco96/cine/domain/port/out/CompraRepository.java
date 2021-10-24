package com.braco96.cine.domain.port.out;

import com.braco96.cine.domain.model.Compra;

public interface CompraRepository {
    void save(Compra compra);
}
