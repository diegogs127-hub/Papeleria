package com.papeleria.controller;

import com.papeleria.model.Categoria;
import com.papeleria.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
public class CategoriaController {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @GetMapping
    public ResponseEntity<List<Categoria>> listar() {
        return ResponseEntity.ok(categoriaRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                   @RequestBody Map<String, String> body) {
        if (!AutorizacionHelper.esAdmin(rol)) return AutorizacionHelper.accesoDenegado();
        String nombre = body.get("nombre");
        if (nombre == null || nombre.isBlank())
            return ResponseEntity.badRequest().body(Map.of("error", "El nombre es requerido."));

        if (categoriaRepository.existsByNombreIgnoreCase(nombre))
            return ResponseEntity.badRequest().body(Map.of("error", "Ya existe una categoría con ese nombre."));

        Categoria cat = new Categoria();
        cat.setNombre(nombre.trim());
        return ResponseEntity.ok(categoriaRepository.save(cat));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                        @PathVariable Integer id,
                                        @RequestBody Map<String, String> body) {
        if (!AutorizacionHelper.esAdmin(rol)) return AutorizacionHelper.accesoDenegado();
        Optional<Categoria> opt = categoriaRepository.findById(id);
        if (opt.isEmpty())
            return ResponseEntity.notFound().build();

        String nombre = body.get("nombre");
        if (nombre == null || nombre.isBlank())
            return ResponseEntity.badRequest().body(Map.of("error", "El nombre es requerido."));

        Categoria cat = opt.get();
        cat.setNombre(nombre.trim());
        return ResponseEntity.ok(categoriaRepository.save(cat));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@RequestHeader(value = "X-User-Rol", required = false) String rol,
                                      @PathVariable Integer id) {
        if (!AutorizacionHelper.esAdmin(rol)) return AutorizacionHelper.accesoDenegado();
        if (!categoriaRepository.existsById(id))
            return ResponseEntity.notFound().build();
        categoriaRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
