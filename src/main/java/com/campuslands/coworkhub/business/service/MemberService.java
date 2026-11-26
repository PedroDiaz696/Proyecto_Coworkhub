package com.campuslands.coworkhub.business.service;

import com.campuslands.coworkhub.persistence.enums.MemberStatus;
import com.campuslands.coworkhub.presentation.dto.request.MemberCreateRequest;
import com.campuslands.coworkhub.presentation.dto.request.MemberUpdateRequest;
import com.campuslands.coworkhub.presentation.dto.response.ConsumptionResponse;
import com.campuslands.coworkhub.presentation.dto.response.MemberResponse;

import java.time.YearMonth;
import java.util.List;

public interface MemberService {
    List<MemberResponse> search(String name, MemberStatus status);

    MemberResponse findById(Long id);

    MemberResponse register(MemberCreateRequest request);

    MemberResponse update(Long id, MemberUpdateRequest request);

    MemberResponse changeStatus(Long id, MemberStatus status);

    void delete(Long id);

    ConsumptionResponse consumption(Long id, YearMonth month);
}
