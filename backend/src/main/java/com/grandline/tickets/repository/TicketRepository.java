package com.grandline.tickets.repository;

import com.grandline.tickets.model.entity.Ticket;
import com.grandline.tickets.model.enums.TicketStatus;
import com.grandline.tickets.model.enums.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByProjectId(Long projectId);
    
    List<Ticket> findByReporterId(Long reporterId);
    
    List<Ticket> findByAssigneeId(Long assigneeId);
    
    List<Ticket> findByStatus(TicketStatus status);
    
    List<Ticket> findByType(TicketType type);
    
    List<Ticket> findByAssigneeIdAndStatusIn(Long assigneeId, List<TicketStatus> statuses);
    
    // Tickets vencidos (SLA expirado)
    @Query("SELECT t FROM Ticket t WHERE t.slaDeadline < :now AND t.status NOT IN ('CLOSED', 'RESOLVED')")
    List<Ticket> findOverdueTickets(@Param("now") LocalDateTime now);
    
    // Tickets por proyecto y estado
    List<Ticket> findByProjectIdAndStatus(Long projectId, TicketStatus status);
    
    // Contar tickets por estado
    @Query("SELECT t.status, COUNT(t) FROM Ticket t WHERE t.project.id = :projectId GROUP BY t.status")
    List<Object[]> countByStatusForProject(@Param("projectId") Long projectId);
    
    // Contar tickets por asignado
    @Query("SELECT t.assignee.id, COUNT(t) FROM Ticket t WHERE t.status NOT IN ('CLOSED', 'RESOLVED') GROUP BY t.assignee.id")
    List<Object[]> countOpenTicketsByAssignee();
    
    // Tickets pendientes de aprobación para un cliente
    List<Ticket> findByReporterIdAndStatus(Long reporterId, TicketStatus status);
    
    // Tickets para el Kanban del desarrollador
    @Query("SELECT t FROM Ticket t WHERE t.assignee.id = :devId AND t.status IN :statuses ORDER BY t.priority, t.slaDeadline")
    List<Ticket> findKanbanTickets(@Param("devId") Long devId, @Param("statuses") List<TicketStatus> statuses);
    
    // Métricas: tasa de retorno por desarrollador
    @Query("SELECT t.assignee.id, t.assignee.name, " +
           "SUM(CASE WHEN t.status = 'QA_RETURNED' THEN 1 ELSE 0 END), " +
           "COUNT(t) " +
           "FROM Ticket t WHERE t.assignee IS NOT NULL GROUP BY t.assignee.id, t.assignee.name")
    List<Object[]> getQaReturnRateByDeveloper();
}
