package com.campuslands.coworkhub.persistence.repository;

import com.campuslands.coworkhub.persistence.entity.Payment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByBookingId(Long bookingId);

    //el miembro se busca a traves de la reserva. EntityGraph trae la reserva en la misma consulta, sin N+1
    @EntityGraph(attributePaths = {"booking"})
    List<Payment> findByBookingMemberIdOrderByCreatedAt(Long memberId);

    long countByBookingMemberId(Long memberId);

    //coalesce devuelve 0 cuando no hay pagos, porque sum daria null
    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.booking.member.id = :memberId")
    BigDecimal totalPaidByMember(@Param("memberId") Long memberId);
}
