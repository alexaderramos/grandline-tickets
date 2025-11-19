package com.grandline.tickets.dto.ticket;

import com.grandline.tickets.model.enums.Priority;
import com.grandline.tickets.model.enums.TicketType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TicketRequest {
    
    @NotBlank(message = "El título es requerido")
    @Size(max = 200, message = "El título no puede exceder 200 caracteres")
    private String title;
    
    private String description;
    
    @NotNull(message = "El tipo de ticket es requerido")
    private TicketType type;
    
    @NotNull(message = "La prioridad es requerida")
    private Priority priority;
    
    @NotNull(message = "El proyecto es requerido")
    private Long projectId;
}
