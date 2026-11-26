package com.campuslands.coworkhub.business.service;

import com.campuslands.coworkhub.presentation.dto.request.RoomRequest;
import com.campuslands.coworkhub.presentation.dto.response.RoomResponse;

import java.util.List;

public interface RoomService extends CrudService<RoomRequest, RoomResponse> {
    List<RoomResponse> findByLocation(Long locationId);
}
