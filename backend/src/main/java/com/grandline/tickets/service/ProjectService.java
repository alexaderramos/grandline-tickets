package com.grandline.tickets.service;

import com.grandline.tickets.dto.project.ProjectResponse;
import com.grandline.tickets.model.entity.Project;
import com.grandline.tickets.model.entity.User;
import com.grandline.tickets.model.enums.Role;
import com.grandline.tickets.model.enums.TicketStatus;
import com.grandline.tickets.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ProjectResponse> getProjectsForUser(User user) {
        List<Project> projects;
        
        if (user.getRole() == Role.CLIENT) {
            projects = projectRepository.findByClientOwnerIdAndActiveTrue(user.getId());
        } else {
            projects = projectRepository.findByActiveTrue();
        }
        
        return projects.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado con ID: " + id));
    }

    public ProjectResponse toResponse(Project project) {
        int ticketCount = project.getTickets() != null ? project.getTickets().size() : 0;
        int openTicketCount = project.getTickets() != null 
                ? (int) project.getTickets().stream()
                    .filter(t -> t.getStatus() != TicketStatus.CLOSED && t.getStatus() != TicketStatus.RESOLVED)
                    .count()
                : 0;

        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .clientCode(project.getClientCode())
                .description(project.getDescription())
                .active(project.getActive())
                .clientOwnerId(project.getClientOwner() != null ? project.getClientOwner().getId() : null)
                .clientOwnerName(project.getClientOwner() != null ? project.getClientOwner().getName() : null)
                .ticketCount(ticketCount)
                .openTicketCount(openTicketCount)
                .createdAt(project.getCreatedAt())
                .build();
    }
}
