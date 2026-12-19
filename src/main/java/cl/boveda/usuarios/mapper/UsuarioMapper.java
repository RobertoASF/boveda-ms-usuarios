package cl.boveda.usuarios.mapper;

import cl.boveda.usuarios.dto.RolResponse;
import cl.boveda.usuarios.dto.UsuarioResponse;
import cl.boveda.usuarios.entity.Rol;
import cl.boveda.usuarios.entity.Usuario;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getNombreUsuario(),
            usuario.getCorreo(),
            usuario.getNombre(),
            usuario.getApellido(),
            usuario.getTelefono(),
            usuario.getDireccion(),
            usuario.getRol().getNombre(),
            usuario.isActivo(),
            usuario.getFechaRegistro());
    }

    public static RolResponse aRespuesta(Rol rol) {
        return new RolResponse(rol.getId(), rol.getNombre());
    }

    /** Guarda los textos sin espacios sobrantes y los opcionales vacíos como null. */
    public static String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
