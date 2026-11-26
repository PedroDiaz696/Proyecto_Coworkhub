package com.campuslands.coworkhub.persistence.entity;

import jakarta.persistence.*;

@Entity //declara que la clase es una tabla
@Table(name = "equipment") //nombre de la tabla
public class Equipment {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    public Equipment() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

