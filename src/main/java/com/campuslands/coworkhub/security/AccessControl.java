package com.campuslands.coworkhub.security;

import com.campuslands.coworkhub.persistence.repository.BookingRepository;
import com.campuslands.coworkhub.persistence.repository.MemberRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

//responde si algo pertenece al usuario que inicio sesion. se usa dentro de PreAuthorize
@Component("accessControl")
public class AccessControl {

    private final MemberRepository members;
    private final BookingRepository bookings;

    public AccessControl(MemberRepository members, BookingRepository bookings) {
        this.members = members;
        this.bookings = bookings;
    }

    public boolean isSelf(Long memberId, Authentication authentication) {
        return memberId != null && members.existsByIdAndUserAccountUsername(memberId, authentication.getName());
    }

    public boolean ownsBooking(Long bookingId, Authentication authentication) {
        return bookings.existsByIdAndMemberUserAccountUsername(bookingId, authentication.getName());
    }
}
