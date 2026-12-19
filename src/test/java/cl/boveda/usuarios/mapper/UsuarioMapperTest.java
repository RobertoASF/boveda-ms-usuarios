package cl.boveda.usuarios.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import cl.boveda.usuarios.soporte.Datos;

class UsuarioMapperTest {

    @Test
    void copiaLosDatosSinLaClave() {
        var respuesta = UsuarioMapper.aRespuesta(Datos.usuario(4L, "ana", "ADMIN"));
        assertThat(respuesta.id()).isEqualTo(4L);
        assertThat(respuesta.rol()).isEqualTo("ADMIN");
        assertThat(respuesta.correo()).isEqualTo("ana@correo.cl");
    }

    @Test
    void mapeaElRol() {
        assertThat(UsuarioMapper.aRespuesta(Datos.rol("MODERADOR")).nombre()).isEqualTo("MODERADOR");
    }

    @Test
    void limpiaTextosOpcionales() {
        assertThat(UsuarioMapper.limpiar(null)).isNull();
        assertThat(UsuarioMapper.limpiar("   ")).isNull();
        assertThat(UsuarioMapper.limpiar("  Santiago ")).isEqualTo("Santiago");
    }
}
