package cl.boveda.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

import cl.boveda.usuarios.validacion.ClaveSegura;

public record CambioClaveRequest(
    @NotBlank(message = "Ingresa tu clave actual") String claveActual,
    @NotBlank(message = "Ingresa la nueva clave") @ClaveSegura String nuevaClave) {
}
