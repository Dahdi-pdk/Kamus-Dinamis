package com.kamuskimial;

public class Reference {
    private long id;
    private long termId;
    private String title;
    private String url;

    public Reference() {}

    public Reference(long id, long termId, String title, String url) {
        this.id = id;
        this.termId = termId;
        this.title = title;
        this.url = url;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getTermId() { return termId; }
    public void setTermId(long termId) { this.termId = termId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
