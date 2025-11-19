package com.grandline.tickets.dto.ticket;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TicketQuoteRequest {
    
    @NotNull(message = "Las horas cotizadas son requeridas")
    @Positive(message = "Las horas deben ser positivas")
    private BigDecimal quotedHours;
    
    @NotNull(message = "El costo cotizado es requerido")
    @Positive(message = "El costo debe ser positivo")
    private BigDecimal quotedCost;
}
