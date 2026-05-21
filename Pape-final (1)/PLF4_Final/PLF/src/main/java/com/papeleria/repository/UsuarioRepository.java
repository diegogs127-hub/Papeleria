package com.papeleria.repository;

import com.papeleria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    // Spring genera la consulta SQL automáticamente a partir del nombre del método
    Optional<Usuario> findByUsernameAndActivoTrue(String username);
}
