package com.grandline.tickets.controller;

import com.grandline.tickets.dto.ticket.*;
import com.grandline.tickets.model.entity.User;
import com.grandline.tickets.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    public ResponseEntity<List<TicketResponse>> getTickets(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ticketService.getTicketsForUser(user));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TicketResponse>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TicketResponse>> getTicketsByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(ticketService.getTicketsByProject(projectId));
    }

    @GetMapping("/kanban")
    @PreAuthorize("hasRole('DEV')")
    public ResponseEntity<List<TicketResponse>> getKanbanTickets(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ticketService.getKanbanTickets(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody TicketRequest request,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.createTicket(request, user));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TicketResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TicketStatusUpdate update,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(ticketService.updateStatus(id, update, user));
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TicketResponse> assignTicket(
            @PathVariable Long id,
            @Valid @RequestBody AssignTicketRequest request,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(ticketService.assignTicket(id, request.getAssigneeId(), user));
    }

    @PostMapping("/{id}/quote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TicketResponse> addQuote(
            @PathVariable Long id,
            @Valid @RequestBody TicketQuoteRequest request,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(ticketService.addQuote(id, request, user));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<TicketResponse> approveQuote(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(ticketService.approveQuote(id, user));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<TicketResponse> rejectQuote(
            @PathVariable Long id,
            @RequestBody(required = false) String reason,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(ticketService.rejectQuote(id, reason != null ? reason : "Sin motivo especificado", user));
    }
}
