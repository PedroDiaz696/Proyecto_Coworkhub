package com.campuslands.coworkhub.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

//une una reserva con un servicio y guarda la cantidad y el precio
@Entity //declara que la clase es una tabla
@Table(name = "booking_items") //nombre de la tabla
public class BookingItem {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 10, scale = 2) //precio del servicio cuando se agrego. si luego cambia el precio, la reserva no cambia
    private BigDecimal appliedUnitPrice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //muchos items en una reserva
    @JoinColumn(name = "booking_id", nullable = false) //columna que une el item con su reserva
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //muchos items del mismo servicio
    @JoinColumn(name = "service_id", nullable = false) //columna que une el item con su servicio
    private AdditionalService service;

    public BookingItem() {
    }

    public Long getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getAppliedUnitPrice() {
        return appliedUnitPrice;
    }

    public void setAppliedUnitPrice(BigDecimal appliedUnitPrice) {
        this.appliedUnitPrice = appliedUnitPrice;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public AdditionalService getService() {
        return service;
    }

    public void setService(AdditionalService service) {
        this.service = service;
    }
}
