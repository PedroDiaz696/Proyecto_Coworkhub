package com.campuslands.coworkhub.persistence.repository;

import com.campuslands.coworkhub.persistence.entity.Room;
import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    //EntityGraph trae la sede y el equipo en la misma consulta, asi se evita el problema N+1
    @Override
    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findAll();

    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findByLocationId(Long locationId);

    boolean existsByLocationId(Long locationId);

    boolean existsByEquipmentId(Long equipmentId);

    boolean existsByLocationIdAndNameIgnoreCase(Long locationId, String name);

    boolean existsByLocationIdAndNameIgnoreCaseAndIdNot(Long locationId, String name, Long id);

    //bloquea la fila de la sala hasta terminar la transaccion, asi dos reservas simultaneas hacen fila
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);

    //salas activas de una sede sin reservas que se crucen con el horario pedido
    @EntityGraph(attributePaths = {"location", "equipment"})
    @Query("""
            select r from Room r
            where r.location.id = :locationId and r.active = true and r.capacity >= :minCapacity
              and not exists (select b.id from Booking b
                              where b.room = r and b.status in :statuses
                                and b.startTime < :end and b.endTime > :start)
            order by r.id
            """)
    List<Room> findAvailable(@Param("locationId") Long locationId,
                             @Param("minCapacity") int minCapacity,
                             @Param("start") LocalDateTime start,
                             @Param("end") LocalDateTime end,
                             @Param("statuses") Collection<BookingStatus> statuses);
}
