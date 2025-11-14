package com.grandline.tickets.model.enums;

public enum TicketStatus {
    NEW,                // Recién creado por cliente
    PENDING_INFO,       // PM solicita más información
    PENDING_APPROVAL,   // Feature esperando aprobación de presupuesto
    APPROVED,           // Feature aprobado comercialmente
    REJECTED,           // Feature rechazado por cliente
    IN_PROGRESS,        // Desarrollador trabajando
    OVERDUE,            // SLA vencido
    QA,                 // En revisión/staging
    QA_RETURNED,        // Cliente rechazó la solución
    RESOLVED,           // Solución implementada
    CLOSED              // Ticket cerrado definitivamente
}
