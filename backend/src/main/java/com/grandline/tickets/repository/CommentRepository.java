package com.grandline.tickets.repository;

import com.grandline.tickets.model.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByTicketIdOrderByCreatedAtDesc(Long ticketId);
    
    List<Comment> findByTicketIdAndIsInternalFalseOrderByCreatedAtDesc(Long ticketId);
    
    List<Comment> findByUserId(Long userId);
}
