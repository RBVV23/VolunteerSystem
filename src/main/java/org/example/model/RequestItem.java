package org.example.model;

import jakarta.persistence.*;
import org.example.model.BaseRequest;  // а не Request

@Entity
@Table(name = "request_items")
public class RequestItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "request_id", nullable = false)
    private BaseRequest request;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false)
    private Integer quantity;

    private String customDescription;

    // Конструкторы
    public RequestItem() {}

    public RequestItem(BaseRequest request, Item item, Integer quantity) {
        this.request = request;
        this.item = item;
        this.quantity = quantity;
    }

    public RequestItem(BaseRequest request, Item item, Integer quantity, String customDescription) {
        this(request, item, quantity);
        this.customDescription = customDescription;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BaseRequest getRequest() { return request; }
    public void setRequest(BaseRequest request) { this.request = request; }

    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getCustomDescription() { return customDescription; }
    public void setCustomDescription(String customDescription) { this.customDescription = customDescription; }

    public String getDisplayName() {
        if (customDescription != null && !customDescription.isEmpty()) {
            return item.getName() + ": " + customDescription + " (" + quantity + ")";
        }
        return item.getName() + " (" + quantity + ")";
    }
}

