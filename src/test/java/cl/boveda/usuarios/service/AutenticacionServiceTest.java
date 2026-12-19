package cl.boveda.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.boveda.usuarios.comun.RecursoNoEncontradoException;
import cl.boveda.usuarios.comun.ReglaNegocioException;
import cl.boveda.usuarios.dto.LoginRequest;
import cl.boveda.usuarios.dto.RecuperarRequest;
import cl.boveda.usuarios.dto.RegistroRequest;
import cl.boveda.usuarios.dto.RestablecerRequest;
import cl.boveda.usuarios.entity.CodigoRecuperacion;
import cl.boveda.usuarios.entity.Rol;
import cl.boveda.usuarios.entity.Usuario;
import cl.boveda.usuarios.repository.CodigoRecuperacionRepository;
import cl.boveda.usuarios.repository.RolRepository;
import cl.boveda.usuarios.repository.UsuarioRepository;
import cl.boveda.usuarios.soporte.Datos;

@ExtendWith(MockitoExtension.class)
class AutenticacionServiceTest {

    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private RolRepository roles;
    @Mock
    private CodigoRecuperacionRepository codigos;
    @Mock
    private PasswordEncoder cifrador;
    @Mock
    private TokenService tokens;
    @InjectMocks
    private AutenticacionService servicio;

    private RegistroRequest registro() {
        return new RegistroRequest(" Ana.Perez ", "ANA@Correo.cl", "Clave#2026", " Ana ", " Pérez ", "", "  ");
    }

    @Test
    void registraUnClienteNormalizandoLosDatos() {
        when(usuarios.existsByNombreUsuario("ana.perez")).thenReturn(false);
        when(usuarios.existsByCorreo("ana@correo.cl")).thenReturn(false);
        when(cifrador.encode("Clave#2026")).thenReturn("hash");
        when(roles.findByNombre(Rol.CLIENTE)).thenReturn(Optional.of(Datos.rol(Rol.CLIENTE)));
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        var respuesta = servicio.registrar(registro());

        assertThat(respuesta.nombreUsuario()).isEqualTo("ana.perez");
        assertThat(respuesta.correo()).isEqualTo("ana@correo.cl");
        assertThat(respuesta.nombre()).isEqualTo("Ana");
        assertThat(respuesta.telefono()).isNull();
        assertThat(respuesta.rol()).isEqualTo(Rol.CLIENTE);
    }

    @Test
    void rechazaNombreDeUsuarioRepetido() {
        when(usuarios.existsByNombreUsuario("ana.perez")).thenReturn(true);

        assertThatThrownBy(() -> servicio.registrar(registro()))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("nombre de usuario");
    }

    @Test
    void rechazaCorreoRepetido() {
        when(usuarios.existsByCorreo("ana@correo.cl")).thenReturn(true);

        assertThatThrownBy(() -> servicio.registrar(registro()))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("correo");
    }

