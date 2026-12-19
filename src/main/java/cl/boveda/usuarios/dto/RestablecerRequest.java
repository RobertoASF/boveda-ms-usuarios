package cl.boveda.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import cl.boveda.usuarios.validacion.ClaveSegura;

public record RestablecerRequest(
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    String correo,

    @NotBlank(message = "El código es obligatorio")
    @Pattern(regexp = "^[0-9]{6}$", message = "El código tiene 6 dígitos")
    String codigo,

    @NotBlank(message = "Ingresa la nueva clave")
    @ClaveSegura
    String nuevaClave) {
}
