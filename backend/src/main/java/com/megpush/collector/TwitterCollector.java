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
public class TwitterCollector implements HotCollector {

    private static final Logger log = LoggerFactory.getLogger(TwitterCollector.class);
    private final OpencliRunner runner;

    public TwitterCollector(OpencliRunner runner) {
        this.runner = runner;
    }

    @Override
    public String getSourceName() { return "twitter"; }

    @Override
    public String getDisplayName() { return "Twitter 趋势"; }

    @Override
    public List<HotItem> collect(int limit) {
        List<HotItem> items = new ArrayList<>();
        JsonNode list = runner.run("twitter trending --limit " + limit + " -f json");
        if (list == null || !list.isArray()) return items;

        for (JsonNode node : list) {
            int rank = node.has("rank") ? node.get("rank").asInt() : items.size() + 1;
            String name = node.has("name") ? node.get("name").asText() : "";
            String url = node.has("url") ? node.get("url").asText() : "";
            String posts = node.has("posts") ? node.get("posts").asText() : "";
            String summary = node.has("summary") ? node.get("summary").asText() : "";

            items.add(new HotItem(rank, name, url, posts, summary));
        }
        return items;
    }
}
