package com.campuslands.coworkhub.business.service;

import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import com.campuslands.coworkhub.presentation.dto.request.BookingItemRequest;
import com.campuslands.coworkhub.presentation.dto.request.BookingRequest;
import com.campuslands.coworkhub.presentation.dto.response.BookingResponse;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    BookingResponse create(BookingRequest request);

    BookingResponse findById(Long id);

    List<BookingResponse> search(Long memberId, Long roomId, LocalDate date, BookingStatus status);

    BookingResponse addService(Long bookingId, BookingItemRequest request);

    BookingResponse removeService(Long bookingId, Long serviceId);

    BookingResponse confirm(Long id);

    BookingResponse cancel(Long id);

    BookingResponse complete(Long id);
}
