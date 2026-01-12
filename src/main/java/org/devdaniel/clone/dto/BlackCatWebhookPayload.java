package org.devdaniel.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlackCatWebhookPayload {

    private String event; // "transaction.paid", "transaction.failed", etc
    private String timestamp;
    private String transactionId;
    private String externalReference;
    private String status;
    private Integer amount;
    private Integer netAmount;
    private Integer fees;
    private String paymentMethod;
    private String acquirer;
    private String acquirerTransactionId;
    private String paidAt;
    private String endToEndId;
    private String reason;
    private Customer customer;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Customer {
        private String name;
        private String email;
    }
}
