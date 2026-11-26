package com.campuslands.coworkhub.persistence.entity;

import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity //declara que la clase es una tabla
@Table(name = "bookings") //nombre de la tabla
public class Booking {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private int attendees;

    @Enumerated(EnumType.STRING) //guarda el texto del enum, no el numero
    @Column(nullable = false)
    private BookingStatus status;

    //los costos se calculan al crear o modificar la reserva. empiezan en cero
    @Column(nullable = false, precision = 10, scale = 2) //dinero: 10 digitos, 2 decimales
    private BigDecimal roomCost = BigDecimal.ZERO;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal servicesCost = BigDecimal.ZERO;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cancellationFee = BigDecimal.ZERO;

    //cuando se cancelo. sirve para saber si las horas se devuelven o no
    private LocalDateTime cancelledAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //muchas reservas en una sala
    @JoinColumn(name = "room_id", nullable = false) //columna que une la reserva con su sala
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //muchas reservas de un miembro
    @JoinColumn(name = "member_id", nullable = false) //columna que une la reserva con su miembro
    private Member member;

    //una reserva tiene muchos items. mappedBy: la llave foranea esta en BookingItem, aqui solo es el lado inverso
    //cascade ALL: al guardar o borrar la reserva se guardan o borran sus items
    //orphanRemoval: si quito un item de la lista se borra de la base
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingItem> items = new ArrayList<>();

    public Booking() {
    }

    //agrega el item y ademas le dice al item a que reserva pertenece, para que los dos lados queden iguales
    public void addItem(BookingItem item) {
        items.add(item);
        item.setBooking(this);
    }

    public void removeItem(BookingItem item) {
        items.remove(item);
        item.setBooking(null);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getAttendees() {
        return attendees;
    }

    public void setAttendees(int attendees) {
        this.attendees = attendees;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BigDecimal getRoomCost() {
        return roomCost;
    }

    public void setRoomCost(BigDecimal roomCost) {
        this.roomCost = roomCost;
    }

    public BigDecimal getServicesCost() {
        return servicesCost;
    }

    public void setServicesCost(BigDecimal servicesCost) {
        this.servicesCost = servicesCost;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public BigDecimal getCancellationFee() {
        return cancellationFee;
    }

    public void setCancellationFee(BigDecimal cancellationFee) {
        this.cancellationFee = cancellationFee;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public List<BookingItem> getItems() {
        return items;
    }
}
