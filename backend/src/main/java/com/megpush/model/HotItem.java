package com.megpush.model;

public class HotItem {
    private int rank;
    private String title;
    private String url;
    private String heat;
    private String summary;

    public HotItem() {}

    public HotItem(int rank, String title, String url, String heat, String summary) {
        this.rank = rank;
        this.title = title;
        this.url = url;
        this.heat = heat;
        this.summary = summary;
    }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getHeat() { return heat; }
    public void setHeat(String heat) { this.heat = heat; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
