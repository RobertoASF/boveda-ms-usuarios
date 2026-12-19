package cl.boveda.usuarios.dto;

public record LoginResponse(String token, long expiraEnSegundos, UsuarioResponse usuario) {
}
