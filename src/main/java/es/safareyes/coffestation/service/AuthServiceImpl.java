package es.safareyes.coffestation.service;

import es.safareyes.coffestation.Modelo.Cliente;
import es.safareyes.coffestation.Modelo.Usuario;
import es.safareyes.coffestation.Repositorio.Clienterepo;
import es.safareyes.coffestation.Repositorio.Usuariorepo;
import es.safareyes.coffestation.dto.request.LoginRequest;
import es.safareyes.coffestation.dto.request.RegistroRequest;
import es.safareyes.coffestation.dto.response.AuthResponse;
import es.safareyes.coffestation.exception.CredencialesInvalidasException;
import es.safareyes.coffestation.exception.RecursoDuplicadoException;
import es.safareyes.coffestation.security.JwtService;
import es.safareyes.coffestation.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final Usuariorepo usuariorepo;
    private final Clienterepo clienterepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // POST /api/v1/auth/login
    // los clientes entran con su email; el personal (que no tiene email) con su nombre de usuario.
    // 401 si no existe o la contraseña no coincide (mismo mensaje en los dos casos)
    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identificador = request.usuario().trim();
        log.info("Login de {}", identificador);

        Usuario usuario = buscarUsuario(identificador)
                .filter(u -> passwordEncoder.matches(request.password(), u.getContraseña()))
                .orElseThrow(() -> {
                    log.warn("Login fallido de {}", identificador);
                    return new CredencialesInvalidasException();
                });

        Cliente cliente = clienterepo.findByUsuarioId(usuario.getId()).orElse(null);
        return respuesta(usuario, cliente);
    }

    // POST /api/v1/auth/registro: alta de un usuario con rol CLIENTE y su ficha de cliente.
    // el personal (ADMIN, BARISTA) no se puede registrar: se crea desde los datos de la bd.
    // 409 si el email o el DNI ya están registrados
    @Override
    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String dni = request.dni().trim().toUpperCase(Locale.ROOT);
        log.info("Registro de {}", email);

        if (clienterepo.existsByEmailIgnoreCase(email)) {
            throw new RecursoDuplicadoException("Ya hay una cuenta con el email " + email);
        }
        if (clienterepo.existsByDniIgnoreCase(dni)) {
            throw new RecursoDuplicadoException("Ya hay una cuenta con ese DNI");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(email); // el usuario de un cliente es su email
        usuario.setContraseña(passwordEncoder.encode(request.password()));
        usuario.setRol("cliente");
        usuariorepo.save(usuario);

        Cliente cliente = new Cliente();
        cliente.setNombre(request.nombre().trim());
        cliente.setEmail(email);
        cliente.setDni(dni);
        cliente.setUsuario(usuario);
        clienterepo.save(cliente);

        // nada más registrarse queda dentro: se devuelve ya su token
        return respuesta(usuario, cliente);
    }

    // si lo escrito tiene @ es un email de cliente; si no, el nombre de usuario
    private Optional<Usuario> buscarUsuario(String identificador) {
        if (identificador.contains("@")) {
            return clienterepo.findByEmail(identificador.toLowerCase(Locale.ROOT)).map(Cliente::getUsuario);
        }
        return usuariorepo.findFirstByNombre(identificador);
    }

    private AuthResponse respuesta(Usuario usuario, Cliente cliente) {
        // en la bd el rol va en minúsculas (admin, barista, cliente); en el token, en mayúsculas
        String rol = usuario.getRol().toUpperCase(Locale.ROOT);
        Long clienteId = cliente != null ? cliente.getId() : null;
        String nombre = cliente != null ? cliente.getNombre() : usuario.getNombre();

        String token = jwtService.generarToken(new UsuarioAutenticado(usuario.getId(), nombre, rol, clienteId));
        var datos = new AuthResponse.UsuarioResponse(usuario.getId(), nombre, rol,
                cliente != null ? cliente.getEmail() : null, clienteId);
        return new AuthResponse(token, "Bearer", jwtService.segundosDeValidez(), datos);
    }
}
