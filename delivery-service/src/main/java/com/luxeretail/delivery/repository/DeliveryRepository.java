package com.luxeretail.delivery.repository;

import com.luxeretail.delivery.model.DeliveryShipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<DeliveryShipment, String> {
}
