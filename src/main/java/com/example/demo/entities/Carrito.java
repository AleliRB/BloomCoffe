package com.example.demo.entities;


import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "carritos")
public class Carrito {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_carrito;
    private Integer cantidad;
    private Date fecha_agregado;
    // RELACIONES
    // Un carrito pertenece a un cliente (Many-to-One)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false) //foreign key
    private Cliente cliente;

    // Un carrito contiene un producto (Many-to-One)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", nullable = false) //foreign key
    private Producto producto;

    public Carrito() {
    }

    public Carrito(Integer id_carrito, Integer cantidad, Date fecha_agregado, Cliente cliente, Producto producto) {
        this.id_carrito = id_carrito;

        this.cantidad = cantidad;
        this.fecha_agregado = fecha_agregado;
        this.cliente = cliente;
        this.producto = producto;
    }

    public Integer getId_carrito() {
        return id_carrito;
    }

    public void setId_carrito(Integer id_carrito) {
        this.id_carrito = id_carrito;
    }


    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Date getFecha_agregado() {
        return fecha_agregado;
    }

    public void setFecha_agregado(Date fecha_agregado) {
        this.fecha_agregado = fecha_agregado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }
}
