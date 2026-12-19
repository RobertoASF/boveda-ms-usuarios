package cl.boveda.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import cl.boveda.usuarios.validacion.ClaveSegura;

public record UsuarioCrearRequest(
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Pattern(regexp = "^[a-zA-Z0-9_.]{4,30}$", message = "Usa de 4 a 30 letras, números, punto o guion bajo")
    String nombreUsuario,

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 120, message = "El correo admite hasta 120 caracteres")
    String correo,

    @NotBlank(message = "La clave es obligatoria")
    @ClaveSegura
    String clave,

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
    String nombre,

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 60, message = "El apellido admite hasta 60 caracteres")
    String apellido,

    @Pattern(regexp = "^$|^\\+?[0-9]{8,15}$", message = "El teléfono debe tener de 8 a 15 dígitos")
    String telefono,

    @Size(max = 200, message = "La dirección admite hasta 200 caracteres")
    String direccion,

    @NotBlank(message = "El rol es obligatorio")
    @Pattern(regexp = "^(CLIENTE|MODERADOR|ADMIN)$", message = "El rol debe ser CLIENTE, MODERADOR o ADMIN")
    String rol) {
}
