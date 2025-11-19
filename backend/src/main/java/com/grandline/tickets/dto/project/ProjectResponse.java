package com.grandline.tickets.dto.project;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ProjectResponse {
    private Long id;
    private String name;
    private String clientCode;
    private String description;
    private Boolean active;
    private Long clientOwnerId;
    private String clientOwnerName;
    private int ticketCount;
    private int openTicketCount;
    private LocalDateTime createdAt;
}
