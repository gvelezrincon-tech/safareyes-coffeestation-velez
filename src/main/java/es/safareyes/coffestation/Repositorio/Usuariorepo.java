package es.safareyes.coffestation.Repositorio;

import es.safareyes.coffestation.Modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

public interface Usuariorepo extends JpaRepository<Usuario, Long> {

    // login del personal: por su nombre de usuario (laura.mendez, barista.pablo...)
    Optional<Usuario> findFirstByNombre(String nombre);

}
