package es.safareyes.coffestation.dto.request;

import jakarta.validation.constraints.NotBlank;

// cuerpo de POST /api/v1/auth/login
// { "usuario": "ana.lopez@correo.es", "password": "cambiar123" }
// "usuario" vale el email (los clientes) o el nombre de usuario (el personal: laura.mendez, barista.pablo...)
public record LoginRequest(
        @NotBlank(message = "Escribe tu email o tu usuario")
        String usuario,

        @NotBlank(message = "Escribe la contraseña")
        String password
) {
}
