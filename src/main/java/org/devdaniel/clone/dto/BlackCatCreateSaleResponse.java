package org.devdaniel.clone.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BlackCatCreateSaleResponse {

    private Boolean success;
    private SaleData data;
    private String message;
    private String error;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SaleData {
        private String transactionId;
        private String status;
        private String paymentMethod;
        private Integer amount;
        private Integer netAmount;
        private Integer fees;
        private String invoiceUrl;
        private String createdAt;
        private PaymentData paymentData;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PaymentData {
        private String qrCode;
        private String qrCodeBase64;
        private String copyPaste;
        private String expiresAt;
    }
}
