package com.campuslands.coworkhub.persistence.repository;

import com.campuslands.coworkhub.persistence.entity.Booking;
import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    //dos horarios se cruzan si cada uno empieza antes de que termine el otro
    @Query("""
            select count(b) > 0 from Booking b
            where b.room.id = :roomId and b.status in :statuses
              and b.startTime < :end and b.endTime > :start
            """)
    boolean existsOverlap(@Param("roomId") Long roomId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end,
                          @Param("statuses") Collection<BookingStatus> statuses);

    long countByMemberIdAndStatusInAndStartTimeAfter(Long memberId, Collection<BookingStatus> statuses,
                                                     LocalDateTime now);

    //reservas de un miembro que empiezan entre dos fechas
    @Query("""
            select b from Booking b
            where b.member.id = :memberId and b.startTime >= :from and b.startTime < :to
            """)
    List<Booking> findByMemberAndPeriod(@Param("memberId") Long memberId,
                                        @Param("from") LocalDateTime from,
                                        @Param("to") LocalDateTime to);

    boolean existsByRoomId(Long roomId);

    boolean existsByMemberId(Long memberId);

    boolean existsByIdAndMemberUserAccountUsername(Long id, String username);

    //estas consultas traen todo lo que se muestra en la respuesta, sin N+1
    @EntityGraph(attributePaths = {"room", "member", "items", "items.service"})
    Optional<Booking> findDetailById(Long id);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.service"})
    List<Booking> findByMemberIdOrderByStartTime(Long memberId);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.service"})
    List<Booking> findByStatusOrderByStartTime(BookingStatus status);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.service"})
    @Query("""
            select b from Booking b
            where b.room.id = :roomId and b.startTime >= :from and b.startTime < :to
            order by b.startTime
            """)
    List<Booking> findByRoomAndPeriod(@Param("roomId") Long roomId,
                                      @Param("from") LocalDateTime from,
                                      @Param("to") LocalDateTime to);
}
