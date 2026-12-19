package cl.boveda.usuarios.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import cl.boveda.usuarios.entity.Rol;
import cl.boveda.usuarios.entity.Usuario;

@DataJpaTest
@ActiveProfiles("test")
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private RolRepository roles;

    private Usuario ana;

    @BeforeEach
    void preparar() {
        Rol cliente = roles.save(new Rol(1, Rol.CLIENTE));
        ana = new Usuario();
        ana.setNombreUsuario("ana");
        ana.setCorreo("ana@correo.cl");
        ana.setClaveHash("hash");
        ana.setNombre("Ana");
        ana.setApellido("Pérez");
        ana.setRol(cliente);
        ana = usuarios.save(ana);
    }

    @Test
    void asignaFechaDeRegistroAlGuardar() {
        assertThat(ana.getFechaRegistro()).isNotNull();
    }

    @Test
    void buscaPorNombreYCorreo() {
        assertThat(usuarios.findByNombreUsuario("ana")).isPresent();
        assertThat(usuarios.findByCorreo("ana@correo.cl")).isPresent();
        assertThat(usuarios.existsByCorreoAndIdNot("ana@correo.cl", ana.getId())).isFalse();
        assertThat(usuarios.existsByNombreUsuario("ana")).isTrue();
    }

    @Test
    void encuentraElRolPorNombre() {
        assertThat(roles.findByNombre(Rol.CLIENTE)).isPresent();
    }
}
