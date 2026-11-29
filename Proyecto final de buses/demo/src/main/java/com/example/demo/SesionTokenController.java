package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SesionTokenController {

    private final JwtService jwtService;

    public SesionTokenController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/sesion/token")
    public ResponseEntity<?> obtenerToken(Authentication autenticacion) {

        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Debes iniciar sesión.");
        }

        if (!(autenticacion.getPrincipal() instanceof UsuarioPrincipal principal)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No se pudo identificar al usuario.");
        }

        String token = jwtService.generarToken(principal);

        return ResponseEntity.ok(
                new TokenRespuesta(
                        token,
                        "Bearer",
                        jwtService.obtenerDuracion()));
    }

    public record TokenRespuesta(
            String token,
            String tipo,
            long expiraEn) {
    }
}
