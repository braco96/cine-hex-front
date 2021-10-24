package com.braco96.cine.application.service;

import com.braco96.cine.domain.model.Compra;
import com.braco96.cine.domain.model.Pelicula;
import com.braco96.cine.domain.model.Sesion;
import com.braco96.cine.domain.port.out.CompraRepository;
import com.braco96.cine.domain.port.out.SesionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ComprarEntradasServiceTest {

    static class SesionRepoFake implements SesionRepository {
        private final Map<String, Sesion> map = new HashMap<>();
        @Override
        public Optional<Sesion> findById(String id) {
            return Optional.ofNullable(map.get(id));
        }
        @Override
        public List<Sesion> findAll() {
            return new ArrayList<>(map.values());
        }
        @Override
        public void save(Sesion sesion) {
            map.put(sesion.getId(), sesion);
        }
        public void add(Sesion s) { map.put(s.getId(), s); }
    }

    static class CompraRepoFake implements CompraRepository {
        private final List<Compra> compras = new ArrayList<>();
        @Override
        public void save(Compra compra) { compras.add(compra); }
        public List<Compra> getCompras() { return compras; }
    }

    private SesionRepoFake sesionRepo;
    private CompraRepoFake compraRepo;
    private ComprarEntradasService service;
    private Sesion sesion;

    @BeforeEach
    void setUp() {
        sesionRepo = new SesionRepoFake();
        compraRepo = new CompraRepoFake();
        service = new ComprarEntradasService(sesionRepo, compraRepo);

        Pelicula p = new Pelicula("p1", "La prueba");
        sesion = new Sesion("s1", p, 10, 0, 8.5);
        sesionRepo.add(sesion);
    }

    @Test
    void comprarEntradas_exitoso() {
        Compra compra = service.comprar("s1", 3);
        assertNotNull(compra);
        assertEquals("s1", compra.getSesionId());
        assertEquals(3, compra.getEntradas().size());
        assertEquals(3 * 8.5, compra.getTotal(), 1e-9);
        // comprobar que las plazas vendidas se han incrementado
        Optional<Sesion> sOpt = sesionRepo.findById("s1");
        assertTrue(sOpt.isPresent());
        assertEquals(3, sOpt.get().getEntradasVendidas());
    }

    @Test
    void comprarEntradas_sobreventa_debe_fallar() {
        // vendemos 8 entradas primero
        service.comprar("s1", 8);
        // ahora quedan 2 plazas
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.comprar("s1", 3));
        assertTrue(ex.getMessage().contains("No hay suficientes plazas"));
    }

    @Test
    void comprarSesionNoExistente_debe_fallar() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.comprar("no-existe", 1));
        assertTrue(ex.getMessage().contains("Sesión no encontrada"));
    }

    @Test
    void comprarCantidadNoValida_debe_fallar() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.comprar("s1", 0));
        assertTrue(ex.getMessage().contains("cantidad debe ser > 0"));
    }
}
