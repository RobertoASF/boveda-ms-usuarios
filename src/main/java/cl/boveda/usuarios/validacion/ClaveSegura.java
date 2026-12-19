package cl.boveda.usuarios.validacion;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Exige 8 a 64 caracteres, mayúscula, minúscula, número, carácter especial y sin espacios.
 * El FrontEnd aplica las mismas reglas para avisar antes de enviar.
 */
@Documented
@Constraint(validatedBy = ClaveSeguraValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ClaveSegura {

    String message() default "La clave no cumple las reglas de seguridad";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
