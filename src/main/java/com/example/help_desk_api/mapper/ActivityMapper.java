package com.example.helpdesk.mapper;

import com.example.helpdesk.document.ActivityEvent;
import com.example.helpdesk.dto.response.ActivityResponse;
import org.springframework.stereotype.Component;

@Component
public class ActivityMapper {

    public ActivityResponse toResponse(ActivityEvent event) {

        return new ActivityResponse(
                event.getId(),
                event.getTicketId(),
                event.getActorId(),
                event.getActivityType(),
                event.getDescription(),
                event.getCreatedAt()
        );
    }
}