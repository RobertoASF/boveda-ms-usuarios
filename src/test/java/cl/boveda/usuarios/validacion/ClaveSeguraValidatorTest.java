package cl.boveda.usuarios.validacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import jakarta.validation.ConstraintValidatorContext;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ClaveSeguraValidatorTest {

    private final ClaveSeguraValidator validador = new ClaveSeguraValidator();

    @Test
    void aceptaUnaClaveQueCumpleTodo() {
        assertThat(validador.isValid("Bóveda#2026", null)).isTrue();
    }

    @Test
    void nullSeDejaParaNotBlank() {
        assertThat(validador.isValid(null, null)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
        "Ab#1, al menos 8",
        "abcdefg#1, una mayúscula",
        "ABCDEFG#1, una minúscula",
        "Abcdefgh#, un número",
        "Abcdefgh1, carácter especial",
        "'Abc def#1', espacios"
    })
    void informaLaReglaIncumplida(String clave, String regla) {
        assertThat(ClaveSeguraValidator.errores(clave)).anyMatch(error -> error.contains(regla));
    }

    @Test
    void rechazaClavesDemasiadoLargas() {
        String larga = "Aa1#" + "x".repeat(61);
        assertThat(ClaveSeguraValidator.errores(larga)).anyMatch(error -> error.contains("como máximo 64"));
    }

    @Test
    void reemplazaElMensajePorLasReglasIncumplidas() {
        ConstraintValidatorContext contexto = mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);

        assertThat(validador.isValid("corta", contexto)).isFalse();

        verify(contexto).disableDefaultConstraintViolation();
        verify(contexto).buildConstraintViolationWithTemplate(anyString());
    }
}
