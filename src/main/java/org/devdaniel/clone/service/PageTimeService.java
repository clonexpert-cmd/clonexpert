package org.devdaniel.clone.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.devdaniel.clone.dto.PageTimeDTO;
import org.devdaniel.clone.entity.PageTimeEvent;
import org.devdaniel.clone.repository.PageTimeEventRepository;
import org.devdaniel.clone.util.UserAgentParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PageTimeService {

    private final PageTimeEventRepository pageTimeEventRepository;

    @Transactional
    public void recordPageTime(PageTimeDTO dto) {
        try {
            // Ignore zero or negative times
            if (dto.getTimeSpent() == null || dto.getTimeSpent() <= 0) {
                return;
            }

            String userAgent = dto.getUserAgent();

            PageTimeEvent event = PageTimeEvent.builder()
                    .page(dto.getPage())
                    .timeSpent(dto.getTimeSpent())
                    .username(dto.getUsername())
                    .sessionId(dto.getSessionId())
                    .userAgent(userAgent)
                    .ipAddress(dto.getIpAddress())
                    .device(UserAgentParser.getDevice(userAgent))
                    .browser(UserAgentParser.getBrowser(userAgent))
                    .operatingSystem(UserAgentParser.getOperatingSystem(userAgent))
                    .build();

            pageTimeEventRepository.save(event);
            log.info("Page time recorded: {} seconds on {} by {} [{}]", dto.getTimeSpent(), dto.getPage(),
                    dto.getUsername() != null ? dto.getUsername() : "Anonymous", event.getDevice());
        } catch (Exception e) {
            log.error("Error recording page time: {}", e.getMessage(), e);
        }
    }

    public List<PageTimeEvent> getAllPageTimes() {
        return pageTimeEventRepository.findAllByOrderByRecordedAtDesc();
    }

    public List<PageTimeEvent> getPageTimesByUsername(String username) {
        return pageTimeEventRepository.findByUsernameOrderByRecordedAtDesc(username);
    }

    public List<PageTimeEvent> getPageTimesByPage(String page) {
        return pageTimeEventRepository.findByPageOrderByRecordedAtDesc(page);
    }

    public List<Map<String, Object>> getAverageTimeByPage() {
        return pageTimeEventRepository.getAverageTimeByPage();
    }

    public List<Map<String, Object>> getTotalTimeByUser() {
        return pageTimeEventRepository.getTotalTimeByUser();
    }

    public List<PageTimeEvent> getRecentPageTimes(int hours) {
        LocalDateTime startDate = LocalDateTime.now().minusHours(hours);
        return pageTimeEventRepository.findRecentPageTimes(startDate);
    }

    public Double getAverageTimeForPage(String page) {
        return pageTimeEventRepository.getAverageTimeForPage(page);
    }
}
