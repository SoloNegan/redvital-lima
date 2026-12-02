package com.datamedica.redvital.obras.infrastructure.persistence;

import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.repositories.IObraRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de infraestructura: implementa el puerto del dominio con Spring Data JPA (ORM Hibernate).
 */
@Component
public class ObraRepositoryJpa implements IObraRepository {

    private final ObraJpaRepository jpa;

    public ObraRepositoryJpa(ObraJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Obra guardar(Obra obra) {
        if (obra.getVersion() == null) {
            // Obra nueva: se persiste (INSERT).
            return jpa.saveAndFlush(obra);
        }
        // Obra ya gestionada en la transacción: Hibernate detecta los cambios (dirty checking)
        // y persiste en cascada las etapas, mantenimientos y evidencias nuevas.
        jpa.flush();
        return obra;
    }

    @Override
    public Optional<Obra> buscarPorId(String id) {
        return jpa.findById(id);
    }

    @Override
    public List<Obra> listar() {
        return jpa.findAllByOrderByIdAsc();
    }

    @Override
    public List<Obra> buscarPorHospital(String hospitalId) {
        return jpa.findByHospital_IdOrderByIdAsc(hospitalId);
    }

    @Override
    public boolean existePorCui(String cui) {
        return jpa.existsByCuiIgnoreCase(cui);
    }

    @Override
    public long contar() {
        return jpa.count();
    }
}
