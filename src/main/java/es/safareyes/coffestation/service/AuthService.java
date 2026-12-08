package es.safareyes.coffestation.service;

import es.safareyes.coffestation.dto.request.LoginRequest;
import es.safareyes.coffestation.dto.request.RegistroRequest;
import es.safareyes.coffestation.dto.response.AuthResponse;

// registro e inicio de sesión (endpoints comunes de la fase 4)
public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse registrar(RegistroRequest request);
}
