package com.megpush.service;

import com.megpush.model.HotItem;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class MessageBuilder {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy年M月d日");

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public String build(String platform, String label, List<HotItem> items) {
        String today = LocalDate.now().format(FMT);
        StringBuilder html = new StringBuilder();
        html.append("<h2>").append(label).append(" — ").append(today).append("</h2>");
        html.append("<ol style=\"padding-left:20px\">");

        for (HotItem item : items) {
            html.append("<li style=\"margin-bottom:14px;border-bottom:1px solid #f0f0f0;padding-bottom:10px\">");

            // 标题 + 链接
            html.append("<a href=\"").append(esc(item.getUrl()))
                    .append("\" style=\"font-size:15px;font-weight:600;color:#1a1a1a;text-decoration:none\">")
                    .append(esc(item.getTitle())).append("</a>");

            // 热度
            if (item.getHeat() != null && !item.getHeat().isEmpty()) {
                html.append(" <span style=\"color:#ff6b35;font-size:11px\">")
                        .append(esc(item.getHeat())).append("</span>");
            }

            // 摘要
            if (item.getSummary() != null && !item.getSummary().isEmpty()) {
                String summary = item.getSummary();
                if (summary.length() > 200) summary = summary.substring(0, 200) + "...";
                html.append("<p style=\"color:#666;margin:4px 0 0 20px;font-size:13px;line-height:1.5\">")
                        .append(esc(summary)).append("</p>");
            }

            html.append("</li>");
        }

        html.append("</ol>");
        return html.toString();
    }
}
