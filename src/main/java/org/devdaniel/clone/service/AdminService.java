package org.devdaniel.clone.service;

import lombok.RequiredArgsConstructor;
import org.devdaniel.clone.dto.AdminStatisticsDTO;
import org.devdaniel.clone.entity.CloneHistory;
import org.devdaniel.clone.entity.Transaction;
import org.devdaniel.clone.repository.CloneHistoryRepository;
import org.devdaniel.clone.repository.ProfileRepository;
import org.devdaniel.clone.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final TransactionRepository transactionRepository;
    private final ProfileRepository profileRepository;
    private final CloneHistoryRepository cloneHistoryRepository;

    public AdminStatisticsDTO getStatistics() {
        Long totalPaid = transactionRepository.countPaidTransactions();
        Long totalPending = transactionRepository.countPendingTransactions();
        Long totalRevenue = transactionRepository.sumTotalPaidAmount();
        Long totalCredits = profileRepository.sumTotalCredits();
        Long totalClones = cloneHistoryRepository.countTotal();

        return AdminStatisticsDTO.builder()
                .totalPaidTransactions(totalPaid != null ? totalPaid : 0L)
                .totalPendingTransactions(totalPending != null ? totalPending : 0L)
                .totalRevenue(totalRevenue != null ? totalRevenue : 0L)
                .totalCreditsInSystem(totalCredits != null ? totalCredits : 0L)
                .totalClones(totalClones != null ? totalClones : 0L)
                .build();
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<CloneHistory> getAllCloneHistory() {
        return cloneHistoryRepository.findAllByOrderByCreatedAtDesc();
    }
}
