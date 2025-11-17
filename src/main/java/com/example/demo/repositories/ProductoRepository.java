package com.example.demo.repositories;

import com.example.demo.entities.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// PRODUCTO REPOSITORY
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByDisponibleTrue();
    List<Producto> findByCategoria_IdCategoria(Integer idCategoria);

    @Query("SELECT p FROM Producto p WHERE p.disponible = true AND p.stock > 0")
    List<Producto> findProductosDisponiblesConStock();

    @Query("SELECT p FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Producto> searchProductos(@Param("keyword") String keyword);
}
