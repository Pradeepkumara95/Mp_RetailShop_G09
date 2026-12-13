package com.luxeretail.inventory;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListSeededProductsAndReserveStock() throws Exception {
        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").exists());

        mockMvc.perform(post("/api/inventory/RICE-KEERI-01/reserve").param("quantity", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableStock").value(48));
    }

    @Test
    void shouldReturnConflictWhenStockInsufficient() throws Exception {
        mockMvc.perform(post("/api/inventory/RICE-NADU-02/reserve").param("quantity", "9999"))
                .andExpect(status().isConflict());
    }
}
