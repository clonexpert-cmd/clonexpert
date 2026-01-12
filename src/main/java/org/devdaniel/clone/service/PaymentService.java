package org.devdaniel.clone.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.devdaniel.clone.dto.BlackCatCreateSaleResponse;
import org.devdaniel.clone.entity.Profile;
import org.devdaniel.clone.entity.Transaction;
import org.devdaniel.clone.entity.TransactionStatus;
import org.devdaniel.clone.repository.ProfileRepository;
import org.devdaniel.clone.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final TransactionRepository transactionRepository;
    private final ProfileRepository profileRepository;
    private final BlackCatService blackCatService;
    private final QRCodeService qrCodeService;

    @Transactional
    public Transaction createPayment(Profile profile, Integer credits) {
        // 1 crédito = 1 real = 100 centavos
        Integer amountInCents = credits * 100;

        String externalRef = "CREDIT-" + UUID.randomUUID().toString();

        BlackCatCreateSaleResponse response = blackCatService.createPixPayment(
                profile.getName(),
                profile.getName() + "@clonexpert.com", // Email fictício, ajustar conforme necessário
                "00000000000", // Telefone fictício, ajustar conforme necessário
                "00000000000", // CPF fictício, ajustar conforme necessário
                amountInCents,
                credits,
                externalRef
        );

        if (!response.getSuccess() || response.getData() == null) {
            throw new RuntimeException("Erro ao criar pagamento: " + response.getError());
        }

        log.info("Payment response received - TransactionId: {}", response.getData().getTransactionId());

        // Obter o payload PIX (copyPaste/qrCodeBase64 são iguais neste caso)
        String pixPayload = response.getData().getPaymentData() != null ?
            response.getData().getPaymentData().getCopyPaste() : null;

        log.info("PIX Payload length: {}", pixPayload != null ? pixPayload.length() : 0);

        // Gerar QR Code real a partir do payload PIX
        String qrCodeImageBase64 = null;
        if (pixPayload != null && !pixPayload.isEmpty()) {
            qrCodeImageBase64 = qrCodeService.generateQRCodeBase64(pixPayload, 300, 300);
            log.info("QR Code image generated successfully: {}", qrCodeImageBase64 != null);
        }

        Transaction transaction = Transaction.builder()
                .profile(profile)
                .transactionId(response.getData().getTransactionId())
                .amount(amountInCents)
                .credits(credits)
                .status(TransactionStatus.PENDING)
                .qrCodeData(pixPayload)
                .qrCodeBase64(qrCodeImageBase64)
                .invoiceUrl(response.getData().getInvoiceUrl())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction saved with ID: {}", savedTransaction.getId());

        return savedTransaction;
    }

    @Transactional
    public void processPaymentWebhook(String transactionId, String status, LocalDateTime paidAt) {
        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionId));

        if (transaction.getStatus() == TransactionStatus.PAID) {
            log.info("Transaction already paid: {}", transactionId);
            return;
        }

        if ("PAID".equalsIgnoreCase(status)) {
            transaction.setStatus(TransactionStatus.PAID);
            transaction.setPaidAt(paidAt != null ? paidAt : LocalDateTime.now());

            // Adicionar créditos ao perfil
            Profile profile = transaction.getProfile();
            profile.setCredit(profile.getCredit() + transaction.getCredits());
            profileRepository.save(profile);

            transactionRepository.save(transaction);
            log.info("Payment processed successfully for transaction: {}", transactionId);

        } else if ("CANCELLED".equalsIgnoreCase(status) || "FAILED".equalsIgnoreCase(status)) {
            transaction.setStatus(TransactionStatus.CANCELLED);
            transactionRepository.save(transaction);
            log.info("Transaction cancelled: {}", transactionId);

        } else if ("REFUNDED".equalsIgnoreCase(status)) {
            transaction.setStatus(TransactionStatus.REFUNDED);
            
            // Remover créditos do perfil se já foram adicionados
            if (transaction.getStatus() == TransactionStatus.PAID) {
                Profile profile = transaction.getProfile();
                profile.setCredit(Math.max(0, profile.getCredit() - transaction.getCredits()));
                profileRepository.save(profile);
            }
            
            transactionRepository.save(transaction);
            log.info("Transaction refunded: {}", transactionId);
        }
    }

    public List<Transaction> getUserTransactions(UUID profileId) {
        return transactionRepository.findByProfileIdOrderByCreatedAtDesc(profileId);
    }

    public Transaction getTransactionById(UUID transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    public Transaction getTransactionByBlackCatId(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }
}
