package com.example.gestion_products.model;



public class Product {
    private String id;
    private String name;
    private Double price;
    private String category;
    
    // Constructeurs
    public Product() {}
    
    public Product(String id, String name, Double price, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
    }
    
    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    @Override
    public String toString() {
        return "Product{id='" + id + "', name='" + name + 
               "', price=" + price + ", category='" + category + "'}";
    }
}
