package com.transaccion.fintech.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

import com.transaccion.fintech.model.EntidadTransaccion;

// Repositorio para operaciones de base de datos de transacciones
// Spring Data genera automáticamente las implementaciones CRUD
// Long el tipo de dato de la clave primaria (ID)
@Repository
public interface RepositorioTransaccion extends ReactiveCrudRepository<EntidadTransaccion, Long> {
}