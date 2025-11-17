package com.example.demo.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// ===== AGREGAR CARRITO DTO =====
public class AgregarCarritoDTO {
    @NotNull
    private Integer idProducto;

    @NotNull @Min(1)
    private Integer cantidad;

    public AgregarCarritoDTO() {}

    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
