package com.papeleria.controller;

import com.papeleria.model.Movimiento;
import com.papeleria.model.Producto;
import com.papeleria.model.Usuario;
import com.papeleria.repository.MovimientoRepository;
import com.papeleria.repository.ProductoRepository;
import com.papeleria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movimientos")
@CrossOrigin(origins = "*")
public class MovimientoController {

    @Autowired private MovimientoRepository movimientoRepository;
    @Autowired private ProductoRepository    productoRepository;
    @Autowired private UsuarioRepository     usuarioRepository;

    /** GET /api/movimientos — lista con filtros opcionales */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listar(
            @RequestParam(required = false) Integer productoId,
            @RequestParam(required = false) String tipo) {

        List<Movimiento> todos = movimientoRepository.findAllByOrderByFechaDesc();

        if (productoId != null)
            todos = todos.stream().filter(m -> m.getProducto().getId().equals(productoId)).collect(Collectors.toList());
        if (tipo != null && !tipo.isBlank())
            todos = todos.stream().filter(m -> m.getTipo().equalsIgnoreCase(tipo)).collect(Collectors.toList());

        List<Map<String, Object>> resultado = todos.stream().map(m -> Map.<String, Object>of(
            "id",            m.getId(),
            "producto",      m.getProducto().getNombre(),
            "productoId",    m.getProducto().getId(),
            "usuario",       m.getUsuario().getNombre(),
            "tipo",          m.getTipo(),
            "cantidad",      m.getCantidad(),
            "nota",          m.getNota() != null ? m.getNota() : "",
            "fecha",         m.getFecha().toString()
        )).collect(Collectors.toList());

        return ResponseEntity.ok(resultado);
    }

    /** POST /api/movimientos — registra entrada o salida */
    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Map<String, Object> body) {
        try {
            Integer productoId = Integer.parseInt(body.get("productoId").toString());
            Integer usuarioId  = Integer.parseInt(body.get("usuarioId").toString());
            String  tipo       = body.get("tipo").toString().toUpperCase();
            Integer cantidad   = Integer.parseInt(body.get("cantidad").toString());
            String  nota       = (String) body.getOrDefault("nota", "");

            if (!tipo.equals("ENTRADA") && !tipo.equals("SALIDA"))
                return ResponseEntity.badRequest().body(Map.of("error", "Tipo inválido. Use ENTRADA o SALIDA."));
            if (cantidad <= 0)
                return ResponseEntity.badRequest().body(Map.of("error", "La cantidad debe ser mayor a 0."));

            Producto producto = productoRepository.findById(productoId)
                    .orElseThrow(() -> new Exception("Producto no encontrado."));
            Usuario usuario = usuarioRepository.findById(usuarioId)
                    .orElseThrow(() -> new Exception("Usuario no encontrado."));

            // Verificar stock suficiente para salida
            if (tipo.equals("SALIDA") && producto.getStock() < cantidad)
                return ResponseEntity.badRequest().body(
                    Map.of("error", "Stock insuficiente. Disponible: " + producto.getStock()));

            // Actualizar stock
            if (tipo.equals("ENTRADA")) producto.setStock(producto.getStock() + cantidad);
            else                        producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            // Guardar movimiento
            Movimiento mov = new Movimiento();
            mov.setProducto(producto);
            mov.setUsuario(usuario);
            mov.setTipo(tipo);
            mov.setCantidad(cantidad);
            mov.setNota(nota);
            mov.setFecha(LocalDateTime.now());
            movimientoRepository.save(mov);

            return ResponseEntity.ok(Map.of(
                "ok",          true,
                "mensaje",     tipo.equals("ENTRADA") ? "Entrada registrada correctamente." : "Salida registrada correctamente.",
                "stockActual", producto.getStock()
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
