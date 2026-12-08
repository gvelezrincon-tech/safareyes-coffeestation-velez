package es.safareyes.coffestation.Repositorio;

import es.safareyes.coffestation.Modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

public interface Clienterepo extends JpaRepository<Cliente, Long> {

    // EXTRA: cliente por su email
    Optional<Cliente> findByEmail(String email);

    // registro: no puede haber dos clientes con el mismo email o DNI
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDniIgnoreCase(String dni);

    // el cliente de un usuario (para meter su clienteId en el token)
    Optional<Cliente> findByUsuarioId(Long usuarioId);

}
