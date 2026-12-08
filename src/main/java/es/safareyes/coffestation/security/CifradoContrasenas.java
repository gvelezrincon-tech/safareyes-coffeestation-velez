package es.safareyes.coffestation.security;

import es.safareyes.coffestation.Modelo.Usuario;
import es.safareyes.coffestation.Repositorio.Usuariorepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// los datos de prueba traen las contraseñas en texto plano ("cambiar123").
// al arrancar, las que todavía no están cifradas se pasan a BCrypt (un hash BCrypt empieza por "$2").
// así no hay que tocar el script de datos y, después de la primera vez, ya no hace nada.
@Slf4j
@Component
@RequiredArgsConstructor
public class CifradoContrasenas implements ApplicationRunner {

    private final Usuariorepo usuariorepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Usuario> sinCifrar = usuariorepo.findAll().stream()
                .filter(u -> u.getContraseña() != null && !u.getContraseña().startsWith("$2"))
                .toList();
        sinCifrar.forEach(u -> u.setContraseña(passwordEncoder.encode(u.getContraseña())));
        usuariorepo.saveAll(sinCifrar);
        if (!sinCifrar.isEmpty()) {
            log.info("Contraseñas cifradas con BCrypt: {}", sinCifrar.size());
        }
    }
}
