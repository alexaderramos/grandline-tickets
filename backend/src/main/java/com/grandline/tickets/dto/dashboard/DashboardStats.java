package com.grandline.tickets.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardStats {
    private long totalTickets;
    private long openTickets;
    private long overdueTickets;
    private long pendingApproval;
    private long inProgress;
    private long resolvedToday;
    
    private Map<String, Long> ticketsByStatus;
    private Map<String, Long> ticketsByType;
    private Map<String, Long> ticketsByPriority;
    
    private List<DeveloperStats> developerStats;
}
