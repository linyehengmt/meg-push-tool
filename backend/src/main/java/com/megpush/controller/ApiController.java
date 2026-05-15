package com.megpush.controller;

import com.megpush.config.AppConfig;
import com.megpush.model.CollectorConfig;
import com.megpush.service.ConfigService;
import com.megpush.service.TaskSchedulerManager;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ConfigService configService;
    private final TaskSchedulerManager taskManager;
    private final AppConfig appConfig;

    public ApiController(ConfigService configService,
                         TaskSchedulerManager taskManager,
                         AppConfig appConfig) {
        this.configService = configService;
        this.taskManager = taskManager;
        this.appConfig = appConfig;
    }

    // 获取采集器列表，知乎、微博、hacker news...
    @GetMapping("/collectors")
    public List<CollectorConfig> getCollectors() {
        return configService.getCollectors();
    }

    // 修改采集器，这里只能改cron表达式
    @PutMapping("/collectors/{name}")
    public Map<String, Object> updateCollector(@PathVariable String name,
                                               @RequestBody CollectorConfig partial) {
        Optional<CollectorConfig> updated = configService.update(name, partial);
        if (updated.isPresent()) {
            taskManager.refresh(name);
            return Map.of("success", true, "data", updated.get());
        }
        return Map.of("success", false, "message", "配置不存在: " + name);
    }

    @PostMapping("/collectors/{name}/trigger")
    public Map<String, Object> triggerCollector(@PathVariable String name) {
        return taskManager.triggerNow(name);
    }

    @PostMapping("/trigger-all")
    public List<Map<String, Object>> triggerAll() {
        return taskManager.triggerAll();
    }

    @GetMapping("/logs")
    public List<Map<String, Object>> getLogs() {
        return configService.getLogs();
    }

    @PutMapping("/config/token")
    public Map<String, Object> updateToken(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        if (token != null && !token.isBlank()) {
            appConfig.setToken(token);
            return Map.of("success", true, "message", "Token 已更新");
        }
        return Map.of("success", false, "message", "Token 不能为空");
    }

    @GetMapping("/config/token")
    public Map<String, String> getToken() {
        String token = appConfig.getToken();
        String masked = token.length() > 8
                ? token.substring(0, 4) + "****" + token.substring(token.length() - 4)
                : "****";
        return Map.of("token", masked);
    }
}
