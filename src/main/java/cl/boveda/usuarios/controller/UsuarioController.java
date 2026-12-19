package cl.boveda.usuarios.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.boveda.usuarios.comun.RespuestaApi;
import cl.boveda.usuarios.dto.CambioClaveRequest;
import cl.boveda.usuarios.dto.PerfilRequest;
import cl.boveda.usuarios.dto.RolResponse;
import cl.boveda.usuarios.dto.UsuarioActualizarRequest;
import cl.boveda.usuarios.dto.UsuarioCrearRequest;
import cl.boveda.usuarios.dto.UsuarioResponse;
import cl.boveda.usuarios.seguridad.UsuarioToken;
import cl.boveda.usuarios.service.UsuarioService;

@RestController
@RequestMapping("/api")
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/usuarios/me")
    public RespuestaApi<UsuarioResponse> miPerfil(@AuthenticationPrincipal Jwt jwt) {
        return RespuestaApi.ok(servicio.obtener(UsuarioToken.desde(jwt).id()));
    }

    @PutMapping("/usuarios/me")
    public RespuestaApi<UsuarioResponse> actualizarPerfil(@AuthenticationPrincipal Jwt jwt,
                                                          @Valid @RequestBody PerfilRequest datos) {
        return RespuestaApi.ok("Perfil actualizado", servicio.actualizarPerfil(UsuarioToken.desde(jwt).id(), datos));
    }

    @PutMapping("/usuarios/me/clave")
    public RespuestaApi<Void> cambiarClave(@AuthenticationPrincipal Jwt jwt,
                                           @Valid @RequestBody CambioClaveRequest datos) {
        servicio.cambiarClave(UsuarioToken.desde(jwt).id(), datos);
        return RespuestaApi.ok("Clave actualizada", null);
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public RespuestaApi<List<UsuarioResponse>> listar() {
        return RespuestaApi.ok(servicio.listar());
    }

    @GetMapping("/usuarios/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RespuestaApi<UsuarioResponse> obtener(@PathVariable Long id) {
        return RespuestaApi.ok(servicio.obtener(id));
    }

    @PostMapping("/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaApi<UsuarioResponse> crear(@Valid @RequestBody UsuarioCrearRequest datos) {
        return RespuestaApi.ok("Usuario creado", servicio.crear(datos));
    }

    @PutMapping("/usuarios/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RespuestaApi<UsuarioResponse> actualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                    @Valid @RequestBody UsuarioActualizarRequest datos) {
        return RespuestaApi.ok("Usuario actualizado", servicio.actualizar(id, datos, UsuarioToken.desde(jwt).id()));
    }

    @DeleteMapping("/usuarios/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RespuestaApi<Void> eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        servicio.eliminar(id, UsuarioToken.desde(jwt).id());
        return RespuestaApi.ok("Usuario eliminado", null);
    }

    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public RespuestaApi<List<RolResponse>> roles() {
        return RespuestaApi.ok(servicio.listarRoles());
    }
}
