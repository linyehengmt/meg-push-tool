package com.megpush.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.megpush.model.CollectorConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ConfigService {

    private static final Logger log = LoggerFactory.getLogger(ConfigService.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final String configPath;
    private List<CollectorConfig> collectors = new ArrayList<>();
    private final List<java.util.Map<String, Object>> logs = new ArrayList<>();

    public ConfigService(@Value("${config.file:config.json}") String configPath) {
        this.configPath = configPath;
    }

    @PostConstruct
    public void init() { load(); }

    public List<CollectorConfig> getCollectors() { return collectors; }

    public Optional<CollectorConfig> get(String name) {
        return collectors.stream().filter(c -> c.getName().equals(name)).findFirst();
    }

    public Optional<CollectorConfig> update(String name, CollectorConfig partial) {
        get(name).ifPresent(existing -> {
            if (partial.getCron() != null && !partial.getCron().isBlank())
                existing.setCron(partial.getCron());
            existing.setEnabled(partial.isEnabled());
            if (partial.getLimit() > 0)
                existing.setLimit(partial.getLimit());
        });
        save();
        return get(name);
    }

    public void updateLastPush(String name, boolean success) {
        get(name).ifPresent(c -> {
            c.setLastPushTime(LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("MM-dd HH:mm")));
            c.setLastPushStatus(success ? "success" : "failed");
        });
        save();
    }

    public void addLog(String platform, String type, boolean success) {
        java.util.Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("time", LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("MM-dd HH:mm:ss")));
        entry.put("platform", platform);
        entry.put("type", type);
        entry.put("status", success ? "success" : "failed");
        logs.add(0, entry);
        if (logs.size() > 50) logs.remove(logs.size() - 1);
    }

    public List<java.util.Map<String, Object>> getLogs() { return logs; }

    public synchronized void save() {
        try {
            java.util.Map<String, Object> data = new LinkedHashMap<>();
            data.put("collectors", collectors);
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(configPath), data);
        } catch (IOException e) {
            log.error("保存配置失败: {}", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void load() {
        File file = new File(configPath);
        if (file.exists()) {
            try {
                java.util.Map<String, Object> data = mapper.readValue(file,
                        new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String, Object>>() {});
                List<java.util.Map<String, Object>> list =
                        (List<java.util.Map<String, Object>>) data.get("collectors");
                if (list != null) {
                    collectors = list.stream().map(m -> {
                        CollectorConfig c = new CollectorConfig();
                        c.setName((String) m.get("name"));
                        c.setCron((String) m.get("cron"));
                        c.setEnabled((Boolean) m.getOrDefault("enabled", true));
                        c.setLimit(((Number) m.getOrDefault("limit", 10)).intValue());
                        c.setLastPushTime((String) m.get("lastPushTime"));
                        c.setLastPushStatus((String) m.get("lastPushStatus"));
                        return c;
                    }).toList();
                }
            } catch (IOException e) {
                log.warn("读取配置失败，使用默认: {}", e.getMessage());
                initDefaults();
            }
        } else {
            initDefaults();
        }
    }

    private void initDefaults() {
        collectors = new ArrayList<>(List.of(
                new CollectorConfig("zhihu",      "0 0 9 * * *", true, 10),
                new CollectorConfig("weibo",      "0 0 9 * * *", true, 10),
                new CollectorConfig("hackernews", "0 0 9 * * *", true, 10),
                new CollectorConfig("twitter",    "0 0 10 * * *", false, 10)
        ));
        save();
    }
}
