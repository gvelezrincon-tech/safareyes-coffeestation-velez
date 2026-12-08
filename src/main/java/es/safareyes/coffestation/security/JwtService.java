package es.safareyes.coffestation.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

// crea y comprueba los tokens JWT (firmados con HMAC-SHA256)
// dentro del token va: sub = id del usuario, nombre, rol y clienteId (si es cliente)
@Slf4j
@Service
public class JwtService {

    private final SecretKey clave;
    private final Duration duracion;

    public JwtService(@Value("${app.jwt.secret:}") String secreto,
                      @Value("${app.jwt.expiracion-minutos:60}") long minutos) {
        if (secreto == null || secreto.length() < 32) {
            // sin JWT_SECRET en el .env se genera una clave al arrancar: sirve para desarrollo,
            // pero los tokens dejan de valer cada vez que se reinicia la API
            log.warn("JWT_SECRET no definido (o con menos de 32 caracteres): se usa una clave temporal");
            this.clave = Jwts.SIG.HS256.key().build();
        } else {
            this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        }
        this.duracion = Duration.ofMinutes(minutos);
    }

    // segundos que dura un token (se lo decimos al front en la respuesta del login)
    public long segundosDeValidez() {
        return duracion.toSeconds();
    }

    public String generarToken(UsuarioAutenticado usuario) {
        Instant ahora = Instant.now();
        var builder = Jwts.builder()
                .subject(String.valueOf(usuario.id()))
                .claim("nombre", usuario.nombre())
                .claim("rol", usuario.rol())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(duracion)))
                .signWith(clave);
        if (usuario.clienteId() != null) {
            builder.claim("clienteId", usuario.clienteId());
        }
        return builder.compact();
    }

    // lee el token: si la firma no cuadra, está mal formado o ha caducado devuelve vacío
    public Optional<UsuarioAutenticado> leerToken(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(clave).build()
                    .parseSignedClaims(token).getPayload();
            Number clienteId = claims.get("clienteId", Number.class);
            return Optional.of(new UsuarioAutenticado(
                    Long.valueOf(claims.getSubject()),
                    claims.get("nombre", String.class),
                    claims.get("rol", String.class),
                    clienteId == null ? null : clienteId.longValue()));
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token no válido: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
