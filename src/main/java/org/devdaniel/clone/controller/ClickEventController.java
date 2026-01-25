package org.devdaniel.clone.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.devdaniel.clone.dto.ClickEventDTO;
import org.devdaniel.clone.dto.PageTimeDTO;
import org.devdaniel.clone.entity.ClickEvent;
import org.devdaniel.clone.entity.PageTimeEvent;
import org.devdaniel.clone.service.ClickEventService;
import org.devdaniel.clone.service.PageTimeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class ClickEventController {

    private final ClickEventService clickEventService;
    private final PageTimeService pageTimeService;

    @PostMapping("/click")
    public ResponseEntity<Map<String, String>> recordClick(@RequestBody ClickEventDTO dto, HttpServletRequest request) {
        // Get authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            dto.setUsername(auth.getName());
        }

        // Get session ID
        dto.setSessionId(request.getSession().getId());

        // Get user agent
        dto.setUserAgent(request.getHeader("User-Agent"));

        // Get IP address
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty()) {
            ipAddress = request.getRemoteAddr();
        }
        dto.setIpAddress(ipAddress);

        clickEventService.recordClickEvent(dto);

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<List<ClickEvent>> getAllEvents() {
        return ResponseEntity.ok(clickEventService.getAllEvents());
    }

    @GetMapping("/stats/buttons")
    public ResponseEntity<List<Map<String, Object>>> getButtonStats() {
        return ResponseEntity.ok(clickEventService.getClickStatsByButton());
    }

    @GetMapping("/stats/pages")
    public ResponseEntity<List<Map<String, Object>>> getPageStats() {
        return ResponseEntity.ok(clickEventService.getClickStatsByPage());
    }

    @GetMapping("/recent/{hours}")
    public ResponseEntity<List<ClickEvent>> getRecentClicks(@PathVariable int hours) {
        return ResponseEntity.ok(clickEventService.getRecentClicks(hours));
    }

    @GetMapping("/today/count")
    public ResponseEntity<Map<String, Long>> getTodayCount() {
        Map<String, Long> response = new HashMap<>();
        response.put("count", clickEventService.getTodayClickCount());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/page-time")
    public ResponseEntity<Map<String, String>> recordPageTime(@RequestBody PageTimeDTO dto, HttpServletRequest request) {
        // Get authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            dto.setUsername(auth.getName());
        }

        // Get session ID
        dto.setSessionId(request.getSession().getId());

        // Get user agent
        dto.setUserAgent(request.getHeader("User-Agent"));

        // Get IP address
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty()) {
            ipAddress = request.getRemoteAddr();
        }
        dto.setIpAddress(ipAddress);

        pageTimeService.recordPageTime(dto);

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/page-time/all")
    public ResponseEntity<List<PageTimeEvent>> getAllPageTimes() {
        return ResponseEntity.ok(pageTimeService.getAllPageTimes());
    }

    @GetMapping("/page-time/stats/avg")
    public ResponseEntity<List<Map<String, Object>>> getAverageTimeByPage() {
        return ResponseEntity.ok(pageTimeService.getAverageTimeByPage());
    }

    @GetMapping("/page-time/stats/users")
    public ResponseEntity<List<Map<String, Object>>> getTotalTimeByUser() {
        return ResponseEntity.ok(pageTimeService.getTotalTimeByUser());
    }
}
