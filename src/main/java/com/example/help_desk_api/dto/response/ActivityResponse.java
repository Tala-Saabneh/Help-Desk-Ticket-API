package com.example.help_desk_api.dto.response;

import com.example.help_desk_api.enums.ActivityType;
import java.time.LocalDateTime;

public class ActivityResponse {

    private String id;
    private Long ticketId;
    private Long actorId;
    private ActivityType activityType;
    private String description;
    private LocalDateTime createdAt;

    public ActivityResponse() {
    }

    public ActivityResponse(String id, Long ticketId, Long actorId,
                            ActivityType activityType, String description,
                            LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.actorId = actorId;
        this.activityType = activityType;
        this.description = description;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public Long getTicketId() { return ticketId; }
    public Long getActorId() { return actorId; }
    public ActivityType getActivityType() { return activityType; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}