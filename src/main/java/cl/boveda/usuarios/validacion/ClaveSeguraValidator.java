package cl.boveda.usuarios.validacion;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ClaveSeguraValidator implements ConstraintValidator<ClaveSegura, String> {

    public static final int LARGO_MINIMO = 8;
    public static final int LARGO_MAXIMO = 64;

    @Override
    public boolean isValid(String clave, ConstraintValidatorContext contexto) {
        if (clave == null) {
            return true; // @NotBlank se encarga del valor vacío
        }
        List<String> errores = errores(clave);
        if (errores.isEmpty()) {
            return true;
        }
        contexto.disableDefaultConstraintViolation();
        contexto.buildConstraintViolationWithTemplate(String.join(", ", errores)).addConstraintViolation();
        return false;
    }

    /** Devuelve cada regla incumplida para mostrarlas todas de una vez. */
    public static List<String> errores(String clave) {
        List<String> errores = new ArrayList<>();
        if (clave.length() < LARGO_MINIMO) {
            errores.add("debe tener al menos " + LARGO_MINIMO + " caracteres");
        }
        if (clave.length() > LARGO_MAXIMO) {
            errores.add("debe tener como máximo " + LARGO_MAXIMO + " caracteres");
        }
        if (clave.chars().noneMatch(Character::isUpperCase)) {
            errores.add("debe incluir una mayúscula");
        }
        if (clave.chars().noneMatch(Character::isLowerCase)) {
            errores.add("debe incluir una minúscula");
        }
        if (clave.chars().noneMatch(Character::isDigit)) {
            errores.add("debe incluir un número");
        }
        if (clave.chars().allMatch(Character::isLetterOrDigit)) {
            errores.add("debe incluir un carácter especial");
        }
        if (clave.chars().anyMatch(Character::isWhitespace)) {
            errores.add("no debe contener espacios");
        }
        return errores;
    }
}
