package com.papeleria.controller;

import com.papeleria.model.Producto;
import com.papeleria.repository.MovimientoRepository;
import com.papeleria.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private MovimientoRepository movimientoRepository;

    /**
     * GET /api/dashboard/resumen
     * Devuelve las 3 tarjetas del dashboard: total productos, stock bajo, ventas del día
     */
    @GetMapping("/resumen")
    public ResponseEntity<Map<String, Object>> obtenerResumen() {

        long totalProductos   = productoRepository.countByActivoTrue();
        List<Producto> bajosStock = productoRepository.findProductosConStockBajo();
        BigDecimal ventasHoy  = movimientoRepository.calcularVentasHoy();

        // Nombres de productos con stock bajo para mostrar en el alert
        String nombresAlerta = bajosStock.stream()
                .map(Producto::getNombre)
                .limit(3)
                .collect(Collectors.joining(", "));

        return ResponseEntity.ok(Map.of(
                "totalProductos",   totalProductos,
                "stockBajoCount",   bajosStock.size(),
                "stockBajoNombres", nombresAlerta,
                "ventasHoy",        ventasHoy != null ? ventasHoy : BigDecimal.ZERO
        ));
    }

    /**
     * GET /api/dashboard/productos
     * Devuelve el catálogo de productos activos para la tabla del dashboard
     */
    @GetMapping("/productos")
    public ResponseEntity<List<Map<String, Object>>> obtenerProductos() {

        List<Producto> productos = productoRepository.findByActivoTrue();

        List<Map<String, Object>> resultado = productos.stream().map(p -> Map.<String, Object>of(
                "id",          p.getId(),
                "nombre",      p.getNombre(),
                "categoria",   p.getCategoria().getNombre(),
                "stock",       p.getStock(),
                "precio",      p.getPrecio(),
                "stockBajo",   p.tieneStockBajo()
        )).collect(Collectors.toList());

        return ResponseEntity.ok(resultado);
    }
}
