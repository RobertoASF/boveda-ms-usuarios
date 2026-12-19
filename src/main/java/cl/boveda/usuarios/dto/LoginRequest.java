package cl.boveda.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

/** El campo usuario acepta el nombre de usuario o el correo. */
public record LoginRequest(
    @NotBlank(message = "Ingresa tu usuario o correo") String usuario,
    @NotBlank(message = "Ingresa tu clave") String clave) {
}
