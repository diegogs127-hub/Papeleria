package com.papeleria.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 5;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean activo = true;

    // Getters y Setters
    public Integer getId()                        { return id; }
    public void setId(Integer id)                 { this.id = id; }

    public String getNombre()                     { return nombre; }
    public void setNombre(String nombre)          { this.nombre = nombre; }

    public String getDescripcion()                { return descripcion; }
    public void setDescripcion(String d)          { this.descripcion = d; }

    public Categoria getCategoria()               { return categoria; }
    public void setCategoria(Categoria c)         { this.categoria = c; }

    public Integer getStock()                     { return stock; }
    public void setStock(Integer stock)           { this.stock = stock; }

    public Integer getStockMinimo()               { return stockMinimo; }
    public void setStockMinimo(Integer sm)        { this.stockMinimo = sm; }

    public BigDecimal getPrecio()                 { return precio; }
    public void setPrecio(BigDecimal precio)      { this.precio = precio; }

    public Boolean getActivo()                    { return activo; }
    public void setActivo(Boolean activo)         { this.activo = activo; }

    // Helpers
    public boolean tieneStockBajo() {
        return this.stock <= this.stockMinimo;
    }
}
