package org.devdaniel.clone.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.devdaniel.clone.dto.ClickEventDTO;
import org.devdaniel.clone.entity.ClickEvent;
import org.devdaniel.clone.repository.ClickEventRepository;
import org.devdaniel.clone.util.UserAgentParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClickEventService {

    private final ClickEventRepository clickEventRepository;

    @Transactional
    public void recordClickEvent(ClickEventDTO dto) {
        try {
            String userAgent = dto.getUserAgent();

            ClickEvent event = ClickEvent.builder()
                    .buttonName(dto.getButtonName())
                    .page(dto.getPage())
                    .username(dto.getUsername())
                    .sessionId(dto.getSessionId())
                    .userAgent(userAgent)
                    .ipAddress(dto.getIpAddress())
                    .device(UserAgentParser.getDevice(userAgent))
                    .browser(UserAgentParser.getBrowser(userAgent))
                    .operatingSystem(UserAgentParser.getOperatingSystem(userAgent))
                    .build();

            clickEventRepository.save(event);
            log.info("Click event recorded: {} on {} by {} [{}]", dto.getButtonName(), dto.getPage(),
                    dto.getUsername() != null ? dto.getUsername() : "Anonymous", event.getDevice());
        } catch (Exception e) {
            log.error("Error recording click event: {}", e.getMessage(), e);
        }
    }

    public List<ClickEvent> getAllEvents() {
        return clickEventRepository.findAllByOrderByClickedAtDesc();
    }

    public List<ClickEvent> getEventsByUsername(String username) {
        return clickEventRepository.findByUsernameOrderByClickedAtDesc(username);
    }

    public List<ClickEvent> getEventsByPage(String page) {
        return clickEventRepository.findByPageOrderByClickedAtDesc(page);
    }

    public List<Map<String, Object>> getClickStatsByButton() {
        return clickEventRepository.countClicksByButton();
    }

    public List<Map<String, Object>> getClickStatsByPage() {
        return clickEventRepository.countClicksByPage();
    }

    public List<ClickEvent> getRecentClicks(int hours) {
        LocalDateTime startDate = LocalDateTime.now().minusHours(hours);
        return clickEventRepository.findRecentClicks(startDate);
    }

    public Long getTodayClickCount() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return clickEventRepository.countByClickedAtAfter(startOfDay);
    }
}
