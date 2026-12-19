package cl.boveda.usuarios.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.boveda.usuarios.comun.RecursoNoEncontradoException;
import cl.boveda.usuarios.comun.ReglaNegocioException;
import cl.boveda.usuarios.dto.CambioClaveRequest;
import cl.boveda.usuarios.dto.PerfilRequest;
import cl.boveda.usuarios.dto.RolResponse;
import cl.boveda.usuarios.dto.UsuarioActualizarRequest;
import cl.boveda.usuarios.dto.UsuarioCrearRequest;
import cl.boveda.usuarios.dto.UsuarioResponse;
import cl.boveda.usuarios.entity.Rol;
import cl.boveda.usuarios.entity.Usuario;
import cl.boveda.usuarios.mapper.UsuarioMapper;
import cl.boveda.usuarios.repository.CodigoRecuperacionRepository;
import cl.boveda.usuarios.repository.RolRepository;
import cl.boveda.usuarios.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final CodigoRecuperacionRepository codigos;
    private final PasswordEncoder cifrador;

    public UsuarioService(UsuarioRepository usuarios, RolRepository roles, CodigoRecuperacionRepository codigos,
                          PasswordEncoder cifrador) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.codigos = codigos;
        this.cifrador = cifrador;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioMapper.aRespuesta(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarios.findAllByOrderByIdAsc().stream().map(UsuarioMapper::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public List<RolResponse> listarRoles() {
        return roles.findAll().stream().map(UsuarioMapper::aRespuesta).toList();
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(Long id, PerfilRequest datos) {
        Usuario usuario = buscar(id);
        asignarCorreo(usuario, datos.correo());
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellido(datos.apellido().trim());
        usuario.setTelefono(UsuarioMapper.limpiar(datos.telefono()));
        usuario.setDireccion(UsuarioMapper.limpiar(datos.direccion()));
        return UsuarioMapper.aRespuesta(usuario);
    }

    @Transactional
    public void cambiarClave(Long id, CambioClaveRequest datos) {
        Usuario usuario = buscar(id);
        if (!cifrador.matches(datos.claveActual(), usuario.getClaveHash())) {
            throw new ReglaNegocioException("La clave actual no es correcta");
        }
        if (datos.claveActual().equals(datos.nuevaClave())) {
            throw new ReglaNegocioException("La nueva clave debe ser distinta de la actual");
        }
        usuario.setClaveHash(cifrador.encode(datos.nuevaClave()));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCrearRequest datos) {
        String nombreUsuario = AutenticacionService.normalizar(datos.nombreUsuario());
        if (usuarios.existsByNombreUsuario(nombreUsuario)) {
            throw new ReglaNegocioException("El nombre de usuario ya está en uso", HttpStatus.CONFLICT);
        }
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        asignarCorreo(usuario, datos.correo());
        usuario.setClaveHash(cifrador.encode(datos.clave()));
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellido(datos.apellido().trim());
        usuario.setTelefono(UsuarioMapper.limpiar(datos.telefono()));
        usuario.setDireccion(UsuarioMapper.limpiar(datos.direccion()));
        usuario.setRol(buscarRol(datos.rol()));
        return UsuarioMapper.aRespuesta(usuarios.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioActualizarRequest datos, Long idAdministrador) {
        Usuario usuario = buscar(id);
        if (id.equals(idAdministrador) && (!Rol.ADMIN.equals(datos.rol()) || !datos.activo())) {
            throw new ReglaNegocioException("No puedes quitarte el rol de administrador ni desactivar tu cuenta");
        }
        asignarCorreo(usuario, datos.correo());
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellido(datos.apellido().trim());
        usuario.setTelefono(UsuarioMapper.limpiar(datos.telefono()));
        usuario.setDireccion(UsuarioMapper.limpiar(datos.direccion()));
        usuario.setRol(buscarRol(datos.rol()));
        usuario.setActivo(datos.activo());
        return UsuarioMapper.aRespuesta(usuario);
    }

    @Transactional
    public void eliminar(Long id, Long idAdministrador) {
        if (id.equals(idAdministrador)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        Usuario usuario = buscar(id);
        codigos.deleteByUsuario(usuario);
        usuarios.delete(usuario);
    }

    private void asignarCorreo(Usuario usuario, String correo) {
        String normalizado = AutenticacionService.normalizar(correo);
        boolean ocupado = usuario.getId() == null
            ? usuarios.existsByCorreo(normalizado)
            : usuarios.existsByCorreoAndIdNot(normalizado, usuario.getId());
        if (ocupado) {
            throw new ReglaNegocioException("El correo ya está registrado", HttpStatus.CONFLICT);
        }
        usuario.setCorreo(normalizado);
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    private Rol buscarRol(String nombre) {
        return roles.findByNombre(nombre)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol " + nombre));
    }
}
