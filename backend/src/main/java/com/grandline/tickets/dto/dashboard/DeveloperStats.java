package com.grandline.tickets.dto.dashboard;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeveloperStats {
    private Long developerId;
    private String developerName;
    private long assignedTickets;
    private long completedTickets;
    private long qaReturnedTickets;
    private double qaReturnRate;
}
