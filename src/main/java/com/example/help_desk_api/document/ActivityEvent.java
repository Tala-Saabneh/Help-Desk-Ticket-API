package com.example.help_desk_api.document;

import com.example.help_desk_api.enums.ActivityType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "ticket_activities")
public class ActivityEvent {

    @Id
    private final String id;

    private final Long ticketId;
    private final Long actorId;
    private final ActivityType activityType;
    private final String description;
    private final LocalDateTime createdAt;

    public ActivityEvent(String id, Long ticketId, Long actorId,
                         ActivityType activityType, String description,
                         LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.actorId = actorId;
        this.activityType = activityType;
        this.description = description;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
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