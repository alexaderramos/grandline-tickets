package com.grandline.tickets.service;

import com.grandline.tickets.dto.ticket.*;
import com.grandline.tickets.model.entity.*;
import com.grandline.tickets.model.enums.*;
import com.grandline.tickets.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketHistoryRepository historyRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public List<TicketResponse> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getTicketsForUser(User user) {
        List<Ticket> tickets;
        
        switch (user.getRole()) {
            case CLIENT:
                tickets = ticketRepository.findByReporterId(user.getId());
                break;
            case DEV:
                tickets = ticketRepository.findByAssigneeId(user.getId());
                break;
            default: // ADMIN
                tickets = ticketRepository.findAll();
        }
        
        return tickets.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getTicketsByProject(Long projectId) {
        return ticketRepository.findByProjectId(projectId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getKanbanTickets(Long devId) {
        List<TicketStatus> kanbanStatuses = List.of(
                TicketStatus.IN_PROGRESS,
                TicketStatus.QA,
                TicketStatus.QA_RETURNED,
                TicketStatus.APPROVED
        );
        return ticketRepository.findKanbanTickets(devId, kanbanStatuses).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public TicketResponse getTicketById(Long id) {
        Ticket ticket = findById(id);
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse createTicket(TicketRequest request, User reporter) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));

        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType())
                .status(TicketStatus.NEW)
                .priority(request.getPriority())
                .project(project)
                .reporter(reporter)
                .build();

        // Calcular SLA automático para bugs
        if (request.getType() == TicketType.BUG) {
            ticket.setSlaDeadline(calculateSlaDeadline(request.getPriority()));
        }

        ticket = ticketRepository.save(ticket);
        
        // Registrar en historial
        saveHistory(ticket, null, TicketStatus.NEW, "Ticket creado", reporter);

        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse updateStatus(Long ticketId, TicketStatusUpdate update, User changedBy) {
        Ticket ticket = findById(ticketId);
        TicketStatus oldStatus = ticket.getStatus();
        TicketStatus newStatus = update.getNewStatus();

        // Validar transición de estado según el flujo BPMN
        validateStatusTransition(ticket, newStatus, changedBy);

        ticket.setStatus(newStatus);

        // Actualizar timestamps según el nuevo estado
        if (newStatus == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(LocalDateTime.now());
        } else if (newStatus == TicketStatus.CLOSED) {
            ticket.setClosedAt(LocalDateTime.now());
        }

        ticket = ticketRepository.save(ticket);
        saveHistory(ticket, oldStatus, newStatus, update.getComment(), changedBy);

        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse assignTicket(Long ticketId, Long assigneeId, User assignedBy) {
        Ticket ticket = findById(ticketId);
        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new RuntimeException("Desarrollador no encontrado"));

        if (assignee.getRole() != Role.DEV) {
            throw new RuntimeException("Solo se puede asignar a desarrolladores");
        }

        ticket.setAssignee(assignee);
        
        // Si está en NEW o APPROVED, pasar a IN_PROGRESS
        if (ticket.getStatus() == TicketStatus.NEW || ticket.getStatus() == TicketStatus.APPROVED) {
            TicketStatus oldStatus = ticket.getStatus();
            ticket.setStatus(TicketStatus.IN_PROGRESS);
            saveHistory(ticket, oldStatus, TicketStatus.IN_PROGRESS, 
                    "Asignado a " + assignee.getName(), assignedBy);
        }

        ticket = ticketRepository.save(ticket);
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse addQuote(Long ticketId, TicketQuoteRequest quoteRequest, User quotedBy) {
        Ticket ticket = findById(ticketId);

        if (ticket.getType() != TicketType.FEATURE) {
            throw new RuntimeException("Solo se pueden cotizar features");
        }

        ticket.setQuotedHours(quoteRequest.getQuotedHours());
        ticket.setQuotedCost(quoteRequest.getQuotedCost());
        
        TicketStatus oldStatus = ticket.getStatus();
        ticket.setStatus(TicketStatus.PENDING_APPROVAL);
        
        ticket = ticketRepository.save(ticket);
        saveHistory(ticket, oldStatus, TicketStatus.PENDING_APPROVAL, 
                "Cotizado: " + quoteRequest.getQuotedHours() + " horas, $" + quoteRequest.getQuotedCost(), 
                quotedBy);

        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse approveQuote(Long ticketId, User approvedBy) {
        Ticket ticket = findById(ticketId);

        if (ticket.getStatus() != TicketStatus.PENDING_APPROVAL) {
            throw new RuntimeException("El ticket no está pendiente de aprobación");
        }

        TicketStatus oldStatus = ticket.getStatus();
        ticket.setStatus(TicketStatus.APPROVED);
        
        // Calcular SLA basado en horas cotizadas (1 hora = 1 día hábil aprox)
        if (ticket.getQuotedHours() != null) {
            int days = Math.max(ticket.getQuotedHours().intValue(), 1);
            ticket.setSlaDeadline(addBusinessDays(LocalDateTime.now(), days));
        }

        ticket = ticketRepository.save(ticket);
        saveHistory(ticket, oldStatus, TicketStatus.APPROVED, "Presupuesto aprobado por cliente", approvedBy);

        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse rejectQuote(Long ticketId, String reason, User rejectedBy) {
        Ticket ticket = findById(ticketId);

        if (ticket.getStatus() != TicketStatus.PENDING_APPROVAL) {
            throw new RuntimeException("El ticket no está pendiente de aprobación");
        }

        TicketStatus oldStatus = ticket.getStatus();
        ticket.setStatus(TicketStatus.REJECTED);
        ticket.setClosedAt(LocalDateTime.now());

        ticket = ticketRepository.save(ticket);
        saveHistory(ticket, oldStatus, TicketStatus.REJECTED, "Rechazado: " + reason, rejectedBy);

        return toResponse(ticket);
    }

    // === Helper Methods ===

    private Ticket findById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado con ID: " + id));
    }

    private LocalDateTime calculateSlaDeadline(Priority priority) {
        int businessDays = switch (priority) {
            case CRITICAL -> 0; // Mismo día (4 horas)
            case HIGH -> 1;
            case NORMAL -> 3;
            case LOW -> 5;
        };

        LocalDateTime deadline = addBusinessDays(LocalDateTime.now(), businessDays);
        
        // Para críticos, añadir solo 4 horas
        if (priority == Priority.CRITICAL) {
            deadline = LocalDateTime.now().plusHours(4);
        }

        return deadline;
    }

    private LocalDateTime addBusinessDays(LocalDateTime date, int days) {
        LocalDateTime result = date;
        int addedDays = 0;
        
        while (addedDays < days) {
            result = result.plusDays(1);
            if (result.getDayOfWeek() != DayOfWeek.SATURDAY && 
                result.getDayOfWeek() != DayOfWeek.SUNDAY) {
                addedDays++;
            }
        }
        
        return result;
    }

    private void validateStatusTransition(Ticket ticket, TicketStatus newStatus, User user) {
        TicketStatus current = ticket.getStatus();
        Role role = user.getRole();

        // QA_RETURNED requiere comentario obligatorio (se valida en el controller)
        if (newStatus == TicketStatus.QA_RETURNED && role != Role.CLIENT) {
            throw new RuntimeException("Solo el cliente puede marcar como QA Returned");
        }

        // Solo ADMIN puede hacer triaje
        if ((newStatus == TicketStatus.PENDING_APPROVAL || newStatus == TicketStatus.PENDING_INFO) 
                && role != Role.ADMIN) {
            throw new RuntimeException("Solo el PM puede clasificar tickets");
        }

        // No se puede cerrar sin pasar por RESOLVED o QA
        if (newStatus == TicketStatus.CLOSED && 
                current != TicketStatus.RESOLVED && current != TicketStatus.REJECTED) {
            throw new RuntimeException("No se puede cerrar sin resolver primero");
        }
    }

    private void saveHistory(Ticket ticket, TicketStatus oldStatus, TicketStatus newStatus, 
                            String comment, User changedBy) {
        TicketHistory history = TicketHistory.builder()
                .ticket(ticket)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .comment(comment)
                .changedBy(changedBy)
                .build();
        historyRepository.save(history);
    }

    public TicketResponse toResponse(Ticket ticket) {
        // Obtener el último comentario del historial
        String lastComment = historyRepository
                .findTopByTicketIdOrderByChangedAtDesc(ticket.getId())
                .map(TicketHistory::getComment)
                .orElse(null);
        
        return TicketResponse.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .type(ticket.getType())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .slaDeadline(ticket.getSlaDeadline())
                .quotedHours(ticket.getQuotedHours())
                .quotedCost(ticket.getQuotedCost())
                .overdue(ticket.isOverdue())
                .projectId(ticket.getProject().getId())
                .projectName(ticket.getProject().getName())
                .reporterId(ticket.getReporter().getId())
                .reporterName(ticket.getReporter().getName())
                .reporterEmail(ticket.getReporter().getEmail())
                .assigneeId(ticket.getAssignee() != null ? ticket.getAssignee().getId() : null)
                .assigneeName(ticket.getAssignee() != null ? ticket.getAssignee().getName() : null)
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .closedAt(ticket.getClosedAt())
                .commentCount(ticket.getComments() != null ? ticket.getComments().size() : 0)
                .lastStatusComment(lastComment)
                .build();
    }
}
