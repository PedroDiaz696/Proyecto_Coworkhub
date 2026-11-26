package com.campuslands.coworkhub.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalTime;

@Entity //declara que la clase es una tabla
@Table(name = "locations") //nombre de la tabla
public class Location {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, length = 100)
    private String city;
    @Column(nullable = false, length = 200)
    private String address;
    @Column(nullable = false) //LocalTime guarda solo la hora, sin fecha
    private LocalTime openingTime;
    @Column(nullable = false)
    private LocalTime closingTime;

    public Location() {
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

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }
}
