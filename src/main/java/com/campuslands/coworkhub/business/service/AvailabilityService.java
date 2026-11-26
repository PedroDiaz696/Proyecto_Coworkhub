package com.campuslands.coworkhub.business.service;

import com.campuslands.coworkhub.presentation.dto.response.RoomResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

public interface AvailabilityService {
    List<RoomResponse> findAvailableRooms(Long locationId, LocalDate date, LocalTime start, LocalTime end,
                                          Integer minCapacity, Set<Long> equipmentIds);
}
