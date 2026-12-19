package cl.boveda.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Rol {

    public static final String CLIENTE = "CLIENTE";
    public static final String MODERADOR = "MODERADOR";
    public static final String ADMIN = "ADMIN";

    @Id
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String nombre;
}
