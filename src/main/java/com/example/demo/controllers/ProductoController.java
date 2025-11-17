package com.example.demo.controllers;

import org.springframework.ui.Model;
import com.example.demo.dtos.ProductoDTO;
import com.example.demo.services.CategoriaService;
import com.example.demo.services.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    /**
     * Listar TODOS los productos
     */
    @GetMapping
    public String listarProductos(Model model) {
        List<ProductoDTO> productos = productoService.obtenerDisponibles();
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.obtenerActivas());
        return "productos/lista";
    }

    /**
     * Ver DETALLE de un producto
     */
    @GetMapping("/{id}")
    public String verDetalle(@PathVariable Integer id, Model model) {
        try {
            ProductoDTO producto = productoService.obtenerPorId(id);
            model.addAttribute("producto", producto);
            return "productos/detalle";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/productos";
        }
    }

    /**
     * BUSCAR productos
     */
    @GetMapping("/buscar")
    public String buscarProductos(@RequestParam("q") String keyword, Model model) {
        List<ProductoDTO> productos = productoService.buscar(keyword);
        model.addAttribute("productos", productos);
        model.addAttribute("keyword", keyword);
        return "productos/lista";
    }

    @GetMapping("/buscar-jdbc")
    public String buscarProductosJDBC(@RequestParam("q") String keyword, Model model) {
        List<ProductoDTO> productos = productoService.buscarConJDBC(keyword);
        model.addAttribute("productos", productos);
        model.addAttribute("keyword", keyword);
        model.addAttribute("metodo", "JDBC con PreparedStatement");
        return "productos/lista";
    }

    /**
     * Filtrar por CATEGORÍA
     */
    @GetMapping("/categoria/{idCategoria}")
    public String filtrarPorCategoria(@PathVariable Integer idCategoria, Model model) {
        List<ProductoDTO> productos = productoService.obtenerPorCategoria(idCategoria);
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.obtenerActivas());
        return "productos/lista";
    }
}