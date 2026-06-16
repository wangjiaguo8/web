package com.demo.web.controller;

import com.demo.web.dto.ApiResponse;
import com.demo.web.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final String apiKey;
    private final String apiUrl;
    private final String model;
    private final HttpClient client = HttpClient.newHttpClient();

    public ChatController(
            @Value("${app.ai.api-key:}") String apiKey,
            @Value("${app.ai.api-url:https://api.openai.com/v1/chat/completions}") String apiUrl,
            @Value("${app.ai.model:gpt-3.5-turbo}") String model) {
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> chat(@RequestBody Map<String, Object> body) {
        var up = SecurityUtils.getCurrentUser();
        if (up == null) return ResponseEntity.ok(ApiResponse.error("未登录"));

        @SuppressWarnings("unchecked")
        List<Map<String, String>> messages = (List<Map<String, String>>) body.get("messages");
        if (messages == null || messages.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("消息不能为空"));
        }

        // Add system prompt
        messages.add(0, Map.of("role", "system", "content",
            "你是国子开发的AI助手。你是一个有用的AI助手，可以帮助用户解答问题、处理文件、提供建议等。请用中文回答。"));

        if (apiKey == null || apiKey.isBlank()) {
            return ResponseEntity.ok(new java.util.HashMap<>(Map.of(
                "success", true,
                "data", Map.of("reply", "AI 服务未配置。请在 application.yml 中设置 app.ai.api-key。"),
                "message", "ok"
            )));
        }

        try {
            String jsonBody = new com.fasterxml.jackson.databind.ObjectMapper()
                .writeValueAsString(Map.of("model", model, "messages", messages, "temperature", 0.7));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .timeout(java.time.Duration.ofSeconds(60))
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            @SuppressWarnings("unchecked")
            Map<String, Object> responseMap = new com.fasterxml.jackson.databind.ObjectMapper()
                .readValue(response.body(), java.util.HashMap.class);

            if (response.statusCode() != 200) {
                return ResponseEntity.ok(new java.util.HashMap<>(Map.of(
                    "success", false,
                    "message", "AI 服务返回错误: " + responseMap.getOrDefault("error", response.body()) ,
                    "data", null
                )));
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
            String reply = "";
            if (choices != null && !choices.isEmpty()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                reply = (String) message.get("content");
            }

            return ResponseEntity.ok(new java.util.HashMap<>(Map.of(
                "success", true,
                "data", Map.of("reply", reply),
                "message", "ok"
            )));
        } catch (Exception e) {
            return ResponseEntity.ok(new java.util.HashMap<>(Map.of(
                "success", false,
                "message", "AI 请求失败: " + e.getMessage(),
                "data", null
            )));
        }
    }
}