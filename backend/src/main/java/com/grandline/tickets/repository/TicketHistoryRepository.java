package com.grandline.tickets.repository;

import com.grandline.tickets.model.entity.TicketHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {
    
    List<TicketHistory> findByTicketIdOrderByChangedAtDesc(Long ticketId);
    
    Optional<TicketHistory> findTopByTicketIdOrderByChangedAtDesc(Long ticketId);
}
