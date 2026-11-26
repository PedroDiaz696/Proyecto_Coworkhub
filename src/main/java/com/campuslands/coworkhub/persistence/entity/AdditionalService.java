package com.campuslands.coworkhub.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity //declara que la clase es una tabla
@Table(name = "additional_services") //nombre de la tabla
public class AdditionalService {

    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice; //para digitos exactos, con double se guardaria una cantidad inexacta como por ejemplo 0.30000000000000004, lo cual para dinero no es exacto

    public AdditionalService() {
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
