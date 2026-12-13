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
                        new InventoryItem("RICE-KEERI-01", "Keeri Samba Rice (5kg)", new BigDecimal("1300.00"), 50),
                        new InventoryItem("RICE-NADU-02", "White Nadu Rice (5kg)", new BigDecimal("1150.00"), 35),
                        new InventoryItem("RICE-KEKULU-03", "Red Kekulu Rice (5kg)", new BigDecimal("1050.00"), 100)
                ));
            }
        };
    }
}
