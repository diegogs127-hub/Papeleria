package com.papeleria.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public final class AutorizacionHelper {

    public static final String MENSAJE_SIN_PERMISOS = "No tienes permisos para realizar esta acción.";

    private AutorizacionHelper() {
    }

    public static boolean esAdmin(String rol) {
        return rol != null && rol.equalsIgnoreCase("ADMIN");
    }

    public static boolean esAdminOEmpleado(String rol) {
        return rol != null && (rol.equalsIgnoreCase("ADMIN") || rol.equalsIgnoreCase("EMPLEADO"));
    }

    public static ResponseEntity<Map<String, String>> accesoDenegado() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", MENSAJE_SIN_PERMISOS));
    }
}
