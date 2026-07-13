package com.minimarket.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import java.util.Date;

@Entity
@Schema(description = "Entidad que registra los movimientos de entrada y salida de stock de productos.")
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del registro de inventario", example = "101", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    @Schema(description = "Producto asociado al movimiento de inventario")
    private Producto producto;

    @Column(nullable = false)
    @Schema(description = "Cantidad de unidades involucradas en el movimiento", example = "20", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cantidad;

    @Column(nullable = false)
    @Schema(description = "Tipo de flujo de stock", example = "Entrada", allowableValues = {"Entrada", "Salida"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String tipoMovimiento;

    @Column(nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    @Schema(description = "Fecha y hora exacta en la que se efectuó el movimiento", example = "2026-07-07T18:30:00.000Z")
    private Date fechaMovimiento;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public Date getFechaMovimiento() { return fechaMovimiento; }
    public void setFechaMovimiento(Date fechaMovimiento) { this.fechaMovimiento = fechaMovimiento; }
}