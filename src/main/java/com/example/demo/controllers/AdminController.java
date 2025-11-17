package com.example.demo.controllers;

import com.example.demo.dtos.ProductoDTO;
import com.example.demo.entities.Categoria;
import com.example.demo.entities.Producto;
import com.example.demo.repositories.CategoriaRepository;
import com.example.demo.repositories.ProductoRepository;
import com.example.demo.services.CategoriaService;
import com.example.demo.services.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    /**
     * Panel de productos del admin
     */
    @GetMapping("/productos")
    public String panelProductos(HttpSession session, Model model, RedirectAttributes flash) {
        // Verificar si es admin
        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) {
            flash.addFlashAttribute("error", "Acceso denegado. Solo administradores.");
            return "redirect:/auth/login";
        }

        List<ProductoDTO> productos = productoService.obtenerTodos();
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.obtenerTodas());

        return "admin/productos"; // Crearemos esta vista
    }

    /**
     * CREAR producto
     */

    @PostMapping("/productos/crear")
    public String crearProducto(@RequestParam String nombre,
                                @RequestParam String descripcion,
                                @RequestParam BigDecimal precio,
                                @RequestParam Integer stock,
                                @RequestParam String imagenUrl,
                                @RequestParam Boolean disponible,
                                @RequestParam Integer idCategoria,
                                HttpSession session,
                                RedirectAttributes flash) {

        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) {
            flash.addFlashAttribute("error", "Acceso denegado.");
            return "redirect:/auth/login";
        }

        try {
            Categoria categoria = categoriaRepository.findById(idCategoria)
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

            Producto producto = new Producto();
            producto.setNombre(nombre);
            producto.setDescripcion(descripcion);
            producto.setPrecio(precio);
            producto.setStock(stock);
            producto.setImagen_url(imagenUrl);
            producto.setDisponible(disponible);
            producto.setCategoria(categoria);

            productoRepository.save(producto);
            flash.addFlashAttribute("success", "Producto creado exitosamente");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al crear producto: " + e.getMessage());
        }

        return "redirect:/admin/productos";
    }

    /**
     * ELIMINAR producto
     */

    @PostMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable Integer id,
                                   HttpSession session,
                                   RedirectAttributes flash) {

        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) {
            flash.addFlashAttribute("error", "Acceso denegado.");
            return "redirect:/auth/login";
        }

        try {
            productoRepository.deleteById(id);
            flash.addFlashAttribute("success", "Producto eliminado exitosamente");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al eliminar producto: " + e.getMessage());
        }

        return "redirect:/admin/productos";
    }

    /**
     * EDITAR producto
     */

    @PostMapping("/productos/editar/{id}")
    public String editarProducto(@PathVariable Integer id,
                                 @RequestParam String nombre,
                                 @RequestParam String descripcion,
                                 @RequestParam BigDecimal precio,
                                 @RequestParam Integer stock,
                                 @RequestParam String imagenUrl,
                                 @RequestParam Boolean disponible,
                                 @RequestParam Integer idCategoria,
                                 HttpSession session,
                                 RedirectAttributes flash) {

        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) {
            flash.addFlashAttribute("error", "Acceso denegado.");
            return "redirect:/auth/login";
        }

        try {
            Producto producto = productoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            Categoria categoria = categoriaRepository.findById(idCategoria)
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

            producto.setNombre(nombre);
            producto.setDescripcion(descripcion);
            producto.setPrecio(precio);
            producto.setStock(stock);
            producto.setImagen_url(imagenUrl);
            producto.setDisponible(disponible);
            producto.setCategoria(categoria);

            productoRepository.save(producto);
            flash.addFlashAttribute("success", "Producto actualizado exitosamente");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al actualizar: " + e.getMessage());
        }

        return "redirect:/admin/productos";
    }
}