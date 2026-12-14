package com.stagecraft.intelligence.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RealtimeEventService {

    private final SimpMessagingTemplate messagingTemplate;

    public void publish(String tenantId, String type, Object payload) {
        if (tenantId == null || tenantId.isBlank()) {
            return;
        }
        messagingTemplate.convertAndSend("/topic/tenant/" + tenantId + "/events", Map.of(
                "type", type,
                "payload", payload == null ? Map.of() : payload,
                "at", Instant.now().toString()
        ));
    }
}
