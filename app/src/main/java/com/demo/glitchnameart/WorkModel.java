package com.demo.glitchnameart;

public class WorkModel {
    public String id;
    public String imageUrl;
    public long timestamp;

    public WorkModel() {}

    public WorkModel(String id, String imageUrl, long timestamp) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
    }
}
