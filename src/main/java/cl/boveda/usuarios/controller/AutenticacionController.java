package cl.boveda.usuarios.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.boveda.usuarios.comun.RespuestaApi;
import cl.boveda.usuarios.dto.LoginRequest;
import cl.boveda.usuarios.dto.LoginResponse;
import cl.boveda.usuarios.dto.RecuperarRequest;
import cl.boveda.usuarios.dto.RecuperarResponse;
import cl.boveda.usuarios.dto.RegistroRequest;
import cl.boveda.usuarios.dto.RestablecerRequest;
import cl.boveda.usuarios.dto.UsuarioResponse;
import cl.boveda.usuarios.service.AutenticacionService;

@RestController
@RequestMapping("/api/auth")
public class AutenticacionController {

    private final AutenticacionService servicio;

    public AutenticacionController(AutenticacionService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaApi<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest datos) {
        return RespuestaApi.ok("Cuenta creada", servicio.registrar(datos));
    }

    @PostMapping("/login")
    public RespuestaApi<LoginResponse> iniciarSesion(@Valid @RequestBody LoginRequest datos) {
        return RespuestaApi.ok("Sesión iniciada", servicio.iniciarSesion(datos));
    }

    @PostMapping("/recuperar")
    public RespuestaApi<RecuperarResponse> solicitarRecuperacion(@Valid @RequestBody RecuperarRequest datos) {
        return RespuestaApi.ok("Código de recuperación generado", servicio.solicitarRecuperacion(datos));
    }

    @PostMapping("/restablecer")
    public RespuestaApi<Void> restablecer(@Valid @RequestBody RestablecerRequest datos) {
        servicio.restablecerClave(datos);
        return RespuestaApi.ok("Clave actualizada", null);
    }
}
