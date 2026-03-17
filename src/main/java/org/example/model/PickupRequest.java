package org.example.model;

import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
public class PickupRequest extends BaseRequest {

    public PickupRequest() {}

    public PickupRequest(String requestNumber, String comment,
                         RequestStatus status, User createdBy) {
        super(requestNumber, comment, status, createdBy);
    }
}