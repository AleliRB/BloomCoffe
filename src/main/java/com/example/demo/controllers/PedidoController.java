package com.example.demo.controllers;

import com.example.demo.dtos.CarritoDTO;
import com.example.demo.dtos.CrearPedidoDTO;
import com.example.demo.entities.DetallePedido;
import com.example.demo.entities.Pedido;
import com.example.demo.services.CarritoService;
import com.example.demo.services.PedidoService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private CarritoService carritoService;

    /**
     * Mostrar formulario de CHECKOUT
     */
    @GetMapping("/checkout")
    public String mostrarCheckout(HttpSession session, Model model) {
        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return "redirect:/auth/login";
        }

        // AGREGAR ESTAS LÍNEAS:
        List<CarritoDTO> items = carritoService.obtenerCarrito(clienteId);
        BigDecimal total = carritoService.calcularTotal(clienteId);

        // Verificar que el carrito no esté vacío
        if (items.isEmpty()) {
            model.addAttribute("error", "Tu carrito está vacío");
            return "redirect:/carrito";
        }

        model.addAttribute("items", items);
        model.addAttribute("total", total);
        model.addAttribute("crearPedidoDTO", new CrearPedidoDTO());

        return "pedidos/checkout";
    }

    /**
     * CREAR pedido (finalizar compra)
     */
    @PostMapping("/crear")
    public String crearPedido(@Valid @ModelAttribute CrearPedidoDTO crearPedidoDTO,
                              BindingResult result,
                              HttpSession session,
                              RedirectAttributes flash,
                              Model model) {

        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return "redirect:/auth/login";
        }

        if (result.hasErrors()) {
            return "pedidos/checkout";
        }

        try {
            Pedido pedido = pedidoService.crearPedido(clienteId, crearPedidoDTO);
            flash.addFlashAttribute("success", "¡Pedido creado exitosamente! Número: " + pedido.getIdPedido());
            return "redirect:/pedidos/confirmacion/" + pedido.getIdPedido();

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "pedidos/checkout";
        }
    }

    /**
     * Ver CONFIRMACIÓN del pedido
     */
    @GetMapping("/confirmacion/{idPedido}")
    public String verConfirmacion(@PathVariable Integer idPedido,
                                  HttpSession session,
                                  Model model) {

        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return "redirect:/auth/login";
        }

        try {
            Pedido pedido = pedidoService.obtenerPorId(idPedido);

            // Verificar que el pedido pertenece al cliente
            if (!pedido.getCliente().getIdCliente().equals(clienteId)) {
                return "redirect:/pedidos/mis-pedidos";
            }

            List<DetallePedido> detalles = pedidoService.obtenerDetalles(idPedido);

            model.addAttribute("pedido", pedido);
            model.addAttribute("detalles", detalles);

            return "pedidos/confirmacion";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/pedidos/mis-pedidos";
        }
    }

    /**
     * Ver MIS PEDIDOS
     */
    @GetMapping("/mis-pedidos")
    public String misPedidos(HttpSession session, Model model) {
        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return "redirect:/auth/login";
        }

        List<Pedido> pedidos = pedidoService.obtenerPedidosCliente(clienteId);
        model.addAttribute("pedidos", pedidos);

        return "pedidos/mis-pedidos";
    }

    /**
     * Ver DETALLE de un pedido
     */
    @GetMapping("/{idPedido}")
    public String verDetalle(@PathVariable Integer idPedido,
                             HttpSession session,
                             Model model) {

        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return "redirect:/auth/login";
        }

        try {
            Pedido pedido = pedidoService.obtenerPorId(idPedido);

            // Verificar que el pedido pertenece al cliente
            if (!pedido.getCliente().getIdCliente().equals(clienteId)) {
                return "redirect:/pedidos/mis-pedidos";
            }

            List<DetallePedido> detalles = pedidoService.obtenerDetalles(idPedido);

            model.addAttribute("pedido", pedido);
            model.addAttribute("detalles", detalles);

            return "pedidos/detalle";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/pedidos/mis-pedidos";
        }
    }

    /**
     * CANCELAR pedido
     */
    @PostMapping("/{idPedido}/cancelar")
    public String cancelarPedido(@PathVariable Integer idPedido,
                                 HttpSession session,
                                 RedirectAttributes flash) {

        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return "redirect:/auth/login";
        }

        try {
            Pedido pedido = pedidoService.obtenerPorId(idPedido);

            // Verificar que el pedido pertenece al cliente
            if (!pedido.getCliente().getIdCliente().equals(clienteId)) {
                flash.addFlashAttribute("error", "No tienes permiso para cancelar este pedido");
                return "redirect:/pedidos/mis-pedidos";
            }

            pedidoService.cancelarPedido(idPedido);
            flash.addFlashAttribute("success", "Pedido cancelado exitosamente");

        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pedidos/mis-pedidos";
    }
}