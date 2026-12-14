package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.AiUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AiServiceClient {

    private final RestClient restClient;

    public AiServiceClient(RestClient.Builder builder,
                           @Value("${app.ai.base-url}") String baseUrl,
                           @Value("${app.ai.timeout-seconds:20}") int timeoutSeconds) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(Math.min(5, timeoutSeconds)));
        factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));
        this.restClient = builder
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> post(String path, Object body) {
        try {
            Map<String, Object> response = restClient.post()
                    .uri(path)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body == null ? Map.of() : body)
                    .retrieve()
                    .body(Map.class);
            return response == null ? Map.of() : response;
        } catch (RestClientResponseException ex) {
            throw new AiUnavailableException("AI service returned " + ex.getStatusCode(), ex);
        } catch (Exception ex) {
            throw new AiUnavailableException("AI service request failed: " + ex.getMessage(), ex);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> get(String path) {
        try {
            Map<String, Object> response = restClient.get()
                    .uri(path)
                    .retrieve()
                    .body(Map.class);
            return response == null ? Map.of() : response;
        } catch (Exception ex) {
            throw new AiUnavailableException("AI service request failed: " + ex.getMessage(), ex);
        }
    }

    public Map<String, Object> health() {
        try {
            Map<String, Object> response = restClient.get().uri("/health").retrieve().body(Map.class);
            if (response != null) {
                return response;
            }
        } catch (Exception ignored) {
        }
        Map<String, Object> offline = new LinkedHashMap<>();
        offline.put("status", "offline");
        offline.put("service", "stagecraft-ai");
        return offline;
    }
}
