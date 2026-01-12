package org.devdaniel.clone.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @Column(nullable = false, unique = true)
    private String transactionId; // ID retornado pela BlackCat

    @Column(nullable = false)
    private Integer amount; // Valor em centavos

    @Column(nullable = false)
    private Integer credits; // Quantidade de créditos

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime paidAt;

    @Column(columnDefinition = "TEXT")
    private String qrCodeData; // Dados do QR Code PIX

    @Column(columnDefinition = "TEXT")
    private String qrCodeBase64; // QR Code em Base64

    @Column(columnDefinition = "TEXT")
    private String invoiceUrl; // URL da fatura

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = TransactionStatus.PENDING;
        }
    }
}
