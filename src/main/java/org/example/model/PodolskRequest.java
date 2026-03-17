package org.example.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;

@Entity
public class PodolskRequest extends BaseRequest {

    @Column(name = "delivery_address")
    private String deliveryAddress;

    @Column(name = "courier_name")
    private String courierName;

    public PodolskRequest() {}

    public PodolskRequest(String requestNumber, String comment,
                          RequestStatus status, User createdBy,
                          String deliveryAddress) {
//                          String deliveryAddress, String courierName) {
        super(requestNumber, comment, status, createdBy);
        this.deliveryAddress = deliveryAddress;
//        this.courierName = courierName;
    }

    // Геттеры и сеттеры
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

//    public String getCourierName() { return courierName; }
//    public void setCourierName(String courierName) { this.courierName = courierName; }
}