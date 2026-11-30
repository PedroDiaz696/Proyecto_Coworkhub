package com.campuslands.coworkhub.business.mapper;

import com.campuslands.coworkhub.persistence.entity.AdditionalService;
import com.campuslands.coworkhub.persistence.entity.Booking;
import com.campuslands.coworkhub.persistence.entity.Equipment;
import com.campuslands.coworkhub.persistence.entity.Location;
import com.campuslands.coworkhub.persistence.entity.Member;
import com.campuslands.coworkhub.persistence.entity.MembershipPlan;
import com.campuslands.coworkhub.persistence.entity.Payment;
import com.campuslands.coworkhub.persistence.entity.Room;
import com.campuslands.coworkhub.presentation.dto.response.BookingItemResponse;
import com.campuslands.coworkhub.presentation.dto.response.BookingResponse;
import com.campuslands.coworkhub.presentation.dto.response.EquipmentResponse;
import com.campuslands.coworkhub.presentation.dto.response.LocationResponse;
import com.campuslands.coworkhub.presentation.dto.response.MemberResponse;
import com.campuslands.coworkhub.presentation.dto.response.PaymentResponse;
import com.campuslands.coworkhub.presentation.dto.response.PlanResponse;
import com.campuslands.coworkhub.presentation.dto.response.RoomResponse;
import com.campuslands.coworkhub.presentation.dto.response.ServiceResponse;

import java.math.BigDecimal;
import java.util.Comparator;

//convierte entidades en DTO de respuesta, asi las entidades nunca salen por la API
public final class Mappers {

    private Mappers() {
    }

    public static LocationResponse toResponse(Location l) {
        return new LocationResponse(l.getId(), l.getName(), l.getCity(), l.getAddress(),
                l.getOpeningTime(), l.getClosingTime());
    }

    public static EquipmentResponse toResponse(Equipment e) {
        return new EquipmentResponse(e.getId(), e.getName());
    }

    public static ServiceResponse toResponse(AdditionalService s) {
        return new ServiceResponse(s.getId(), s.getName(), s.getUnitPrice());
    }

    public static PlanResponse toResponse(MembershipPlan p) {
        return new PlanResponse(p.getId(), p.getName(), p.getIncludedHoursPerMonth(),
                p.getOverageDiscount(), p.getMaxActiveBookings());
    }

    public static RoomResponse toResponse(Room r) {
        //stream recorre la coleccion, la ordena y la convierte
        var equipment = r.getEquipment().stream()
                .sorted(Comparator.comparing(Equipment::getId))
                .map(Mappers::toResponse)
                .toList();
        return new RoomResponse(r.getId(), r.getName(), r.getType(), r.getCapacity(), r.getHourlyRate(),
                r.isActive(), r.getLocation().getId(), r.getLocation().getName(), equipment);
    }

    public static MemberResponse toResponse(Member m) {
        String username = m.getUserAccount() == null ? null : m.getUserAccount().getUsername();
        return new MemberResponse(m.getId(), m.getDocumentNumber(), m.getFullName(), m.getEmail(), m.getStatus(),
                m.getPlan().getId(), m.getPlan().getName(), username);
    }

    public static PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getBooking().getId(), p.getMethod(), p.getAmount(),
                p.getCreatedAt());
    }

    public static BookingResponse toResponse(Booking b) {
        var items = b.getItems().stream()
                .map(i -> new BookingItemResponse(i.getService().getId(), i.getService().getName(), i.getQuantity(),
                        i.getAppliedUnitPrice(),
                        i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        return new BookingResponse(b.getId(), b.getRoom().getId(), b.getRoom().getName(),
                b.getMember().getId(), b.getMember().getFullName(), b.getStartTime(), b.getEndTime(),
                b.getAttendees(), b.getStatus(), b.getRoomCost(), b.getServicesCost(), b.getTotalCost(),
                b.getCancellationFee(), items);
    }
}
