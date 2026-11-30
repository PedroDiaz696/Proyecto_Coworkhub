package com.campuslands.coworkhub.persistence.entity;

import com.campuslands.coworkhub.persistence.enums.PaymentMethod;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//el pago de una reserva. el miembro no se repite aqui porque ya esta en la reserva
@Entity //declara que la clase es una tabla
@Table(name = "payments") //nombre de la tabla
public class Payment {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;

    @Enumerated(EnumType.STRING) //guarda el texto del enum, no el numero
    @Column(nullable = false)
    private PaymentMethod method;

    @Column(nullable = false, precision = 10, scale = 2) //dinero: 10 digitos, 2 decimales
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToOne(fetch = FetchType.LAZY, optional = false) //un pago por cada reserva
    @JoinColumn(name = "booking_id", nullable = false, unique = true) //unique: la base impide pagar dos veces
    private Booking booking;

    public Payment() {
    }

    public Long getId() {
        return id;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }
}
