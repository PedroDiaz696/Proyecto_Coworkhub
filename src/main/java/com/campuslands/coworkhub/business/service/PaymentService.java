package com.campuslands.coworkhub.business.service;

import com.campuslands.coworkhub.presentation.dto.request.PaymentRequest;
import com.campuslands.coworkhub.presentation.dto.response.PaymentResponse;
import com.campuslands.coworkhub.presentation.dto.response.PaymentSummaryResponse;

import java.util.List;

public interface PaymentService {
    PaymentResponse pay(Long bookingId, PaymentRequest request);

    List<PaymentResponse> findByMember(Long memberId);

    PaymentSummaryResponse summary(Long memberId);
}
