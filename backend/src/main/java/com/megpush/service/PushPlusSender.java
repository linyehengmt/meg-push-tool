package com.megpush.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.megpush.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@Service
public class PushPlusSender {

    private static final Logger log = LoggerFactory.getLogger(PushPlusSender.class);
    private final AppConfig config;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    public PushPlusSender(AppConfig config) {
        this.config = config;
    }

    public boolean send(String title, String content) {
        try {
            Map<String, String> body = Map.of(
                    "token", config.getToken(),
                    "title", title,
                    "content", content,
                    "template", "html"
            );
            String json = mapper.writeValueAsString(body);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://www.pushplus.plus/send"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(15))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> resp = client.send(req,
                    HttpResponse.BodyHandlers.ofString());

            Map<?, ?> result = mapper.readValue(resp.body(), Map.class);
            if (Integer.valueOf(200).equals(result.get("code"))) {
                log.info("PushPlus 推送成功: {}", title);
                return true;
            } else {
                log.error("PushPlus 推送失败: code={} msg={}", result.get("code"), result.get("msg"));
                return false;
            }
        } catch (Exception e) {
            log.error("PushPlus 推送异常: {}", e.getMessage());
            return false;
        }
    }
}
