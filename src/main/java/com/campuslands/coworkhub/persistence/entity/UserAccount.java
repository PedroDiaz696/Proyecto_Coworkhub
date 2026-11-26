package com.campuslands.coworkhub.persistence.entity;

import com.campuslands.coworkhub.persistence.enums.Role;
import jakarta.persistence.*;

@Entity //declara que la clase es una tabla
//no se llama User para no confundirse con el de Spring Security
@Table(name = "user_accounts") //nombre de la tabla
public class UserAccount {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;

    @Column(nullable = false, unique = true, length = 50) //el usuario no se repite
    private String username;

    @Column(nullable = false, length = 100) //guarda la clave encriptada con BCrypt, nunca en texto plano
    private String password;

    @Enumerated(EnumType.STRING) //guarda el texto del enum, no el numero
    @Column(nullable = false)
    private Role role;

    public UserAccount() {
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
