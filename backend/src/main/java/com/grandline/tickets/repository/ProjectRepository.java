package com.grandline.tickets.repository;

import com.grandline.tickets.model.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    List<Project> findByActiveTrue();
    
    List<Project> findByClientOwnerIdAndActiveTrue(Long clientOwnerId);
    
    List<Project> findByClientOwnerId(Long clientOwnerId);
    
    boolean existsByClientCode(String clientCode);
}
