package org.devdaniel.clone.scheduled;

import org.devdaniel.clone.repository.ClickEventRepository;
import org.devdaniel.clone.repository.PageTimeEventRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.logging.Logger;

@Component
public class CleanupOldRecords {

    private static final Logger logger = Logger.getLogger(CleanupOldRecords.class.getName());
    private static final int DAYS_TO_KEEP = 2;

    private final ClickEventRepository clickEventRepository;
    private final PageTimeEventRepository pageTimeEventRepository;

    public CleanupOldRecords(ClickEventRepository clickEventRepository, 
                            PageTimeEventRepository pageTimeEventRepository) {
        this.clickEventRepository = clickEventRepository;
        this.pageTimeEventRepository = pageTimeEventRepository;
    }

    @Scheduled(cron = "0 0 0 */2 * ?")
    @Transactional
    public void cleanupOldRecords() {
        try {
            logger.info("Iniciando limpeza de registros antigos...");
            
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(DAYS_TO_KEEP);
            
            // Deletar registros de cliques antigos
            clickEventRepository.deleteClicksOlderThan(cutoffDate);
            logger.info("Registros de cliques antigos removidos com sucesso.");
            
            // Deletar registros de tempo na página antigos
            pageTimeEventRepository.deletePageTimesOlderThan(cutoffDate);
            logger.info("Registros de tempo na página antigos removidos com sucesso.");
            
            logger.info("Limpeza de registros antigos concluída com sucesso!");
            
        } catch (Exception e) {
            logger.severe("Erro durante a limpeza de registros antigos: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
