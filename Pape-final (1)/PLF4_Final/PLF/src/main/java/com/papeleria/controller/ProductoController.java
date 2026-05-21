package com.papeleria.controller;

import com.papeleria.model.Categoria;
import com.papeleria.model.Producto;
import com.papeleria.repository.CategoriaRepository;
import com.papeleria.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    @Autowired private ProductoRepository productoRepository;
    @Autowired private CategoriaRepository categoriaRepository;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listar() {
        List<Producto> productos = productoRepository.findByActivoTrue();
        List<Map<String, Object>> resultado = productos.stream().map(p -> {
            java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
            map.put("id",          p.getId());
            map.put("nombre",      p.getNombre());
            map.put("descripcion", p.getDescripcion() != null ? p.getDescripcion() : "");
            map.put("categoria",   java.util.Map.of("id", p.getCategoria().getId(), "nombre", p.getCategoria().getNombre()));
            map.put("categoriaId", p.getCategoria().getId());
            map.put("stock",       p.getStock());
            map.put("stockMinimo", p.getStockMinimo());
            map.put("precio",      p.getPrecio());
            map.put("stockBajo",   p.tieneStockBajo());
            return map;
        }).collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(resultado);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                   @RequestBody Map<String, Object> body) {
        if (!AutorizacionHelper.esAdmin(rol)) return AutorizacionHelper.accesoDenegado();
        try {
            Producto p = buildProducto(body, new Producto());
            return ResponseEntity.ok(productoRepository.save(p));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                        @PathVariable Integer id,
                                        @RequestBody Map<String, Object> body) {
        if (!AutorizacionHelper.esAdmin(rol)) return AutorizacionHelper.accesoDenegado();
        Optional<Producto> opt = productoRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            Producto p = buildProducto(body, opt.get());
            return ResponseEntity.ok(productoRepository.save(p));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                      @PathVariable Integer id) {
        if (!AutorizacionHelper.esAdmin(rol)) return AutorizacionHelper.accesoDenegado();
        Optional<Producto> opt = productoRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Producto p = opt.get();
        p.setActivo(false);
        productoRepository.save(p);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private Producto buildProducto(Map<String, Object> body, Producto p) throws Exception {
        String nombre = (String) body.get("nombre");
        if (nombre == null || nombre.isBlank()) throw new Exception("El nombre es requerido.");

        Object catIdObj = body.get("categoriaId");
        if (catIdObj == null) throw new Exception("La categoría es requerida.");
        Integer catId = Integer.parseInt(catIdObj.toString());

        Categoria cat = categoriaRepository.findById(catId)
                .orElseThrow(() -> new Exception("Categoría no encontrada."));

        p.setNombre(nombre.trim());
        p.setDescripcion((String) body.getOrDefault("descripcion", ""));
        p.setCategoria(cat);
        p.setStock(Integer.parseInt(body.getOrDefault("stock", "0").toString()));
        p.setStockMinimo(Integer.parseInt(body.getOrDefault("stockMinimo", "5").toString()));
        p.setPrecio(new BigDecimal(body.getOrDefault("precio", "0").toString()));
        p.setActivo(true);
        return p;
    }
}
