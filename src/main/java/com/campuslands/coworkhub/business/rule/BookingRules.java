package com.campuslands.coworkhub.business.rule;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.persistence.entity.Member;
import com.campuslands.coworkhub.persistence.entity.Room;
import com.campuslands.coworkhub.persistence.enums.MemberStatus;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

//reglas que debe cumplir una reserva nueva
@Component //Spring crea un solo objeto de esta clase y lo inyecta donde se pida
public class BookingRules {

    private final Clock clock;

    //inyeccion por constructor
    public BookingRules(Clock clock) {
        this.clock = clock;
    }

    public void validate(Room room, Member member, LocalDateTime start, LocalDateTime end, int attendees) {
        validateDuration(start, end);
        validateSchedule(room, start, end);
        validateRoom(room, attendees);
        validateMember(member);
    }

    //RN-02: entre 30 minutos y 8 horas, en bloques de 30 y el mismo dia
    private void validateDuration(LocalDateTime start, LocalDateTime end) {
        Duration duration = Duration.between(start, end);
        long minutes = duration.toMinutes();
        boolean exactBlocks = duration.equals(Duration.ofMinutes(minutes)) && minutes % 30 == 0;
        if (minutes < 30 || minutes > 480 || !exactBlocks) {
            throw new BusinessRuleException("RN-02",
                    "La reserva debe durar entre 30 minutos y 8 horas, en multiplos de 30 minutos");
        }
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new BusinessRuleException("RN-02", "La reserva debe empezar y terminar el mismo dia");
        }
    }

    //RN-03: dentro del horario de la sede y con 1 hora de anticipacion
    private void validateSchedule(Room room, LocalDateTime start, LocalDateTime end) {
        if (start.isBefore(LocalDateTime.now(clock).plusHours(1))) {
            throw new BusinessRuleException("RN-03", "La reserva debe hacerse con al menos 1 hora de anticipacion");
        }
        if (start.toLocalTime().isBefore(room.getLocation().getOpeningTime())
                || end.toLocalTime().isAfter(room.getLocation().getClosingTime())) {
            throw new BusinessRuleException("RN-03", "La reserva esta fuera del horario de la sede");
        }
    }

    //RN-04
    private void validateRoom(Room room, int attendees) {
        if (!room.isActive()) {
            throw new BusinessRuleException("RN-04", "La sala no esta activa");
        }
        if (attendees > room.getCapacity()) {
            throw new BusinessRuleException("RN-04", "Los asistentes superan la capacidad de la sala");
        }
    }

    //RN-05
    private void validateMember(Member member) {
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleException("RN-05", "El miembro esta suspendido y no puede reservar");
        }
    }
}
