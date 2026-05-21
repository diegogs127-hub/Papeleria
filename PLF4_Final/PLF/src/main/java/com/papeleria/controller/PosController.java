package com.papeleria.controller;

import com.papeleria.model.Producto;
import com.papeleria.repository.ProductoRepository;
import com.papeleria.service.PosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pos")
@CrossOrigin(origins = "*")
public class PosController {

    @Autowired private ProductoRepository productoRepository;
    @Autowired private PosService posService;

    @GetMapping("/productos/buscar")
    public ResponseEntity<?> buscarProductos(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                             @RequestParam(defaultValue = "") String query) {
        if (!AutorizacionHelper.esAdminOEmpleado(rol)) return AutorizacionHelper.accesoDenegado();

        String texto = query == null ? "" : query.trim();
        List<Producto> productos = productoRepository
                .findByActivoTrueAndStockGreaterThanAndNombreContainingIgnoreCase(0, texto);

        List<Map<String, Object>> resultado = productos.stream().map(p -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", p.getId());
            item.put("nombre", p.getNombre());
            item.put("precio", p.getPrecio());
            item.put("stock", p.getStock());
            item.put("categoria", p.getCategoria() != null ? p.getCategoria().getNombre() : "");
            return item;
        }).toList();

        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/ventas")
    public ResponseEntity<?> confirmarVenta(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                            @RequestBody Map<String, Object> body) {
        if (!AutorizacionHelper.esAdminOEmpleado(rol)) return AutorizacionHelper.accesoDenegado();
        try {
            return ResponseEntity.ok(posService.confirmarVenta(body));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
