package com.edu.plataforma.model;

public class CartItem {
    private Long courseId;
    private String title;
    private Double price;
    private String imageUrl;

    public CartItem() {}

    public CartItem(Long courseId, String title, Double price, String imageUrl) {
        this.courseId = courseId;
        this.title = title;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
