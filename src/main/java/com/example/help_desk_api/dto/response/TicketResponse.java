package com.example.help_desk_api.dto.response;
import com.example.help_desk_api.enums.Priority;
import com.example.help_desk_api.enums.TicketStatus;
import java.time.LocalDateTime;

public class TicketResponse {

    private Long id;
    private String title;
    private String description;
    private TicketStatus status;
    private Priority priority;
    private Long requesterId;
    private Long assignedAgentId;
    private LocalDateTime createdAt;
    private LocalDateTime dueAt;

    public TicketResponse() {
    }

    public TicketResponse(Long id, String title, String description,
                          TicketStatus status, Priority priority,
                          Long requesterId, Long assignedAgentId,
                          LocalDateTime createdAt, LocalDateTime dueAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.requesterId = requesterId;
        this.assignedAgentId = assignedAgentId;
        this.createdAt = createdAt;
        this.dueAt = dueAt;
    }

    public Long getId() { 
        return id; 
    }
    public String getTitle() { 
        return title; 
    }
    public String getDescription() {
         return description;
    }
    public TicketStatus getStatus() {
         return status; 
    }
    public Priority getPriority() {
         return priority; 
    }
    public Long getRequesterId() {
         return requesterId;
    }
    public Long getAssignedAgentId() {
         return assignedAgentId; 
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getDueAt() {
         return dueAt; 
    }
}