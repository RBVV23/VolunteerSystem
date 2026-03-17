package org.example.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;

@Entity
public class CdekRequest extends BaseRequest {

    @Column(name = "recipient_name")
    private String recipientName;

    @Column(name = "recipient_phone")
    private String recipientPhone;

    @Column(name = "cdek_address")
    private String cdekAddress;

    public CdekRequest() {}

    public CdekRequest(String requestNumber, String comment,
                       RequestStatus status, User createdBy,
                       String recipientName, String recipientPhone, String cdekAddress) {
        super(requestNumber, comment, status, createdBy);
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.cdekAddress = cdekAddress;
    }

    // Геттеры и сеттеры
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getRecipientPhone() { return recipientPhone; }
    public void setRecipientPhone(String recipientPhone) { this.recipientPhone = recipientPhone; }

    public String getCdekAddress() { return cdekAddress; }
    public void setCdekAddress(String cdekAddress) { this.cdekAddress = cdekAddress; }
}