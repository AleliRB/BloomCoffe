package com.example.demo.services;

import com.example.demo.dtos.ProductoDTO;
import com.example.demo.entities.Producto;
import com.example.demo.repositories.ProductoRepository;
import com.example.demo.repositories.ProductoRepositoryJDBC;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

// ========== PRODUCTO SERVICE ==========
@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProductoRepositoryJDBC productoRepositoryJDBC;

    public List<ProductoDTO> obtenerTodos() {
        return productoRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoDTO> obtenerDisponibles() {
        return productoRepository.findProductosDisponiblesConStock().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoDTO> buscar(String keyword) {
        return productoRepository.searchProductos(keyword).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoDTO> obtenerPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoria_IdCategoria(idCategoria).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ProductoDTO obtenerPorId(Integer id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return toDTO(p);
    }

    public Producto obtenerEntity(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
    }

    public boolean hayStock(Integer idProducto, Integer cantidad) {
        Producto p = obtenerEntity(idProducto);
        return p.getStock() >= cantidad && p.getDisponible();
    }

    @Transactional
    public void reducirStock(Integer idProducto, Integer cantidad) {
        Producto p = obtenerEntity(idProducto);

        if (p.getStock() < cantidad) {
            throw new RuntimeException("Stock insuficiente");
        }

        p.setStock(p.getStock() - cantidad);
        if (p.getStock() == 0) {
            p.setDisponible(false);
        }
        productoRepository.save(p);
    }

    @Transactional
    public void aumentarStock(Integer idProducto, Integer cantidad) {
        Producto p = obtenerEntity(idProducto);
        p.setStock(p.getStock() + cantidad);
        p.setDisponible(true);
        productoRepository.save(p);
    }

    private ProductoDTO toDTO(Producto p) {
        ProductoDTO dto = new ProductoDTO();
        dto.setIdProducto(p.getId_producto());
        dto.setNombre(p.getNombre());
        dto.setDescripcion(p.getDescripcion());
        dto.setPrecio(p.getPrecio());
        dto.setStock(p.getStock());
        dto.setImagenUrl(p.getImagen_url());
        dto.setDisponible(p.getDisponible());
        dto.setNombreCategoria(p.getCategoria().getNombre());
        return dto;
    }
    public List<ProductoDTO> buscarConJDBC(String keyword) {
        return productoRepositoryJDBC.buscarPorNombreJDBC(keyword).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
