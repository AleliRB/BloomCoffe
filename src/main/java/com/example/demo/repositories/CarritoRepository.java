package com.example.demo.repositories;

import com.example.demo.entities.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// CARRITO REPOSITORY
@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Integer> {
    List<Carrito> findByCliente_IdCliente(Integer idCliente);

    Optional<Carrito> findByCliente_IdClienteAndProducto_IdProducto(Integer idCliente, Integer idProducto);

    void deleteByCliente_IdCliente(Integer idCliente);

    @Query("SELECT SUM(c.cantidad) FROM Carrito c WHERE c.cliente.idCliente = :idCliente")
    Integer contarItemsEnCarrito(@Param("idCliente") Integer idCliente);
}