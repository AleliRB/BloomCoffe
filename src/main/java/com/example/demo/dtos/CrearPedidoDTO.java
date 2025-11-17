package com.example.demo.dtos;

import jakarta.validation.constraints.NotBlank;

// ===== CREAR PEDIDO DTO =====
public class CrearPedidoDTO {
    @NotBlank
    private String tipoEntrega;

    @NotBlank
    private String direccionEntrega;

    public CrearPedidoDTO() {}

    public String getTipoEntrega() { return tipoEntrega; }
    public void setTipoEntrega(String tipoEntrega) { this.tipoEntrega = tipoEntrega; }

    public String getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(String direccionEntrega) { this.direccionEntrega = direccionEntrega; }
}