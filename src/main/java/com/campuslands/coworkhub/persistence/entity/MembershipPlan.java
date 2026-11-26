package com.campuslands.coworkhub.persistence.entity;

import jakarta.persistence.*;

@Entity //declara que la clase es una tabla
@Table(name = "membership_plans") //nombre de la tabla
public class MembershipPlan {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    @Column(nullable = false)
    private int includedHoursPerMonth;
    @Column(nullable = false)
    private int overageDiscount;
    @Column(nullable = false)
    private int maxActiveBookings;

    public MembershipPlan() {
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

    public int getIncludedHoursPerMonth() {
        return includedHoursPerMonth;
    }

    public void setIncludedHoursPerMonth(int includedHoursPerMonth) {
        this.includedHoursPerMonth = includedHoursPerMonth;
    }

    public int getOverageDiscount() {
        return overageDiscount;
    }

    public void setOverageDiscount(int overageDiscount) {
        this.overageDiscount = overageDiscount;
    }

    public int getMaxActiveBookings() {
        return maxActiveBookings;
    }

    public void setMaxActiveBookings(int maxActiveBookings) {
        this.maxActiveBookings = maxActiveBookings;
    }
}