package com.papeleria.controller;

import com.papeleria.model.Rol;
import com.papeleria.model.Usuario;
import com.papeleria.repository.RolRepository;
import com.papeleria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private RolRepository     rolRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @GetMapping
    public ResponseEntity<?> listar(@RequestHeader(value = "X-User-Rol", required = false) String rolHeader) {
        if (!AutorizacionHelper.esAdmin(rolHeader)) return AutorizacionHelper.accesoDenegado();
        List<Map<String, Object>> lista = usuarioRepository.findAll().stream().map(u -> Map.<String, Object>of(
            "id",      u.getId(),
            "nombre",  u.getNombre(),
            "username",u.getUsername(),
            "rol",     u.getRol().getNombre(),
            "rolId",   u.getRol().getId(),
            "activo",  u.getActivo()
        )).collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/roles")
    public ResponseEntity<?> listarRoles(@RequestHeader(value = "X-User-Rol", required = false) String rolHeader) {
        if (!AutorizacionHelper.esAdmin(rolHeader)) return AutorizacionHelper.accesoDenegado();
        return ResponseEntity.ok(rolRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestHeader(value = "X-User-Rol", required = false) String rolHeader,
                                   @RequestBody Map<String, Object> body) {
        if (!AutorizacionHelper.esAdmin(rolHeader)) return AutorizacionHelper.accesoDenegado();
        try {
            String username = body.get("username").toString();
            String password = body.get("password").toString();
            String nombre   = body.get("nombre").toString();
            Integer rolId   = Integer.parseInt(body.get("rolId").toString());

            if (usuarioRepository.findByUsernameAndActivoTrue(username).isPresent())
                return ResponseEntity.badRequest().body(Map.of("error", "El usuario ya existe."));

            Rol rol = rolRepository.findById(rolId)
                    .orElseThrow(() -> new Exception("Rol no encontrado."));

            Usuario u = new Usuario();
            u.setUsername(username.trim());
            u.setPassword(encoder.encode(password));
            u.setNombre(nombre.trim());
            u.setRol(rol);
            u.setActivo(true);

            usuarioRepository.save(u);
            return ResponseEntity.ok(Map.of("ok", true, "mensaje", "Usuario creado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@RequestHeader(value = "X-User-Rol", required = false) String rolHeader,
                                        @PathVariable Integer id,
                                        @RequestBody Map<String, Object> body) {
        if (!AutorizacionHelper.esAdmin(rolHeader)) return AutorizacionHelper.accesoDenegado();
        Optional<Usuario> opt = usuarioRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        try {
            Usuario u = opt.get();
            if (body.containsKey("nombre"))   u.setNombre(body.get("nombre").toString().trim());
            if (body.containsKey("rolId")) {
                Integer rolId = Integer.parseInt(body.get("rolId").toString());
                Rol rol = rolRepository.findById(rolId)
                        .orElseThrow(() -> new Exception("Rol no encontrado."));
                u.setRol(rol);
            }
            if (body.containsKey("password") && !body.get("password").toString().isBlank())
                u.setPassword(encoder.encode(body.get("password").toString()));

            usuarioRepository.save(u);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<?> toggleActivo(@RequestHeader(value = "X-User-Rol", required = false) String rolHeader,
                                          @PathVariable Integer id) {
        if (!AutorizacionHelper.esAdmin(rolHeader)) return AutorizacionHelper.accesoDenegado();
        Optional<Usuario> opt = usuarioRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Usuario u = opt.get();
        u.setActivo(!u.getActivo());
        usuarioRepository.save(u);
        return ResponseEntity.ok(Map.of("ok", true, "activo", u.getActivo()));
    }
}
