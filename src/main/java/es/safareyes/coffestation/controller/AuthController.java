package es.safareyes.coffestation.controller;

import es.safareyes.coffestation.dto.request.LoginRequest;
import es.safareyes.coffestation.dto.request.RegistroRequest;
import es.safareyes.coffestation.dto.response.AuthResponse;
import es.safareyes.coffestation.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// registro e inicio de sesión. Son públicos (SecurityConfig deja pasar /api/v1/auth/**)
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /api/v1/auth/login
    // cuerpo: { "usuario": "ana.lopez@correo.es", "password": "cambiar123" }
    // 200 con el token (caduca en 60 minutos); 400 si falta algo; 401 si no coinciden
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /auth/login");
        return authService.login(request);
    }

    // POST /api/v1/auth/registro
    // cuerpo: { "nombre": "Ana López", "email": "ana@correo.es", "dni": "12345678Z", "password": "secreto12" }
    // 201 con el token del cliente nuevo; 400 datos mal; 409 email o DNI ya registrados
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest request) {
        log.info("POST /auth/registro");
        return authService.registrar(request);
    }
}
