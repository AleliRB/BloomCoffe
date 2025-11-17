package com.example.demo.config;

import com.example.demo.entities.Categoria;
import com.example.demo.entities.Producto;
import com.example.demo.repositories.CategoriaRepository;
import com.example.demo.repositories.ProductoRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @PostConstruct
    public void init() {
        // Solo cargar datos si la BD está vacía
        if (categoriaRepository.count() == 0) {
            cargarCategorias();
            cargarProductos();
            System.out.println("✅ Datos iniciales cargados correctamente");
        }
        // NO hay método crearUsuarioAdmin() aquí
    }

    private void cargarCategorias() {
        Categoria cafe = new Categoria();
        cafe.setNombre("Café Especial");
        cafe.setDescripcion("Cafés premium de origen único");
        cafe.setActivo(true);
        categoriaRepository.save(cafe);

        Categoria bebidas = new Categoria();
        bebidas.setNombre("Bebidas Frías");
        bebidas.setDescripcion("Refrescantes bebidas heladas");
        bebidas.setActivo(true);
        categoriaRepository.save(bebidas);

        Categoria postres = new Categoria();
        postres.setNombre("Postres");
        postres.setDescripcion("Deliciosos postres artesanales");
        postres.setActivo(true);
        categoriaRepository.save(postres);

        Categoria accesorios = new Categoria();
        accesorios.setNombre("Accesorios");
        accesorios.setDescripcion("Productos para preparar café");
        accesorios.setActivo(true);
        categoriaRepository.save(accesorios);
    }

    private void cargarProductos() {
        Categoria cafe = categoriaRepository.findById(1).orElseThrow();
        Categoria bebidas = categoriaRepository.findById(2).orElseThrow();
        Categoria postres = categoriaRepository.findById(3).orElseThrow();
        Categoria accesorios = categoriaRepository.findById(4).orElseThrow();

        // CAFÉS ESPECIALES
        crearProducto("Café Irish", "Café irlandés con whisky y crema", new BigDecimal("18.50"), 50,
                "imagenes/cafe-irish.jpg", cafe);

        crearProducto("Café Inglés", "Café con leche al estilo británico", new BigDecimal("15.00"), 45,
                "imagenes/cafe-ingles.jpg", cafe);

        crearProducto("Café Australiano", "Flat white australiano cremoso", new BigDecimal("16.50"), 60,
                "imagenes/cafe-australiano.jpg", cafe);

        crearProducto("Espresso Doble", "Espresso italiano concentrado", new BigDecimal("12.00"), 80,
                "imagenes/expreso-category.jpg", cafe);

        crearProducto("Cappuccino", "Café con espuma de leche perfecta", new BigDecimal("14.50"), 70,
                "imagenes/capuchino-category.jpg", cafe);

        // BEBIDAS FRÍAS
        crearProducto("Café Helado", "Café frío con hielo y leche", new BigDecimal("16.00"), 55,
                "imagenes/cafe-helado.jpg", bebidas);

        crearProducto("Frappé de Moka", "Bebida helada de café y chocolate", new BigDecimal("18.00"), 40,
                "imagenes/moca-category.jpg", bebidas);

        crearProducto("Cold Brew", "Café de extracción en frío", new BigDecimal("17.50"), 35,
                "imagenes/cafe-irish.jpg", bebidas);

        // POSTRES
        crearProducto("Cheesecake de Café", "Pastel de queso con café", new BigDecimal("22.00"), 25,
                "imagenes/blog-1.jpg", postres);

        crearProducto("Brownie de Chocolate", "Brownie con nueces", new BigDecimal("12.50"), 40,
                "imagenes/blog-2.jpg", postres);

        crearProducto("Tiramisú", "Postre italiano con café", new BigDecimal("20.00"), 30,
                "imagenes/blog-3.jpg", postres);

        // ACCESORIOS
        crearProducto("Prensa Francesa", "Cafetera de émbolo 1L", new BigDecimal("89.00"), 20,
                "imagenes/gallery1.jpg", accesorios);

        crearProducto("Molinillo Manual", "Molinillo de cerámica", new BigDecimal("65.00"), 15,
                "imagenes/gallery2.jpg", accesorios);

        crearProducto("Taza de Cerámica", "Taza artesanal 350ml", new BigDecimal("25.00"), 50,
                "imagenes/gallery3.jpg", accesorios);
    }

    private void crearProducto(String nombre, String descripcion, BigDecimal precio,
                               Integer stock, String imagen, Categoria categoria) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setImagen_url(imagen);
        producto.setDisponible(true);
        producto.setCategoria(categoria);
        productoRepository.save(producto);
    }
}