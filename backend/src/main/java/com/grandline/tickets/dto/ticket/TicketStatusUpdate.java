package com.grandline.tickets.dto.ticket;

import com.grandline.tickets.model.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TicketStatusUpdate {
    
    @NotNull(message = "El nuevo estado es requerido")
    private TicketStatus newStatus;
    
    private String comment;
}
