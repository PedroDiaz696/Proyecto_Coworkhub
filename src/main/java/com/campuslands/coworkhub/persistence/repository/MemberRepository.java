package com.campuslands.coworkhub.persistence.repository;

import com.campuslands.coworkhub.persistence.entity.Member;
import com.campuslands.coworkhub.persistence.enums.MemberStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPlanId(Long planId);

    Optional<Member> findByUserAccountUsername(String username);

    boolean existsByIdAndUserAccountUsername(Long id, String username);

    //si un filtro llega en null, no se aplica
    @EntityGraph(attributePaths = {"plan", "userAccount"})
    @Query("""
            select m from Member m
            where (:name is null or lower(m.fullName) like lower(concat('%', :name, '%')))
              and (:status is null or m.status = :status)
            order by m.id
            """)
    List<Member> search(@Param("name") String name, @Param("status") MemberStatus status);

    //bloquea al miembro para que no supere su limite con dos reservas al mismo tiempo
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Member m where m.id = :id")
    Optional<Member> findByIdForUpdate(@Param("id") Long id);
}
