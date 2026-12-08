package es.safareyes.coffestation.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

// quién hace la petición, sacado del token JWT por JwtAuthFilter.
// es el "principal" de la autenticación de Spring Security.
// rol: ADMIN, BARISTA o CLIENTE; clienteId solo lo tienen los clientes
public record UsuarioAutenticado(Long id, String nombre, String rol, Long clienteId) {

    public boolean esCliente() {
        return "CLIENTE".equals(rol);
    }

    // el usuario de la petición actual, si ha enviado un token válido
    public static Optional<UsuarioAutenticado> actual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado usuario) {
            return Optional.of(usuario);
        }
        return Optional.empty();
    }
}
