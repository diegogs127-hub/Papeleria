package com.papeleria.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos")
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 10)
    private String tipo;  // "ENTRADA" o "SALIDA"

    @Column(nullable = false)
    private Integer cantidad;

    @Column(length = 300)
    private String nota;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    // Getters y Setters
    public Integer getId()                         { return id; }
    public void setId(Integer id)                  { this.id = id; }

    public Producto getProducto()                  { return producto; }
    public void setProducto(Producto p)            { this.producto = p; }

    public Usuario getUsuario()                    { return usuario; }
    public void setUsuario(Usuario u)              { this.usuario = u; }

    public String getTipo()                        { return tipo; }
    public void setTipo(String tipo)               { this.tipo = tipo; }

    public Integer getCantidad()                   { return cantidad; }
    public void setCantidad(Integer cantidad)      { this.cantidad = cantidad; }

    public String getNota()                        { return nota; }
    public void setNota(String nota)               { this.nota = nota; }

    public LocalDateTime getFecha()                { return fecha; }
    public void setFecha(LocalDateTime fecha)      { this.fecha = fecha; }
}
