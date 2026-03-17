package org.example.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;

    private Integer weight;

    private Integer costPrice;

    @OneToMany(mappedBy = "item")
    private List<RequestItem> requestItems = new ArrayList<>();

    // Конструкторы
    public Item() {}

    public Item(String name, String description, Integer weight, Integer costPrice) {
        this.name = name;
        this.description = description;
        this.weight = weight;
        this.costPrice = costPrice;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getWeight() { return weight; }
    public void setWeight(Integer weight) { this.weight = weight; }

    public Integer getCostPrice() { return costPrice; }
    public void setCostPrice(Integer costPrice) { this.costPrice = costPrice; }

    public List<RequestItem> getRequestItems() { return requestItems; }
    public void setRequestItems(List<RequestItem> requestItems) { this.requestItems = requestItems; }
}