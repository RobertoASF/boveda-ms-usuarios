package cl.boveda.usuarios.dto;

import java.time.LocalDateTime;

/** El código se devuelve porque el proyecto no envía correos; en producción viajaría por correo. */
public record RecuperarResponse(String codigo, LocalDateTime expira) {
}
