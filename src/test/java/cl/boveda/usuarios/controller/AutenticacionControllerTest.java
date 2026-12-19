package cl.boveda.usuarios.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.boveda.usuarios.comun.ReglaNegocioException;
import cl.boveda.usuarios.config.SeguridadConfig;
import cl.boveda.usuarios.dto.LoginRequest;
import cl.boveda.usuarios.dto.LoginResponse;
import cl.boveda.usuarios.dto.RecuperarResponse;
import cl.boveda.usuarios.dto.RegistroRequest;
import cl.boveda.usuarios.dto.RestablecerRequest;
import cl.boveda.usuarios.mapper.UsuarioMapper;
import cl.boveda.usuarios.service.AutenticacionService;
import cl.boveda.usuarios.soporte.Datos;

@WebMvcTest(AutenticacionController.class)
@Import(SeguridadConfig.class)
@ActiveProfiles("test")
class AutenticacionControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AutenticacionService servicio;

    @Test
    void registroEsPublicoYDevuelve201() throws Exception {
        when(servicio.registrar(any(RegistroRequest.class)))
            .thenReturn(UsuarioMapper.aRespuesta(Datos.usuario(1L, "ana", "CLIENTE")));

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nombreUsuario":"ana.perez","correo":"ana@correo.cl","clave":"Clave#2026","nombre":"Ana","apellido":"Pérez"}
                """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.exito").value(true))
            .andExpect(jsonPath("$.datos.rol").value("CLIENTE"));
    }

    @Test
    void registroValidaLosCampos() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nombreUsuario":"a","correo":"no-es-correo","clave":"debil","nombre":"","apellido":"Pérez","telefono":"12"}
                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.exito").value(false))
            .andExpect(jsonPath("$.datos.nombreUsuario").exists())
            .andExpect(jsonPath("$.datos.correo").exists())
            .andExpect(jsonPath("$.datos.clave").exists())
            .andExpect(jsonPath("$.datos.nombre").exists())
            .andExpect(jsonPath("$.datos.telefono").exists());
    }

    @Test
    void loginDevuelveElToken() throws Exception {
        when(servicio.iniciarSesion(any(LoginRequest.class))).thenReturn(
            new LoginResponse("abc.def.ghi", 28800, UsuarioMapper.aRespuesta(Datos.usuario(1L, "ana", "CLIENTE"))));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"ana\",\"clave\":\"Clave#2026\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datos.token").value("abc.def.ghi"));
    }

    @Test
    void loginConCredencialesInvalidasDevuelve401() throws Exception {
        when(servicio.iniciarSesion(any(LoginRequest.class)))
            .thenThrow(new ReglaNegocioException("Usuario o clave incorrectos", HttpStatus.UNAUTHORIZED));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"ana\",\"clave\":\"mala\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.mensaje").value("Usuario o clave incorrectos"));
    }

    @Test
    void loginConJsonInvalidoDevuelve400() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{malo"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void recuperarDevuelveElCodigo() throws Exception {
        when(servicio.solicitarRecuperacion(any()))
            .thenReturn(new RecuperarResponse("123456", LocalDateTime.now().plusMinutes(15)));

        mvc.perform(post("/api/auth/recuperar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@correo.cl\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datos.codigo").value("123456"));
    }

    @Test
    void restableceLaClave() throws Exception {
        mvc.perform(post("/api/auth/restablecer").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@correo.cl\",\"codigo\":\"123456\",\"nuevaClave\":\"Nueva#2026\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.mensaje").value("Clave actualizada"));
        verify(servicio).restablecerClave(any(RestablecerRequest.class));
    }

    @Test
    void restablecerValidaElCodigo() throws Exception {
        mvc.perform(post("/api/auth/restablecer").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@correo.cl\",\"codigo\":\"12\",\"nuevaClave\":\"Nueva#2026\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.datos.codigo").exists());
    }
}
