package com.example.demo.services;

import com.example.demo.dtos.CrearPedidoDTO;
import com.example.demo.entities.Carrito;
import com.example.demo.entities.Cliente;
import com.example.demo.entities.DetallePedido;
import com.example.demo.entities.Pedido;
import com.example.demo.repositories.CarritoRepository;
import com.example.demo.repositories.ClienteRepository;
import com.example.demo.repositories.DetallePedidoRepository;
import com.example.demo.repositories.PedidoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private DetallePedidoRepository detallePedidoRepository;

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProductoService productoService;

    /**
     * CREAR pedido desde el carrito
     */
    @Transactional
    public Pedido crearPedido(Integer idCliente, CrearPedidoDTO dto) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        List<Carrito> itemsCarrito = carritoRepository.findByCliente_IdCliente(idCliente);

        if (itemsCarrito.isEmpty()) {
            throw new RuntimeException("El carrito está vacío");
        }

        // Verificar stock de todos los productos
        for (Carrito item : itemsCarrito) {
            if (!productoService.hayStock(item.getProducto().getId_producto(), item.getCantidad())) {
                throw new RuntimeException("Stock insuficiente para: " + item.getProducto().getNombre());
            }
        }

        // Crear el pedido
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setFechaPedido(new Date());
        pedido.setEstado("PENDIENTE");
        pedido.setTipo_entrega(dto.getTipoEntrega());
        pedido.setDireccion_entrega(dto.getDireccionEntrega());

        BigDecimal total = BigDecimal.ZERO;

        // Guardar el pedido primero para obtener el ID
        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        // Crear detalles del pedido
        for (Carrito item : itemsCarrito) {
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedidoGuardado);
            detalle.setProducto(item.getProducto());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecio_unitario(item.getProducto().getPrecio());

            BigDecimal subtotal = item.getProducto().getPrecio()
                    .multiply(BigDecimal.valueOf(item.getCantidad()));
            detalle.setSubtotal(subtotal);

            detallePedidoRepository.save(detalle);

            // Reducir stock
            productoService.reducirStock(item.getProducto().getId_producto(), item.getCantidad());

            total = total.add(subtotal);
        }

        // Actualizar total del pedido
        pedidoGuardado.setTotal(total);
        pedidoRepository.save(pedidoGuardado);

        // Vaciar el carrito
        carritoRepository.deleteByCliente_IdCliente(idCliente);

        return pedidoGuardado;
    }

    /**
     * OBTENER pedidos del cliente
     */
    public List<Pedido> obtenerPedidosCliente(Integer idCliente) {
        return pedidoRepository.findByCliente_IdClienteOrderByFechaPedidoDesc(idCliente);
    }

    /**
     * OBTENER pedido por ID
     */
    public Pedido obtenerPorId(Integer idPedido) {
        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
    }

    /**
     * ACTUALIZAR estado del pedido
     */
    @Transactional
    public Pedido actualizarEstado(Integer idPedido, String nuevoEstado) {
        Pedido pedido = obtenerPorId(idPedido);
        pedido.setEstado(nuevoEstado);
        return pedidoRepository.save(pedido);
    }

    /**
     * CANCELAR pedido (restaura el stock)
     */
    @Transactional
    public void cancelarPedido(Integer idPedido) {
        Pedido pedido = obtenerPorId(idPedido);

        if (!"PENDIENTE".equals(pedido.getEstado())) {
            throw new RuntimeException("Solo se pueden cancelar pedidos pendientes");
        }

        // Restaurar stock de los productos
        List<DetallePedido> detalles = detallePedidoRepository.findByPedido_IdPedido(idPedido);
        for (DetallePedido detalle : detalles) {
            productoService.aumentarStock(
                    detalle.getProducto().getId_producto(),
                    detalle.getCantidad()
            );
        }

        pedido.setEstado("CANCELADO");
        pedidoRepository.save(pedido);
    }

    /**
     * OBTENER detalles de un pedido
     */
    public List<DetallePedido> obtenerDetalles(Integer idPedido) {
        return detallePedidoRepository.findByPedido_IdPedido(idPedido);
    }
}