package org.devdaniel.clone.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.devdaniel.clone.entity.Profile;
import org.devdaniel.clone.entity.Transaction;
import org.devdaniel.clone.security.CustomUserDetails;
import org.devdaniel.clone.service.PaymentService;
import org.devdaniel.clone.service.ProfileService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;
    private final ProfileService profileService;

    @GetMapping("/depositar")
    public String depositPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Profile profile = profileService.findByName(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        model.addAttribute("usuario", profile);
        return "depositar";
    }

    @PostMapping("/depositar")
    public String createDeposit(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam Integer credits,
            Model model
    ) {
        try {
            // Validar depósito mínimo de 15 reais (15 créditos)
            if (credits < 15) {
                model.addAttribute("error", "Depósito mínimo de 15 créditos (R$ 15,00)");
                return "redirect:/depositar?error=minimum";
            }

            Profile profile = profileService.findByName(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Profile not found"));

            Transaction transaction = paymentService.createPayment(profile, credits);

            return "redirect:/pagamento/" + transaction.getId();

        } catch (Exception e) {
            log.error("Error creating deposit", e);
            model.addAttribute("error", e.getMessage());
            return "redirect:/depositar?error=true";
        }
    }

    @GetMapping("/pagamento/{transactionId}")
    public String paymentPage(
            @PathVariable UUID transactionId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        try {
            Transaction transaction = paymentService.getTransactionById(transactionId);
            
            // Verificar se a transação pertence ao usuário logado
            Profile profile = profileService.findByName(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Profile not found"));
            
            if (!transaction.getProfile().getId().equals(profile.getId())) {
                return "redirect:/panel";
            }

            model.addAttribute("transaction", transaction);
            model.addAttribute("usuario", profile);
            return "pagamento";

        } catch (Exception e) {
            log.error("Error loading payment page", e);
            return "redirect:/panel";
        }
    }

    @GetMapping("/transacoes")
    public String transactionsPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Profile profile = profileService.findByName(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        List<Transaction> transactions = paymentService.getUserTransactions(profile.getId());

        model.addAttribute("usuario", profile);
        model.addAttribute("transactions", transactions);
        return "transacoes";
    }

    @GetMapping("/api/transaction/{transactionId}/status")
    @ResponseBody
    public String getTransactionStatus(@PathVariable UUID transactionId) {
        try {
            Transaction transaction = paymentService.getTransactionById(transactionId);
            return transaction.getStatus().name();
        } catch (Exception e) {
            return "ERROR";
        }
    }
}
