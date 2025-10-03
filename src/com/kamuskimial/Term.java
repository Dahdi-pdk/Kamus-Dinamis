package com.kamuskimial;

public class Term {
    private long id;
    private String name;
    private String definition;
    private String category;
    private long createdAt;

    public Term() {}

    public Term(long id, String name, String definition, String category, long createdAt) {
        this.id = id;
        this.name = name;
        this.definition = definition;
        this.category = category;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDefinition() { return definition; }
    public void setDefinition(String definition) { this.definition = definition; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
