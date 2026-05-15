package com.megpush.collector;

import com.fasterxml.jackson.databind.JsonNode;
import com.megpush.model.HotItem;
import com.megpush.service.OpencliRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class HackerNewsCollector implements HotCollector {

    private final OpencliRunner runner;

    public HackerNewsCollector(OpencliRunner runner) {
        this.runner = runner;
    }

    @Override
    public String getSourceName() { return "hackernews"; }

    @Override
    public String getDisplayName() { return "Hacker News"; }

    @Override
    public List<HotItem> collect(int limit) {
        List<HotItem> items = new ArrayList<>();
        JsonNode list = runner.run("hackernews top --limit " + limit + " -f json");
        if (list == null || !list.isArray()) return items;

        for (JsonNode node : list) {
            int rank = node.get("rank").asInt();
            String title = node.get("title").asText();
            String url = node.has("url") ? node.get("url").asText() : "";
            int score = node.has("score") ? node.get("score").asInt() : 0;
            int comments = node.has("comments") ? node.get("comments").asInt() : 0;
            String author = node.has("author") ? node.get("author").asText() : "";

            String summary = author + " · " + comments + " comments";
            String heat = score + " points";

            items.add(new HotItem(rank, title,
                    url.isEmpty() ? "https://news.ycombinator.com/item?id=" + node.get("id").asText() : url,
                    heat, summary));
        }
        return items;
    }
}
