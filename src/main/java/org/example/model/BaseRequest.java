package org.example.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "request_type")
public abstract class BaseRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_number", unique = true, nullable = false)
    private String requestNumber;

    @Column(name = "comment")
    private String comment;

    @Column(name = "created_at", nullable = false)
    private LocalDate createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RequestStatus status;

    @ManyToOne
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RequestItem> requestItems = new ArrayList<>();

    // Конструкторы
    public BaseRequest() {}

    public BaseRequest(String requestNumber, String comment,
                       RequestStatus status, User createdBy) {
        this.requestNumber = requestNumber;
        this.comment = comment;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = LocalDate.now();
        this.requestItems = new ArrayList<>();
    }

    // Методы для работы с предметами
    public void addItem(Item item, Integer quantity) {
        RequestItem requestItem = new RequestItem(this, item, quantity);
        requestItems.add(requestItem);
    }

    public void addItem(Item item, Integer quantity, String customDescription) {
        RequestItem requestItem = new RequestItem(this, item, quantity, customDescription);
        requestItems.add(requestItem);
    }

    public String getItemsDisplay() {
        StringBuilder sb = new StringBuilder();
        for (RequestItem ri : requestItems) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(ri.getDisplayName());
        }
        return sb.toString();
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public User getAssignedTo() { return assignedTo; }
    public void setAssignedTo(User assignedTo) { this.assignedTo = assignedTo; }

    public List<RequestItem> getRequestItems() { return requestItems; }
    public void setRequestItems(List<RequestItem> requestItems) { this.requestItems = requestItems; }
}