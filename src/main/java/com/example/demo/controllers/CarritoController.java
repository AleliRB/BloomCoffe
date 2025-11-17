package com.example.demo.controllers;

import org.springframework.ui.Model;
import com.example.demo.dtos.AgregarCarritoDTO;
import com.example.demo.dtos.CarritoDTO;
import com.example.demo.services.CarritoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    /**
     * VER el carrito
     */
    @GetMapping
    public String verCarrito(HttpSession session, Model model) {
        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return "redirect:/auth/login";
        }

        List<CarritoDTO> items = carritoService.obtenerCarrito(clienteId);
        BigDecimal total = carritoService.calcularTotal(clienteId);

        model.addAttribute("items", items);
        model.addAttribute("total", total);
        model.addAttribute("cantidadItems", items.size());

        return "carrito/ver";
    }

    /**
     * AGREGAR producto al carrito
     */
    @PostMapping("/agregar")
    public String agregarProducto(@RequestParam Integer idProducto,
                                  @RequestParam(defaultValue = "1") Integer cantidad,
                                  HttpSession session,
                                  RedirectAttributes flash) {

        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            flash.addFlashAttribute("error", "Debes iniciar sesión");
            return "redirect:/auth/login";
        }

        try {
            AgregarCarritoDTO dto = new AgregarCarritoDTO();
            dto.setIdProducto(idProducto);
            dto.setCantidad(cantidad);

            carritoService.agregarAlCarrito(clienteId, dto);
            flash.addFlashAttribute("success", "Producto agregado al carrito");

        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/productos";
    }

    /**
     * INCREMENTAR cantidad (+1)
     */
    @PostMapping("/incrementar/{idCarrito}")
    public String incrementarCantidad(@PathVariable Integer idCarrito,
                                      RedirectAttributes flash) {
        try {
            carritoService.incrementarCantidad(idCarrito);
            flash.addFlashAttribute("success", "Cantidad aumentada");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/carrito";
    }

    /**
     * DECREMENTAR cantidad (-1)
     */
    @PostMapping("/decrementar/{idCarrito}")
    public String decrementarCantidad(@PathVariable Integer idCarrito,
                                      RedirectAttributes flash) {
        try {
            CarritoDTO resultado = carritoService.decrementarCantidad(idCarrito);

            if (resultado == null) {
                flash.addFlashAttribute("info", "Producto eliminado del carrito");
            } else {
                flash.addFlashAttribute("success", "Cantidad reducida");
            }
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/carrito";
    }

    /**
     * ACTUALIZAR cantidad directamente
     */
    @PostMapping("/actualizar/{idCarrito}")
    public String actualizarCantidad(@PathVariable Integer idCarrito,
                                     @RequestParam Integer cantidad,
                                     RedirectAttributes flash) {
        try {
            carritoService.actualizarCantidad(idCarrito, cantidad);
            flash.addFlashAttribute("success", "Cantidad actualizada");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/carrito";
    }

    /**
     * ELIMINAR producto del carrito
     */
    @PostMapping("/eliminar/{idCarrito}")
    public String eliminarProducto(@PathVariable Integer idCarrito,
                                   RedirectAttributes flash) {
        try {
            carritoService.eliminarItem(idCarrito);
            flash.addFlashAttribute("success", "Producto eliminado del carrito");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/carrito";
    }

    /**
     * VACIAR carrito completo
     */
    @PostMapping("/vaciar")
    public String vaciarCarrito(HttpSession session, RedirectAttributes flash) {
        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return "redirect:/auth/login";
        }

        try {
            carritoService.vaciarCarrito(clienteId);
            flash.addFlashAttribute("success", "Carrito vaciado");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/carrito";
    }

    /**
     * CONTAR items (para mostrar en navbar)
     */
    @ModelAttribute("cantidadCarrito")
    public Integer cantidadCarrito(HttpSession session) {
        Integer clienteId = (Integer) session.getAttribute("clienteId");

        if (clienteId == null) {
            return 0;
        }

        return carritoService.contarItems(clienteId);
    }
}