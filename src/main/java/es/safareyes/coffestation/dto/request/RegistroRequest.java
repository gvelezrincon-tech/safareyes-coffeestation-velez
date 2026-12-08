package es.safareyes.coffestation.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// cuerpo de POST /api/v1/auth/registro: alta de un CLIENTE
// { "nombre": "Ana López", "email": "ana@correo.es", "dni": "12345678Z", "password": "secreto12" }
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede pasar de 100 caracteres")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "\\d{8}[A-Za-z]", message = "El DNI tiene que tener 8 números y una letra (p. ej. 12345678Z)")
        String dni,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña tiene que tener entre 8 y 72 caracteres")
        String password
) {
}
