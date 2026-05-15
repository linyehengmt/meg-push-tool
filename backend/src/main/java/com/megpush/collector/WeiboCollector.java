package com.megpush.collector;

import com.fasterxml.jackson.databind.JsonNode;
import com.megpush.model.HotItem;
import com.megpush.service.OpencliRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class WeiboCollector implements HotCollector {

    private static final Logger log = LoggerFactory.getLogger(WeiboCollector.class);
    private final OpencliRunner runner;

    public WeiboCollector(OpencliRunner runner) {
        this.runner = runner;
    }

    @Override
    public String getSourceName() { return "weibo"; }

    @Override
    public String getDisplayName() { return "微博热搜"; }

    @Override
    public List<HotItem> collect(int limit) {
        List<HotItem> items = new ArrayList<>();
        JsonNode hotList = runner.run("weibo hot --limit " + limit + " -f json");
        if (hotList == null || !hotList.isArray()) return items;

        for (JsonNode node : hotList) {
            int rank = node.get("rank").asInt();
            String word = node.get("word").asText();
            String url = node.has("url") ? node.get("url").asText() : "";
            String category = node.has("category") && !node.get("category").isNull()
                    ? node.get("category").asText() : "";
            String label = node.has("label") && !node.get("label").isNull()
                    ? node.get("label").asText() : "";
            long hotValue = node.has("hot_value") ? node.get("hot_value").asLong() : 0;

            String heat = formatHeat(hotValue, label, category);
            String summary = category.isEmpty() ? "" : "分类: " + category;

            items.add(new HotItem(rank, word, url, heat, summary));
        }
        return items;
    }

    private String formatHeat(long hotValue, String label, String category) {
        StringBuilder sb = new StringBuilder();
        if (!label.isEmpty()) sb.append("[").append(label).append("] ");
        if (hotValue >= 10000) {
            sb.append(String.format("%.0f万", hotValue / 10000.0));
        } else {
            sb.append(hotValue);
        }
        return sb.toString();
    }
}
