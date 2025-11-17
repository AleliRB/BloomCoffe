package com.example.demo.repositories;

import com.example.demo.entities.Producto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class ProductoRepositoryJDBC {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * MÉTODO CON JDBC Y PREPAREDSTATEMENT
     * Busca productos por nombre usando consulta parametrizada
     * (Prevención de SQL Injection)
     */
    public List<Producto> buscarPorNombreJDBC(String nombre) {
        // SQL parametrizado con ? (PreparedStatement automático)
        String sql = "SELECT * FROM productos WHERE LOWER(nombre) LIKE LOWER(?) AND disponible = true";

        // JdbcTemplate usa PreparedStatement internamente
        return jdbcTemplate.query(
                sql,
                new Object[]{"%" + nombre + "%"}, // Parámetros seguros
                new ProductoRowMapper()
        );
    }

    // RowMapper para convertir ResultSet a Producto
    private static class ProductoRowMapper implements RowMapper<Producto> {
        @Override
        public Producto mapRow(ResultSet rs, int rowNum) throws SQLException {
            Producto producto = new Producto();
            producto.setIdProducto(rs.getInt("id_producto"));
            producto.setNombre(rs.getString("nombre"));
            producto.setDescripcion(rs.getString("descripcion"));
            producto.setPrecio(rs.getBigDecimal("precio"));
            producto.setStock(rs.getInt("stock"));
            producto.setImagen_url(rs.getString("imagen_url"));
            producto.setDisponible(rs.getBoolean("disponible"));
            // Nota: categoria no se mapea aquí para simplificar
            return producto;
        }
    }
}