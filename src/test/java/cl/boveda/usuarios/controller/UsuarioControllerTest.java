package cl.boveda.usuarios.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.boveda.usuarios.comun.RecursoNoEncontradoException;
import cl.boveda.usuarios.config.SeguridadConfig;
import cl.boveda.usuarios.dto.CambioClaveRequest;
import cl.boveda.usuarios.dto.PerfilRequest;
import cl.boveda.usuarios.dto.RolResponse;
import cl.boveda.usuarios.dto.UsuarioActualizarRequest;
import cl.boveda.usuarios.dto.UsuarioCrearRequest;
import cl.boveda.usuarios.mapper.UsuarioMapper;
import cl.boveda.usuarios.service.UsuarioService;
import cl.boveda.usuarios.soporte.Datos;
import cl.boveda.usuarios.soporte.Tokens;

@WebMvcTest(UsuarioController.class)
@Import(SeguridadConfig.class)
@ActiveProfiles("test")
class UsuarioControllerTest {

    private static final String PERFIL = """
        {"correo":"ana@correo.cl","nombre":"Ana","apellido":"Pérez","telefono":"+56912345678","direccion":"Calle 1"}
        """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UsuarioService servicio;

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/usuarios/me"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.exito").value(false));
    }

    @Test
    void devuelveElPerfilDelUsuarioDelToken() throws Exception {
        when(servicio.obtener(7L)).thenReturn(UsuarioMapper.aRespuesta(Datos.usuario(7L, "ana", "CLIENTE")));

        mvc.perform(get("/api/usuarios/me").with(Tokens.como(7, "CLIENTE")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datos.nombreUsuario").value("ana"));
    }

    @Test
    void actualizaElPerfil() throws Exception {
        when(servicio.actualizarPerfil(eq(7L), any(PerfilRequest.class)))
            .thenReturn(UsuarioMapper.aRespuesta(Datos.usuario(7L, "ana", "CLIENTE")));

        mvc.perform(put("/api/usuarios/me").with(Tokens.como(7, "CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON).content(PERFIL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.mensaje").value("Perfil actualizado"));
    }

    @Test
    void cambiaLaClave() throws Exception {
        mvc.perform(put("/api/usuarios/me/clave").with(Tokens.como(7, "CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"claveActual\":\"Actual#2026\",\"nuevaClave\":\"Nueva#2026\"}"))
            .andExpect(status().isOk());
        verify(servicio).cambiarClave(eq(7L), any(CambioClaveRequest.class));
    }

    @Test
    void unClienteNoPuedeListarUsuarios() throws Exception {
        mvc.perform(get("/api/usuarios").with(Tokens.como(7, "CLIENTE")))
            .andExpect(status().isForbidden());
    }

    @Test
    void elAdministradorListaUsuarios() throws Exception {
        when(servicio.listar()).thenReturn(List.of(UsuarioMapper.aRespuesta(Datos.usuario(7L, "ana", "CLIENTE"))));

        mvc.perform(get("/api/usuarios").with(Tokens.como(1, "ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datos[0].id").value(7));
    }

    @Test
    void elAdministradorObtieneUnUsuario() throws Exception {
        when(servicio.obtener(7L)).thenReturn(UsuarioMapper.aRespuesta(Datos.usuario(7L, "ana", "CLIENTE")));

        mvc.perform(get("/api/usuarios/7").with(Tokens.como(1, "ADMIN")))
            .andExpect(status().isOk());
    }

    @Test
    void usuarioInexistenteDevuelve404() throws Exception {
        when(servicio.obtener(99L)).thenThrow(new RecursoNoEncontradoException("Usuario", 99L));

        mvc.perform(get("/api/usuarios/99").with(Tokens.como(1, "ADMIN")))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensaje").value("Usuario con id 99 no existe"));
    }

    @Test
    void elAdministradorCreaUnModerador() throws Exception {
        when(servicio.crear(any(UsuarioCrearRequest.class)))
            .thenReturn(UsuarioMapper.aRespuesta(Datos.usuario(8L, "mod", "MODERADOR")));

        mvc.perform(post("/api/usuarios").with(Tokens.como(1, "ADMIN")).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nombreUsuario":"moderador1","correo":"mod@correo.cl","clave":"Clave#2026","nombre":"M","apellido":"U","rol":"MODERADOR"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.datos.rol").value("MODERADOR"));
    }

    @Test
    void crearRechazaUnRolDesconocido() throws Exception {
        mvc.perform(post("/api/usuarios").with(Tokens.como(1, "ADMIN")).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nombreUsuario":"moderador1","correo":"mod@correo.cl","clave":"Clave#2026","nombre":"M","apellido":"U","rol":"JEFE"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.datos.rol").exists());
    }

    @Test
    void elAdministradorActualizaUnUsuario() throws Exception {
        when(servicio.actualizar(eq(7L), any(UsuarioActualizarRequest.class), eq(1L)))
            .thenReturn(UsuarioMapper.aRespuesta(Datos.usuario(7L, "ana", "MODERADOR")));

        mvc.perform(put("/api/usuarios/7").with(Tokens.como(1, "ADMIN")).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"correo":"ana@correo.cl","nombre":"Ana","apellido":"Pérez","rol":"MODERADOR","activo":true}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datos.rol").value("MODERADOR"));
    }

    @Test
    void elAdministradorEliminaUnUsuario() throws Exception {
        mvc.perform(delete("/api/usuarios/7").with(Tokens.como(1, "ADMIN")))
            .andExpect(status().isOk());
        verify(servicio).eliminar(7L, 1L);
    }

    @Test
    void elModeradorNoPuedeEliminar() throws Exception {
        mvc.perform(delete("/api/usuarios/7").with(Tokens.como(2, "MODERADOR")))
            .andExpect(status().isForbidden());
    }

    @Test
    void elAdministradorListaLosRoles() throws Exception {
        when(servicio.listarRoles()).thenReturn(List.of(new RolResponse(1, "CLIENTE")));

        mvc.perform(get("/api/roles").with(Tokens.como(1, "ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datos[0].nombre").value("CLIENTE"));
    }
}
