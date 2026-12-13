package com.luxeretail.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

/**
 * Publishes flash-sale order events to Amazon SQS for queue-based decoupling.
 * Falls back to local simulation logging when AWS_SQS_QUEUE_URL is not configured.
 */
@Service
public class SqsOrderPublisher {

    private static final Logger log = LoggerFactory.getLogger(SqsOrderPublisher.class);

    private final String queueUrl;
    private final String awsRegion;
    private final ObjectMapper objectMapper;

    public SqsOrderPublisher(
            @Value("${aws.sqs.queue-url:}") String queueUrl,
            @Value("${aws.region:us-east-1}") String awsRegion,
            ObjectMapper objectMapper) {
        this.queueUrl = queueUrl;
        this.awsRegion = awsRegion;
        this.objectMapper = objectMapper;
    }

    public String publishOrderEvent(String productId, int quantity, String customerEmail) {
        String payload = serializeEvent(productId, quantity, customerEmail);
        if (queueUrl == null || queueUrl.isBlank()) {
            String localId = "local-sqs-" + UUID.randomUUID();
            log.info("SQS queue URL not set; simulated enqueue id={} payload={}", localId, payload);
            return localId;
        }

        try (SqsClient sqsClient = SqsClient.builder().region(Region.of(awsRegion)).build()) {
            SendMessageResponse response = sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(payload)
                    .build());
            log.info("Published order to AWS SQS messageId={}", response.messageId());
            return response.messageId();
        }
    }

    private String serializeEvent(String productId, int quantity, String customerEmail) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "eventType", "FLASH_SALE_ORDER_PLACED",
                    "productId", productId,
                    "quantity", quantity,
                    "customerEmail", customerEmail
            ));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize order event", ex);
        }
    }
}
