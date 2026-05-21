package com.papeleria.controller;

import com.papeleria.model.Movimiento;
import com.papeleria.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @GetMapping
    public ResponseEntity<?> listar(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                    @RequestParam(required = false) String tipo) {
        return listarMovimientos(rol, tipo);
    }

    @GetMapping("/movimientos")
    public ResponseEntity<?> listarMovimientos(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                               @RequestParam(required = false) String tipo) {
        if (!AutorizacionHelper.esAdmin(rol)) return AutorizacionHelper.accesoDenegado();

        List<Movimiento> todos = movimientoRepository.findAllByOrderByFechaDesc();
        if (tipo != null && !tipo.isBlank()) {
            todos = todos.stream()
                    .filter(m -> m.getTipo().equalsIgnoreCase(tipo))
                    .collect(Collectors.toList());
        }

        List<Map<String, Object>> resultado = todos.stream().map(m -> Map.<String, Object>of(
                "id", m.getId(),
                "producto", m.getProducto().getNombre(),
                "productoId", m.getProducto().getId(),
                "usuario", m.getUsuario().getNombre(),
                "tipo", m.getTipo(),
                "cantidad", m.getCantidad(),
                "nota", m.getNota() != null ? m.getNota() : "",
                "fecha", m.getFecha().toString()
        )).collect(Collectors.toList());

        return ResponseEntity.ok(resultado);
    }
}
