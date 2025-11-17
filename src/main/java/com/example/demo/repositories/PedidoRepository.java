package com.example.demo.repositories;

import com.example.demo.entities.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// PEDIDO REPOSITORY
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByCliente_IdClienteOrderByFechaPedidoDesc(Integer idCliente);
    List<Pedido> findByEstadoOrderByFechaPedidoDesc(String estado);
}