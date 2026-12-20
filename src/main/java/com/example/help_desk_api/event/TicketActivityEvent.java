package com.example.help_desk_api.event;
import com.example.help_desk_api.enums.ActivityType;
import java.time.LocalDateTime;
public class TicketActivityEvent {

    private final Long ticketId;
    private final Long actorId;
    private final ActivityType activityType;
    private final String description;
    private final LocalDateTime createdAt;

    public TicketActivityEvent(Long ticketId, Long actorId,
                               ActivityType activityType,
                               String description,
                               LocalDateTime createdAt) {
        this.ticketId = ticketId;
        this.actorId = actorId;
        this.activityType = activityType;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public Long getActorId() {
        return actorId;
    }

    public ActivityType getActivityType() {
        return activityType;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}