package org.devdaniel.clone.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.devdaniel.clone.dto.BlackCatWebhookPayload;
import org.devdaniel.clone.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

    private final PaymentService paymentService;

    @PostMapping("/blackcat")
    public ResponseEntity<String> handleBlackCatWebhook(@RequestBody BlackCatWebhookPayload payload) {
        try {
            log.info("Received BlackCat webhook: {}", payload);

            String event = payload.getEvent();
            
            if (event == null) {
                return ResponseEntity.badRequest().body("Event not found");
            }

            LocalDateTime paidAt = null;
            if (payload.getPaidAt() != null) {
                try {
                    paidAt = LocalDateTime.parse(payload.getPaidAt(), DateTimeFormatter.ISO_DATE_TIME);
                } catch (Exception e) {
                    log.warn("Error parsing paidAt date: {}", payload.getPaidAt());
                }
            }

            switch (event) {
                case "transaction.paid":
                    paymentService.processPaymentWebhook(payload.getTransactionId(), "PAID", paidAt);
                    break;
                    
                case "transaction.failed":
                case "transaction.cancelled":
                    paymentService.processPaymentWebhook(payload.getTransactionId(), "CANCELLED", null);
                    break;
                    
                default:
                    log.info("Unhandled webhook event: {}", event);
            }

            return ResponseEntity.ok("Webhook processed");

        } catch (Exception e) {
            log.error("Error processing webhook", e);
            return ResponseEntity.status(500).body("Error processing webhook");
        }
    }
}
