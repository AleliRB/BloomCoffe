package com.example.demo.services;

import com.example.demo.dtos.AgregarCarritoDTO;
import com.example.demo.dtos.CarritoDTO;
import com.example.demo.entities.Carrito;
import com.example.demo.entities.Cliente;
import com.example.demo.entities.Producto;
import com.example.demo.repositories.CarritoRepository;
import com.example.demo.repositories.ClienteRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarritoService {

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ClienteRepository clienteRepository;

    /**
     * AGREGAR producto al carrito
     * Si ya existe el producto, SUMA las cantidades
     */
    @Transactional
    public CarritoDTO agregarAlCarrito(Integer idCliente, AgregarCarritoDTO dto) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        Producto producto = productoService.obtenerEntity(dto.getIdProducto());

        if (!producto.getDisponible()) {
            throw new RuntimeException("Producto no disponible");
        }

        // Buscar si ya existe en el carrito
        Carrito carrito = carritoRepository
                .findByCliente_IdClienteAndProducto_IdProducto(idCliente, dto.getIdProducto())
                .orElse(null);

        if (carrito != null) {
            // YA EXISTE: SUMAR cantidad
            int nuevaCantidad = carrito.getCantidad() + dto.getCantidad();

            if (!productoService.hayStock(producto.getId_producto(), nuevaCantidad)) {
                throw new RuntimeException("Stock insuficiente. Disponible: " + producto.getStock());
            }

            carrito.setCantidad(nuevaCantidad);
            carrito.setFecha_agregado(new Date());
        } else {
            // NO EXISTE: Crear nuevo
            if (!productoService.hayStock(producto.getId_producto(), dto.getCantidad())) {
                throw new RuntimeException("Stock insuficiente. Disponible: " + producto.getStock());
            }

            carrito = new Carrito();
            carrito.setCliente(cliente);
            carrito.setProducto(producto);
            carrito.setCantidad(dto.getCantidad());
            carrito.setFecha_agregado(new Date());
        }

        return toDTO(carritoRepository.save(carrito));
    }

    /**
     * INCREMENTAR cantidad en 1
     */
    @Transactional
    public CarritoDTO incrementarCantidad(Integer idCarrito) {
        Carrito carrito = carritoRepository.findById(idCarrito)
                .orElseThrow(() -> new RuntimeException("Item no encontrado"));

        int nuevaCantidad = carrito.getCantidad() + 1;

        if (!productoService.hayStock(carrito.getProducto().getId_producto(), nuevaCantidad)) {
            throw new RuntimeException("Stock máximo alcanzado");
        }

        carrito.setCantidad(nuevaCantidad);
        return toDTO(carritoRepository.save(carrito));
    }

    /**
     * DECREMENTAR cantidad en 1
     * Si llega a 0, elimina el item
     */
    @Transactional
    public CarritoDTO decrementarCantidad(Integer idCarrito) {
        Carrito carrito = carritoRepository.findById(idCarrito)
                .orElseThrow(() -> new RuntimeException("Item no encontrado"));

        if (carrito.getCantidad() <= 1) {
            carritoRepository.delete(carrito);
            return null; // Indica que se eliminó
        }

        carrito.setCantidad(carrito.getCantidad() - 1);
        return toDTO(carritoRepository.save(carrito));
    }

    /**
     * ACTUALIZAR cantidad directamente
     */
    @Transactional
    public CarritoDTO actualizarCantidad(Integer idCarrito, Integer cantidad) {
        if (cantidad <= 0) {
            throw new RuntimeException("Cantidad debe ser mayor a 0");
        }

        Carrito carrito = carritoRepository.findById(idCarrito)
                .orElseThrow(() -> new RuntimeException("Item no encontrado"));

        if (!productoService.hayStock(carrito.getProducto().getId_producto(), cantidad)) {
            throw new RuntimeException("Stock insuficiente");
        }

        carrito.setCantidad(cantidad);
        return toDTO(carritoRepository.save(carrito));
    }

    /**
     * ELIMINAR item del carrito
     */
    @Transactional
    public void eliminarItem(Integer idCarrito) {
        if (!carritoRepository.existsById(idCarrito)) {
            throw new RuntimeException("Item no encontrado");
        }
        carritoRepository.deleteById(idCarrito);
    }

    /**
     * OBTENER carrito del cliente
     */
    public List<CarritoDTO> obtenerCarrito(Integer idCliente) {
        return carritoRepository.findByCliente_IdCliente(idCliente).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * CALCULAR total del carrito
     */
    public BigDecimal calcularTotal(Integer idCliente) {
        List<Carrito> items = carritoRepository.findByCliente_IdCliente(idCliente);

        return items.stream()
                .map(item -> item.getProducto().getPrecio()
                        .multiply(BigDecimal.valueOf(item.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * VACIAR carrito completo
     */
    @Transactional
    public void vaciarCarrito(Integer idCliente) {
        carritoRepository.deleteByCliente_IdCliente(idCliente);
    }

    /**
     * CONTAR items en el carrito
     */
    public Integer contarItems(Integer idCliente) {
        Integer count = carritoRepository.contarItemsEnCarrito(idCliente);
        return count != null ? count : 0;
    }

    private CarritoDTO toDTO(Carrito c) {
        CarritoDTO dto = new CarritoDTO();
        dto.setIdCarrito(c.getId_carrito());
        dto.setIdProducto(c.getProducto().getId_producto());
        dto.setNombreProducto(c.getProducto().getNombre());
        dto.setPrecioUnitario(c.getProducto().getPrecio());
        dto.setCantidad(c.getCantidad());
        dto.setSubtotal(c.getProducto().getPrecio().multiply(BigDecimal.valueOf(c.getCantidad())));
        dto.setImagenUrl(c.getProducto().getImagen_url());
        dto.setStockDisponible(c.getProducto().getStock());
        return dto;
    }
}