package cl.boveda.usuarios.soporte;

import java.time.LocalDateTime;

import cl.boveda.usuarios.entity.Rol;
import cl.boveda.usuarios.entity.Usuario;

/** Usuarios sintéticos para las pruebas; no corresponden a cuentas reales. */
public final class Datos {

    private Datos() {
    }

    public static Rol rol(String nombre) {
        int id = switch (nombre) {
            case Rol.CLIENTE -> 1;
            case Rol.MODERADOR -> 2;
            default -> 3;
        };
        return new Rol(id, nombre);
    }

    public static Usuario usuario(Long id, String nombreUsuario, String rol) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setCorreo(nombreUsuario + "@correo.cl");
        usuario.setClaveHash("hash");
        usuario.setNombre("Nombre");
        usuario.setApellido("Apellido");
        usuario.setRol(rol(rol));
        usuario.setActivo(true);
        usuario.setFechaRegistro(LocalDateTime.of(2026, 12, 1, 10, 0));
        return usuario;
    }
}
