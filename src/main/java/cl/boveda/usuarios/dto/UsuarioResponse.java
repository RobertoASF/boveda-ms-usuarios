package cl.boveda.usuarios.dto;

import java.time.LocalDateTime;

public record UsuarioResponse(
    Long id,
    String nombreUsuario,
    String correo,
    String nombre,
    String apellido,
    String telefono,
    String direccion,
    String rol,
    boolean activo,
    LocalDateTime fechaRegistro) {
}
