package org.devdaniel.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatisticsDTO {
    private Long totalPaidTransactions;
    private Long totalPendingTransactions;
    private Long totalRevenue; // em centavos
    private Long totalCreditsInSystem;
    private Long totalClones;
}
