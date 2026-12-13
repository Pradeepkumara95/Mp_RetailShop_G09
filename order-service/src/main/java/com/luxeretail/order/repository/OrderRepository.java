package com.luxeretail.order.repository;

import com.luxeretail.order.model.FlashOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<FlashOrder, Long> {
}
