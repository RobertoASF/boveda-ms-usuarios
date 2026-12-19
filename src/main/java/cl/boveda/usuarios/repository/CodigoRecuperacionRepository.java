package cl.boveda.usuarios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.boveda.usuarios.entity.CodigoRecuperacion;
import cl.boveda.usuarios.entity.Usuario;

public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {

    List<CodigoRecuperacion> findByUsuarioAndUsadoFalse(Usuario usuario);

    Optional<CodigoRecuperacion> findFirstByUsuarioAndCodigoAndUsadoFalseOrderByIdDesc(Usuario usuario, String codigo);

    void deleteByUsuario(Usuario usuario);
}
