package com.campuslands.coworkhub.persistence.entity;


import com.campuslands.coworkhub.persistence.enums.RoomType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity //declara que la clase es una tabla
//nombre de la tabla. y el nombre de la sala no se repite dentro de la misma sede
@Table(name = "rooms",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "location_id"}))
public class Room {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    @Enumerated(EnumType.STRING) //guarda el texto del enum, no el numero
    @Column(nullable = false)
    private RoomType type;
    @Column(nullable = false)
    private int capacity;
    @Column(nullable = false, precision = 10, scale = 2) //dinero: 10 digitos, 2 decimales
    private BigDecimal hourlyRate;
    @Column(nullable = false)
    private boolean active;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //muchas salas pertenecen a una sede, LAZY no la carga hasta usarla
    @JoinColumn(name = "location_id", nullable = false) //columna que une la sala con su sede
    private Location location;

    //tabla intermedia room_equipment. room_id apunta a la sala y equipment_id al equipo
    @ManyToMany //muchas salas con muchos equipos
    @JoinTable(name = "room_equipment",
            joinColumns = @JoinColumn(name = "room_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_id"))
    private Set<Equipment> equipment = new HashSet<>(); //se usa set porque un equipo no se repite en la misma sala

    public Room() {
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

    public RoomType getType() {
        return type;
    }

    public void setType(RoomType type) {
        this.type = type;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public Set<Equipment> getEquipment() {
        return equipment;
    }

    public void setEquipment(Set<Equipment> equipment) {
        this.equipment = equipment;
    }
}
