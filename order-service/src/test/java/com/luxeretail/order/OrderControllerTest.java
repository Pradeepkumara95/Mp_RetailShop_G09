package com.luxeretail.order;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.luxeretail.order.dto.DeliveryResponse;
import com.luxeretail.order.dto.InventoryResponse;
import com.luxeretail.order.dto.NotificationResponse;
import com.luxeretail.order.dto.PaymentResponse;
import com.luxeretail.order.service.OrderDownstreamClient;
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
    private OrderDownstreamClient downstreamClient;

    @Test
    void shouldOrchestrateAllMicroservicesAndReturnDiscoveryStatus() throws Exception {
        when(downstreamClient.reserveStock(anyString(), anyInt()))
                .thenReturn(new InventoryResponse("RICE-KEERI-01", "Keeri Samba Rice (5kg)", new BigDecimal("1300.00"), 48));
        when(downstreamClient.chargePayment(anyString(), any(BigDecimal.class)))
                .thenReturn(new PaymentResponse("PAY-12345678", "AUTHORIZED"));
        when(downstreamClient.scheduleDelivery(anyString(), anyInt(), anyString()))
                .thenReturn(new DeliveryResponse("TRK-87654321", "DISPATCH_SCHEDULED"));
        when(downstreamClient.sendNotification(anyString(), anyString()))
                .thenReturn(new NotificationResponse("NTF-11223344", "EMAIL"));

        String body = """
                {
                  "productId": "RICE-KEERI-01",
                  "quantity": 2,
                  "customerEmail": "buyer@luxeretail.com"
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(2600.00))
                .andExpect(jsonPath("$.status").value("CONFIRMED_AND_QUEUED"))
                .andExpect(jsonPath("$.paymentId").value("PAY-12345678"))
                .andExpect(jsonPath("$.trackingNumber").value("TRK-87654321"))
                .andExpect(jsonPath("$.notificationId").value("NTF-11223344"));

        mockMvc.perform(get("/api/orders/discovery-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registeredServices").isArray())
                .andExpect(jsonPath("$.microserviceInstances.payment-service").isArray());
    }
}
