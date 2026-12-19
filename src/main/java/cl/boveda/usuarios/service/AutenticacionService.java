package cl.boveda.usuarios.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.boveda.usuarios.comun.RecursoNoEncontradoException;
import cl.boveda.usuarios.comun.ReglaNegocioException;
import cl.boveda.usuarios.dto.LoginRequest;
import cl.boveda.usuarios.dto.LoginResponse;
import cl.boveda.usuarios.dto.RecuperarRequest;
import cl.boveda.usuarios.dto.RecuperarResponse;
import cl.boveda.usuarios.dto.RegistroRequest;
import cl.boveda.usuarios.dto.RestablecerRequest;
import cl.boveda.usuarios.dto.UsuarioResponse;
import cl.boveda.usuarios.entity.CodigoRecuperacion;
import cl.boveda.usuarios.entity.Rol;
import cl.boveda.usuarios.entity.Usuario;
import cl.boveda.usuarios.mapper.UsuarioMapper;
import cl.boveda.usuarios.repository.CodigoRecuperacionRepository;
import cl.boveda.usuarios.repository.RolRepository;
import cl.boveda.usuarios.repository.UsuarioRepository;

@Service
public class AutenticacionService {

    static final int MINUTOS_CODIGO = 15;
    private static final String CREDENCIALES_INVALIDAS = "Usuario o clave incorrectos";

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final CodigoRecuperacionRepository codigos;
    private final PasswordEncoder cifrador;
    private final TokenService tokens;
    private final SecureRandom azar = new SecureRandom();

    public AutenticacionService(UsuarioRepository usuarios, RolRepository roles, CodigoRecuperacionRepository codigos,
                                PasswordEncoder cifrador, TokenService tokens) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.codigos = codigos;
        this.cifrador = cifrador;
        this.tokens = tokens;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest datos) {
        String nombreUsuario = normalizar(datos.nombreUsuario());
        String correo = normalizar(datos.correo());
        if (usuarios.existsByNombreUsuario(nombreUsuario)) {
            throw new ReglaNegocioException("El nombre de usuario ya está en uso", HttpStatus.CONFLICT);
        }
        if (usuarios.existsByCorreo(correo)) {
            throw new ReglaNegocioException("El correo ya está registrado", HttpStatus.CONFLICT);
        }
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setCorreo(correo);
        usuario.setClaveHash(cifrador.encode(datos.clave()));
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellido(datos.apellido().trim());
        usuario.setTelefono(UsuarioMapper.limpiar(datos.telefono()));
        usuario.setDireccion(UsuarioMapper.limpiar(datos.direccion()));
        usuario.setRol(buscarRol(Rol.CLIENTE));
        return UsuarioMapper.aRespuesta(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public LoginResponse iniciarSesion(LoginRequest datos) {
        String identificador = normalizar(datos.usuario());
        Usuario usuario = (identificador.contains("@")
                ? usuarios.findByCorreo(identificador)
                : usuarios.findByNombreUsuario(identificador))
            .filter(encontrado -> cifrador.matches(datos.clave(), encontrado.getClaveHash()))
            .orElseThrow(() -> new ReglaNegocioException(CREDENCIALES_INVALIDAS, HttpStatus.UNAUTHORIZED));
        if (!usuario.isActivo()) {
            throw new ReglaNegocioException("La cuenta está desactivada", HttpStatus.FORBIDDEN);
        }
        return new LoginResponse(tokens.generar(usuario), tokens.segundosVigencia(), UsuarioMapper.aRespuesta(usuario));
    }

    @Transactional
    public RecuperarResponse solicitarRecuperacion(RecuperarRequest datos) {
        Usuario usuario = usuarios.findByCorreo(normalizar(datos.correo()))
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe una cuenta con ese correo"));
        codigos.findByUsuarioAndUsadoFalse(usuario).forEach(anterior -> anterior.setUsado(true));

        CodigoRecuperacion codigo = new CodigoRecuperacion();
        codigo.setUsuario(usuario);
        codigo.setCodigo(String.format("%06d", azar.nextInt(1_000_000)));
        codigo.setExpira(LocalDateTime.now().plusMinutes(MINUTOS_CODIGO));
        codigos.save(codigo);
        return new RecuperarResponse(codigo.getCodigo(), codigo.getExpira());
    }

    @Transactional
    public void restablecerClave(RestablecerRequest datos) {
        Usuario usuario = usuarios.findByCorreo(normalizar(datos.correo()))
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe una cuenta con ese correo"));
        CodigoRecuperacion codigo = codigos
            .findFirstByUsuarioAndCodigoAndUsadoFalseOrderByIdDesc(usuario, datos.codigo())
            .filter(encontrado -> encontrado.vigente(LocalDateTime.now()))
            .orElseThrow(() -> new ReglaNegocioException("El código no es válido o ya expiró"));
        codigo.setUsado(true);
        usuario.setClaveHash(cifrador.encode(datos.nuevaClave()));
    }

    private Rol buscarRol(String nombre) {
        return roles.findByNombre(nombre)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol " + nombre));
    }

    static String normalizar(String texto) {
        return texto.trim().toLowerCase(Locale.ROOT);
    }
}