    @Test
    void fallaSiNoExisteElRolCliente() {
        when(roles.findByNombre(Rol.CLIENTE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.registrar(registro())).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void iniciaSesionConNombreDeUsuario() {
        Usuario ana = Datos.usuario(1L, "ana", Rol.CLIENTE);
        when(usuarios.findByNombreUsuario("ana")).thenReturn(Optional.of(ana));
        when(cifrador.matches("Clave#2026", "hash")).thenReturn(true);
        when(tokens.generar(ana)).thenReturn("token");
        when(tokens.segundosVigencia()).thenReturn(3600L);

        var respuesta = servicio.iniciarSesion(new LoginRequest(" ANA ", "Clave#2026"));

        assertThat(respuesta.token()).isEqualTo("token");
        assertThat(respuesta.expiraEnSegundos()).isEqualTo(3600L);
        assertThat(respuesta.usuario().id()).isEqualTo(1L);
    }

    @Test
    void iniciaSesionConCorreo() {
        Usuario ana = Datos.usuario(1L, "ana", Rol.CLIENTE);
        when(usuarios.findByCorreo("ana@correo.cl")).thenReturn(Optional.of(ana));
        when(cifrador.matches("Clave#2026", "hash")).thenReturn(true);
        when(tokens.generar(ana)).thenReturn("token");

        assertThat(servicio.iniciarSesion(new LoginRequest("ana@correo.cl", "Clave#2026")).token()).isEqualTo("token");
        verify(usuarios, never()).findByNombreUsuario(any());
    }

    @Test
    void rechazaClaveIncorrectaCon401() {
        when(usuarios.findByNombreUsuario("ana")).thenReturn(Optional.of(Datos.usuario(1L, "ana", Rol.CLIENTE)));
        when(cifrador.matches("mala", "hash")).thenReturn(false);

        assertThatThrownBy(() -> servicio.iniciarSesion(new LoginRequest("ana", "mala")))
            .isInstanceOfSatisfying(ReglaNegocioException.class,
                ex -> assertThat(ex.getEstado()).isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    @Test
    void rechazaCuentaDesactivadaCon403() {
        Usuario ana = Datos.usuario(1L, "ana", Rol.CLIENTE);
        ana.setActivo(false);
        when(usuarios.findByNombreUsuario("ana")).thenReturn(Optional.of(ana));
        when(cifrador.matches("Clave#2026", "hash")).thenReturn(true);

        assertThatThrownBy(() -> servicio.iniciarSesion(new LoginRequest("ana", "Clave#2026")))
            .isInstanceOfSatisfying(ReglaNegocioException.class,
                ex -> assertThat(ex.getEstado()).isEqualTo(HttpStatus.FORBIDDEN));
    }

    @Test
    void generaUnCodigoDeSeisDigitosEInvalidaLosAnteriores() {
        Usuario ana = Datos.usuario(1L, "ana", Rol.CLIENTE);
        CodigoRecuperacion anterior = new CodigoRecuperacion();
        when(usuarios.findByCorreo("ana@correo.cl")).thenReturn(Optional.of(ana));
        when(codigos.findByUsuarioAndUsadoFalse(ana)).thenReturn(List.of(anterior));

        var respuesta = servicio.solicitarRecuperacion(new RecuperarRequest("ana@correo.cl"));

        assertThat(respuesta.codigo()).matches("\\d{6}");
        assertThat(respuesta.expira()).isAfter(LocalDateTime.now().plusMinutes(AutenticacionService.MINUTOS_CODIGO - 1));
        assertThat(anterior.isUsado()).isTrue();
        verify(codigos).save(any(CodigoRecuperacion.class));
    }

    @Test
    void recuperarFallaSiElCorreoNoExiste() {
        when(usuarios.findByCorreo("nadie@correo.cl")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.solicitarRecuperacion(new RecuperarRequest("nadie@correo.cl")))
            .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void restableceLaClaveConUnCodigoVigente() {
        Usuario ana = Datos.usuario(1L, "ana", Rol.CLIENTE);
        CodigoRecuperacion codigo = new CodigoRecuperacion();
        codigo.setCodigo("123456");
        codigo.setExpira(LocalDateTime.now().plusMinutes(5));
        when(usuarios.findByCorreo("ana@correo.cl")).thenReturn(Optional.of(ana));
        when(codigos.findFirstByUsuarioAndCodigoAndUsadoFalseOrderByIdDesc(ana, "123456")).thenReturn(Optional.of(codigo));
        when(cifrador.encode("Nueva#2026")).thenReturn("nuevo-hash");

        servicio.restablecerClave(new RestablecerRequest("ana@correo.cl", "123456", "Nueva#2026"));

        assertThat(codigo.isUsado()).isTrue();
        assertThat(ana.getClaveHash()).isEqualTo("nuevo-hash");
    }

    @Test
    void rechazaUnCodigoExpirado() {
        Usuario ana = Datos.usuario(1L, "ana", Rol.CLIENTE);
        CodigoRecuperacion codigo = new CodigoRecuperacion();
        codigo.setExpira(LocalDateTime.now().minusMinutes(1));
        when(usuarios.findByCorreo("ana@correo.cl")).thenReturn(Optional.of(ana));
        when(codigos.findFirstByUsuarioAndCodigoAndUsadoFalseOrderByIdDesc(ana, "123456")).thenReturn(Optional.of(codigo));

        assertThatThrownBy(() -> servicio.restablecerClave(new RestablecerRequest("ana@correo.cl", "123456", "Nueva#2026")))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("expiró");
    }

    @Test
    void restablecerFallaSiElCorreoNoExiste() {
        when(usuarios.findByCorreo("nadie@correo.cl")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.restablecerClave(new RestablecerRequest("nadie@correo.cl", "123456", "Nueva#2026")))
            .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void elRegistroGuardaLaClaveCifrada() {
        when(cifrador.encode("Clave#2026")).thenReturn("hash-seguro");
        when(roles.findByNombre(Rol.CLIENTE)).thenReturn(Optional.of(Datos.rol(Rol.CLIENTE)));
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        servicio.registrar(registro());

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(guardado.capture());
        assertThat(guardado.getValue().getClaveHash()).isEqualTo("hash-seguro");
    }
}
