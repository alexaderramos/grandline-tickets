package com.grandline.tickets.dto.ticket;

import com.grandline.tickets.model.enums.Priority;
import com.grandline.tickets.model.enums.TicketStatus;
import com.grandline.tickets.model.enums.TicketType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TicketResponse {
    private Long id;
    private String title;
    private String description;
    private TicketType type;
    private TicketStatus status;
    private Priority priority;
    private LocalDateTime slaDeadline;
    private BigDecimal quotedHours;
    private BigDecimal quotedCost;
    private boolean overdue;
    
    // Project info
    private Long projectId;
    private String projectName;
    
    // Reporter info
    private Long reporterId;
    private String reporterName;
    private String reporterEmail;
    
    // Assignee info
    private Long assigneeId;
    private String assigneeName;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    
    private int commentCount;
    
    // Last status change comment (useful for QA_RETURNED feedback)
    private String lastStatusComment;
}
