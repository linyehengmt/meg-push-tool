package com.megpush.service;

import com.megpush.collector.HotCollector;
import com.megpush.model.CollectorConfig;
import com.megpush.model.HotItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Component
public class TaskSchedulerManager {

    private static final Logger log = LoggerFactory.getLogger(TaskSchedulerManager.class);
    private final ConfigService configService;
    private final MessageBuilder messageBuilder;
    private final PushPlusSender pushPlusSender;
    private final List<HotCollector> hotCollectors;
    private final ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
    private final Map<String, ScheduledFuture<?>> futures = new ConcurrentHashMap<>();

    public TaskSchedulerManager(ConfigService configService,
                                MessageBuilder messageBuilder,
                                PushPlusSender pushPlusSender,
                                List<HotCollector> hotCollectors) {
        this.configService = configService;
        this.messageBuilder = messageBuilder;
        this.pushPlusSender = pushPlusSender;
        this.hotCollectors = hotCollectors;
    }

    @PostConstruct
    public void init() {
        scheduler.setPoolSize(4);
        scheduler.initialize();

        for (HotCollector collector : hotCollectors) {
            configService.get(collector.getSourceName()).ifPresent(cfg -> {
                if (cfg.isEnabled()) {
                    schedule(collector, cfg);
                }
            });
        }
        log.info("调度器初始化完成，已注册 {} 个定时任务", futures.size());
    }

    @PreDestroy
    public void shutdown() {
        futures.values().forEach(f -> f.cancel(false));
        scheduler.shutdown();
    }

    public void schedule(HotCollector collector, CollectorConfig config) {
        String name = config.getName();
        cancel(name);

        ScheduledFuture<?> future = scheduler.schedule(
                () -> execute(collector, config, "auto"),
                new CronTrigger(config.getCron())
        );
        futures.put(name, future);
        log.info("已注册定时任务: {} cron={}", name, config.getCron());
    }

    public void cancel(String name) {
        ScheduledFuture<?> existing = futures.remove(name);
        if (existing != null) {
            existing.cancel(false);
            log.info("已取消定时任务: {}", name);
        }
    }

    public Map<String, Object> triggerNow(String name) {
        HotCollector collector = hotCollectors.stream()
                .filter(c -> c.getSourceName().equals(name))
                .findFirst().orElse(null);
        if (collector == null) {
            return Map.of("success", false, "message", "未知平台: " + name);
        }

        CollectorConfig cfg = configService.get(name).orElse(null);
        if (cfg == null) {
            return Map.of("success", false, "message", "配置不存在: " + name);
        }

        return execute(collector, cfg, "manual");
    }

    public List<Map<String, Object>> triggerAll() {
        List<Map<String, Object>> results = new ArrayList<>();
        for (HotCollector collector : hotCollectors) {
            configService.get(collector.getSourceName()).ifPresent(cfg -> {
                results.add(execute(collector, cfg, "manual"));
            });
        }
        return results;
    }

    public void refresh(String name) {
        cancel(name);
        configService.get(name).ifPresent(cfg -> {
            hotCollectors.stream()
                    .filter(c -> c.getSourceName().equals(name))
                    .findFirst()
                    .ifPresent(col -> {
                        if (cfg.isEnabled()) schedule(col, cfg);
                    });
        });
    }

    // 用来完成一次完整的采集 → 构建消息 → 推送 的流程
    /**
     * @param collector 负责抓取数据
     * @param cfg 提供抓取数据的配置，抓多少条，抓哪个平台
     * @param type 是否主动抓取
     * @return 返回执行结果摘要
     */
    private Map<String, Object> execute(HotCollector collector, CollectorConfig cfg, String type) {
        long start = System.currentTimeMillis();
        log.info("开始执行: {} ({})", cfg.getName(), type);
        try {
            // 调用对应collector的collect方法获取热榜数据
            List<HotItem> items = collector.collect(cfg.getLimit());
            if (items.isEmpty()) {
                configService.updateLastPush(cfg.getName(), false);
                configService.addLog(cfg.getName(), type, false);
                return Map.of("platform", cfg.getName(), "success", false,
                        "message", "未获取到数据", "count", 0);
            }

            String title = collector.getDisplayName() + " " + cfg.getName();
            String html = messageBuilder.build(cfg.getName(), collector.getDisplayName(), items);

            // 发送opencli采集好的热榜信息，发送至pushplus，
            boolean ok = pushPlusSender.send(title, html);

            configService.updateLastPush(cfg.getName(), ok);
            configService.addLog(cfg.getName(), type, ok);

            long cost = System.currentTimeMillis() - start;
            log.info("执行完成: {} 条数={} 耗时={}ms", cfg.getName(), items.size(), cost);
            return Map.of("platform", cfg.getName(), "success", ok,
                    "count", items.size(), "costMs", cost,
                    "message", ok ? "推送成功" : "推送失败");
        } catch (Exception e) {
            log.error("执行失败: {} - {}", cfg.getName(), e.getMessage());
            configService.updateLastPush(cfg.getName(), false);
            configService.addLog(cfg.getName(), type, false);
            return Map.of("platform", cfg.getName(), "success", false,
                    "message", e.getMessage(), "count", 0);
        }
    }
}
