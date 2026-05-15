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
public class ZhihuCollector implements HotCollector {

    private static final Logger log = LoggerFactory.getLogger(ZhihuCollector.class);
    private final OpencliRunner runner;

    public ZhihuCollector(OpencliRunner runner) {
        this.runner = runner;
    }

    @Override
    public String getSourceName() { return "zhihu"; }

    @Override
    public String getDisplayName() { return "知乎热榜"; }

    @Override
    public List<HotItem> collect(int limit) {
        List<HotItem> items = new ArrayList<>();
        JsonNode hotList = runner.run("zhihu hot --limit " + limit + " -f json");
        if (hotList == null || !hotList.isArray()) return items;

        for (JsonNode node : hotList) {
            int rank = node.get("rank").asInt();
            String title = node.get("title").asText();
            String url = node.get("url").asText();
            String heat = node.has("heat") ? node.get("heat").asText() : "";

            // 获取 top1 高赞回答作为摘要
            String summary = "";
            String id = url.substring(url.lastIndexOf("/") + 1);
            JsonNode answers = runner.run("zhihu question " + id + " --limit 1 -f json");
            if (answers != null && answers.isArray() && answers.size() > 0) {
                JsonNode top = answers.get(0);
                String author = top.has("author") ? top.get("author").asText() : "";
                int votes = top.has("votes") ? top.get("votes").asInt() : 0;
                String content = top.has("content") ? top.get("content").asText() : "";
                summary = author + " · " + votes + " 赞: " + content;
            }

            items.add(new HotItem(rank, title, url, heat, summary));
        }
        return items;
    }
}
