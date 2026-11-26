package com.campuslands.coworkhub.persistence.repository;

import com.campuslands.coworkhub.persistence.entity.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
    boolean existsByServiceId(Long serviceId);
}
