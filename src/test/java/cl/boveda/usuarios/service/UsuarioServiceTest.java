package cl.boveda.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.boveda.usuarios.comun.RecursoNoEncontradoException;
import cl.boveda.usuarios.comun.ReglaNegocioException;
import cl.boveda.usuarios.dto.CambioClaveRequest;
import cl.boveda.usuarios.dto.PerfilRequest;
import cl.boveda.usuarios.dto.UsuarioActualizarRequest;
import cl.boveda.usuarios.dto.UsuarioCrearRequest;
import cl.boveda.usuarios.entity.Rol;
import cl.boveda.usuarios.entity.Usuario;
import cl.boveda.usuarios.repository.CodigoRecuperacionRepository;
import cl.boveda.usuarios.repository.RolRepository;
import cl.boveda.usuarios.repository.UsuarioRepository;
import cl.boveda.usuarios.soporte.Datos;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private RolRepository roles;
    @Mock
    private CodigoRecuperacionRepository codigos;
    @Mock
    private PasswordEncoder cifrador;
    @InjectMocks
    private UsuarioService servicio;

    @Test
    void obtieneUnUsuario() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(Datos.usuario(1L, "ana", Rol.CLIENTE)));
        assertThat(servicio.obtener(1L).nombreUsuario()).isEqualTo("ana");
    }

    @Test
    void obtenerFallaSiNoExiste() {
        when(usuarios.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.obtener(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void listaUsuariosYRoles() {
        when(usuarios.findAllByOrderByIdAsc()).thenReturn(List.of(Datos.usuario(1L, "ana", Rol.CLIENTE)));
        when(roles.findAll()).thenReturn(List.of(Datos.rol(Rol.CLIENTE), Datos.rol(Rol.ADMIN)));

        assertThat(servicio.listar()).hasSize(1);
        assertThat(servicio.listarRoles()).extracting("nombre").containsExactly(Rol.CLIENTE, Rol.ADMIN);
    }

    @Test
    void actualizaElPerfil() {
        Usuario ana = Datos.usuario(1L, "ana", Rol.CLIENTE);
        when(usuarios.findById(1L)).thenReturn(Optional.of(ana));
        when(usuarios.existsByCorreoAndIdNot("nuevo@correo.cl", 1L)).thenReturn(false);

        var respuesta = servicio.actualizarPerfil(1L,
            new PerfilRequest("Nuevo@Correo.cl", "Ana", "Soto", "+56912345678", "Av. Siempre Viva 123"));

        assertThat(respuesta.correo()).isEqualTo("nuevo@correo.cl");
        assertThat(respuesta.apellido()).isEqualTo("Soto");
        assertThat(respuesta.direccion()).isEqualTo("Av. Siempre Viva 123");
    }

    @Test
    void elPerfilNoPuedeUsarUnCorreoAjeno() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(Datos.usuario(1L, "ana", Rol.CLIENTE)));
        when(usuarios.existsByCorreoAndIdNot("otro@correo.cl", 1L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.actualizarPerfil(1L, new PerfilRequest("otro@correo.cl", "A", "B", null, null)))
            .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void cambiaLaClave() {
        Usuario ana = Datos.usuario(1L, "ana", Rol.CLIENTE);
        when(usuarios.findById(1L)).thenReturn(Optional.of(ana));
        when(cifrador.matches("Actual#2026", "hash")).thenReturn(true);
        when(cifrador.encode("Nueva#2026")).thenReturn("nuevo-hash");

        servicio.cambiarClave(1L, new CambioClaveRequest("Actual#2026", "Nueva#2026"));

        assertThat(ana.getClaveHash()).isEqualTo("nuevo-hash");
    }

    @Test
    void cambiarClaveExigeLaClaveActualCorrecta() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(Datos.usuario(1L, "ana", Rol.CLIENTE)));
        when(cifrador.matches("Mala#2026", "hash")).thenReturn(false);

        assertThatThrownBy(() -> servicio.cambiarClave(1L, new CambioClaveRequest("Mala#2026", "Nueva#2026")))
            .hasMessageContaining("actual no es correcta");
    }

    @Test
    void laNuevaClaveDebeSerDistinta() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(Datos.usuario(1L, "ana", Rol.CLIENTE)));
        when(cifrador.matches("Igual#2026", "hash")).thenReturn(true);

        assertThatThrownBy(() -> servicio.cambiarClave(1L, new CambioClaveRequest("Igual#2026", "Igual#2026")))
            .hasMessageContaining("distinta");
    }

    private UsuarioCrearRequest nuevoModerador() {
        return new UsuarioCrearRequest("Mod.Uno", "mod@correo.cl", "Clave#2026", "Mod", "Uno", null, null, Rol.MODERADOR);
    }

    @Test
    void elAdministradorCreaUsuariosConRol() {
        when(usuarios.existsByNombreUsuario("mod.uno")).thenReturn(false);
        when(usuarios.existsByCorreo("mod@correo.cl")).thenReturn(false);
        when(cifrador.encode("Clave#2026")).thenReturn("hash");
        when(roles.findByNombre(Rol.MODERADOR)).thenReturn(Optional.of(Datos.rol(Rol.MODERADOR)));
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        var respuesta = servicio.crear(nuevoModerador());

        assertThat(respuesta.rol()).isEqualTo(Rol.MODERADOR);
        assertThat(respuesta.nombreUsuario()).isEqualTo("mod.uno");
    }

    @Test
    void crearRechazaNombreRepetido() {
        when(usuarios.existsByNombreUsuario("mod.uno")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(nuevoModerador())).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void crearRechazaCorreoRepetido() {
        when(usuarios.existsByCorreo("mod@correo.cl")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(nuevoModerador())).hasMessageContaining("correo");
    }

    @Test
    void crearFallaConRolInexistente() {
        when(roles.findByNombre(Rol.MODERADOR)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.crear(nuevoModerador())).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void elAdministradorCambiaRolYEstadoDeOtroUsuario() {
        Usuario ana = Datos.usuario(5L, "ana", Rol.CLIENTE);
        when(usuarios.findById(5L)).thenReturn(Optional.of(ana));
        when(roles.findByNombre(Rol.MODERADOR)).thenReturn(Optional.of(Datos.rol(Rol.MODERADOR)));

        var respuesta = servicio.actualizar(5L,
            new UsuarioActualizarRequest("ana@correo.cl", "Ana", "Pérez", null, null, Rol.MODERADOR, false), 1L);

        assertThat(respuesta.rol()).isEqualTo(Rol.MODERADOR);
        assertThat(respuesta.activo()).isFalse();
    }

    @Test
    void elAdministradorNoSeQuitaSuPropioRol() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(Datos.usuario(1L, "admin", Rol.ADMIN)));

        assertThatThrownBy(() -> servicio.actualizar(1L,
            new UsuarioActualizarRequest("admin@correo.cl", "A", "B", null, null, Rol.CLIENTE, true), 1L))
            .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void elAdministradorNoSeDesactivaASiMismo() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(Datos.usuario(1L, "admin", Rol.ADMIN)));

        assertThatThrownBy(() -> servicio.actualizar(1L,
            new UsuarioActualizarRequest("admin@correo.cl", "A", "B", null, null, Rol.ADMIN, false), 1L))
            .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void eliminaUnUsuarioYSusCodigos() {
        Usuario ana = Datos.usuario(5L, "ana", Rol.CLIENTE);
        when(usuarios.findById(5L)).thenReturn(Optional.of(ana));

        servicio.eliminar(5L, 1L);

        verify(codigos).deleteByUsuario(ana);
        verify(usuarios).delete(ana);
    }

    @Test
    void noSePuedeEliminarLaPropiaCuenta() {
        assertThatThrownBy(() -> servicio.eliminar(1L, 1L)).isInstanceOf(ReglaNegocioException.class);
    }
}
