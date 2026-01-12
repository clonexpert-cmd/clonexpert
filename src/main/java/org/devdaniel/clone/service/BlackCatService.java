package org.devdaniel.clone.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.devdaniel.clone.dto.BlackCatCreateSaleRequest;
import org.devdaniel.clone.dto.BlackCatCreateSaleResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlackCatService {

    @Value("${blackcat.api.url}")
    private String apiUrl;

    @Value("${blackcat.api.key}")
    private String apiKey;

    @Value("${blackcat.webhook.url}")
    private String webhookUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public BlackCatCreateSaleResponse createPixPayment(
            String customerName,
            String customerEmail,
            String customerPhone,
            String customerDocument,
            Integer amountInCents,
            Integer credits,
            String externalRef
    ) {
        try {
            BlackCatCreateSaleRequest request = BlackCatCreateSaleRequest.builder()
                    .amount(amountInCents)
                    .currency("BRL")
                    .paymentMethod("pix")
                    .items(java.util.List.of(
                            BlackCatCreateSaleRequest.Item.builder()
                                    .title("Créditos CloneXpert - " + credits + " créditos")
                                    .unitPrice(amountInCents)
                                    .quantity(1)
                                    .tangible(false)
                                    .build()
                    ))
                    .customer(BlackCatCreateSaleRequest.Customer.builder()
                            .name(customerName)
                            .email(customerEmail)
                            .phone(customerPhone)
                            .document(BlackCatCreateSaleRequest.Document.builder()
                                    .number(customerDocument)
                                    .type(customerDocument.length() == 11 ? "cpf" : "cnpj")
                                    .build())
                            .build())
                    .pix(BlackCatCreateSaleRequest.Pix.builder()
                            .expiresInDays(1)
                            .build())
                    .postbackUrl(webhookUrl)
                    .metadata("Compra de créditos - " + credits + " créditos")
                    .externalRef(externalRef)
                    .build();

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("X-API-Key", apiKey);

            HttpEntity<BlackCatCreateSaleRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<BlackCatCreateSaleResponse> response = restTemplate.exchange(
                    apiUrl + "/sales/create-sale",
                    HttpMethod.POST,
                    entity,
                    BlackCatCreateSaleResponse.class
            );

            BlackCatCreateSaleResponse responseBody = response.getBody();
            log.info("BlackCat API Response Status: {}", response.getStatusCode());
            log.info("BlackCat API Response Success: {}", responseBody != null ? responseBody.getSuccess() : "null");

            if (responseBody != null && responseBody.getData() != null) {
                log.info("Transaction ID: {}", responseBody.getData().getTransactionId());
                log.info("Payment Data available: {}", responseBody.getData().getPaymentData() != null);

                if (responseBody.getData().getPaymentData() != null) {
                    log.info("QR Code Base64 length: {}",
                        responseBody.getData().getPaymentData().getQrCodeBase64() != null ?
                        responseBody.getData().getPaymentData().getQrCodeBase64().length() : 0);
                    log.info("Copy Paste length: {}",
                        responseBody.getData().getPaymentData().getCopyPaste() != null ?
                        responseBody.getData().getPaymentData().getCopyPaste().length() : 0);
                }
            }

            return responseBody;

        } catch (Exception e) {
            log.error("Error creating BlackCat payment", e);
            return BlackCatCreateSaleResponse.builder()
                    .success(false)
                    .error("Erro ao criar pagamento: " + e.getMessage())
                    .build();
        }
    }

    public String getTransactionStatus(String transactionId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-API-Key", apiKey);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl + "/sales/" + transactionId + "/status",
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            log.info("Transaction status: {}", response.getBody());
            return response.getBody();

        } catch (Exception e) {
            log.error("Error getting transaction status", e);
            return null;
        }
    }
}
