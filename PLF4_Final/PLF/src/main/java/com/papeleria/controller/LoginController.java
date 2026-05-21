package com.papeleria.controller;

import com.papeleria.model.Usuario;
import com.papeleria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LoginController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> autenticar(
            @RequestParam String username,
            @RequestParam String password) {

        System.out.println(">> Intento de login: " + username);

        Optional<Usuario> optUsuario = usuarioRepository.findByUsernameAndActivoTrue(username);

        if (optUsuario.isEmpty()) {
            System.out.println(">> Usuario no encontrado: " + username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("ok", false, "mensaje", "❌ Usuario o contraseña incorrectos."));
        }

        Usuario usuario = optUsuario.get();

        if (!encoder.matches(password, usuario.getPassword())) {
            System.out.println(">> Contraseña incorrecta para: " + username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("ok", false, "mensaje", "❌ Usuario o contraseña incorrectos."));
        }

        System.out.println(">> Login exitoso: " + usuario.getNombre() + " [" + usuario.getRol().getNombre() + "]");

        return ResponseEntity.ok(Map.of(
                "ok",        true,
                "id",        usuario.getId(),
                "nombre",    usuario.getNombre(),
                "rol",       usuario.getRol().getNombre(),
                "mensaje",   "✅ ¡Bienvenido, " + usuario.getNombre() + "!"
        ));
    }
}
