package com.luxeretail.inventory.config;

import com.luxeretail.inventory.model.InventoryItem;
import com.luxeretail.inventory.repository.InventoryRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Seeds sample LuxeRetail flash-sale products on startup if the table is empty.
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedInventory(InventoryRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new InventoryItem("LUX-WATCH-01", "Luxe Chrono Gold Edition", new BigDecimal("499.00"), 50),
                        new InventoryItem("LUX-BAG-02", "Milano Leather Flash Tote", new BigDecimal("299.00"), 35),
                        new InventoryItem("LUX-PERFUME-03", "Velvet Oud Reserve 100ml", new BigDecimal("149.00"), 100)
                ));
            }
        };
    }
}
