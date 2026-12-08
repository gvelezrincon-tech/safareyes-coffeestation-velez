package es.safareyes.coffestation.dto.response;

// respuesta de login y registro: el token JWT y los datos del usuario para el front
// { "token": "eyJ...", "tipo": "Bearer", "expiraEn": 3600,
//   "usuario": { "id": 4, "nombre": "Ana López", "rol": "CLIENTE", "email": "ana.lopez@correo.es", "clienteId": 1 } }
public record AuthResponse(
        String token,
        String tipo,
        long expiraEn, // segundos que dura el token
        UsuarioResponse usuario
) {

    // datos públicos del usuario que ha entrado (nunca la contraseña)
    public record UsuarioResponse(
            Long id,
            String nombre,
            String rol, // ADMIN, BARISTA o CLIENTE
            String email, // solo los clientes
            Long clienteId // solo los clientes
    ) {
    }
}
