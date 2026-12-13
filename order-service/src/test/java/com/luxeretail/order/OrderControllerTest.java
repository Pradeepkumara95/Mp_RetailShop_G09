package com.luxeretail.order;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.luxeretail.order.dto.InventoryResponse;
import com.luxeretail.order.service.InventoryClient;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryClient inventoryClient;

    @Test
    void shouldCreateOrderAndReturnDiscoveryStatus() throws Exception {
        when(inventoryClient.reserveStock(anyString(), anyInt()))
                .thenReturn(new InventoryResponse("LUX-WATCH-01", "Luxe Chrono", new BigDecimal("499.00"), 49));

        String body = """
                {
                  "productId": "LUX-WATCH-01",
                  "quantity": 2,
                  "customerEmail": "buyer@luxeretail.com"
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(998.00))
                .andExpect(jsonPath("$.status").value("QUEUED_FOR_FULFILLMENT"));

        mockMvc.perform(get("/api/orders/discovery-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registeredServices").isArray());
    }
}
