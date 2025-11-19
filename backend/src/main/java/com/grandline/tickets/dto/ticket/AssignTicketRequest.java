package com.grandline.tickets.dto.ticket;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignTicketRequest {
    
    @NotNull(message = "El ID del desarrollador es requerido")
    private Long assigneeId;
}
