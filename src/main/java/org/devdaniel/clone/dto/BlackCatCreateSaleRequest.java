package org.devdaniel.clone.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlackCatCreateSaleRequest {

    private Integer amount; // Valor em centavos

    @Builder.Default
    private String currency = "BRL";

    private String paymentMethod; // "pix"

    private List<Item> items;

    private Customer customer;

    private Pix pix;

    private String postbackUrl;

    private String metadata;

    private String externalRef;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private String title;
        private Integer unitPrice;
        private Integer quantity;
        @Builder.Default
        private Boolean tangible = false;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Customer {
        private String name;
        private String email;
        private String phone;
        private Document document;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Document {
        private String number;
        private String type; // "cpf" ou "cnpj"
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Pix {
        @Builder.Default
        private Integer expiresInDays = 1;
    }
}
