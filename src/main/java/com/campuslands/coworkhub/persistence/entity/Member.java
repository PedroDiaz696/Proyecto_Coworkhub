package com.campuslands.coworkhub.persistence.entity;

import com.campuslands.coworkhub.persistence.enums.MemberStatus;
import jakarta.persistence.*;

@Entity //declara que la clase es una tabla
@Table(name = "members") //nombre de la tabla
public class Member {
    @Id //llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //auto-increment
    private Long id;

    @Column(nullable = false, unique = true, length = 30) //el documento no se repite
    private String documentNumber;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150) //el email no se repite
    private String email;

    @Enumerated(EnumType.STRING) //guarda el texto del enum, no el numero
    @Column(nullable = false)
    private MemberStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //muchos miembros tienen un plan
    @JoinColumn(name = "plan_id", nullable = false) //columna que une al miembro con su plan
    private MembershipPlan plan;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL) //un miembro, una cuenta. cascade: al guardar el miembro se guarda su cuenta
    @JoinColumn(name = "user_account_id", unique = true) //unique evita que dos miembros usen la misma cuenta. sin nullable = false porque puede no tener cuenta
    private UserAccount userAccount;

    public Member() {
    }

    public Long getId() {
        return id;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public void setStatus(MemberStatus status) {
        this.status = status;
    }

    public MembershipPlan getPlan() {
        return plan;
    }

    public void setPlan(MembershipPlan plan) {
        this.plan = plan;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    public void setUserAccount(UserAccount userAccount) {
        this.userAccount = userAccount;
    }
}
