package com.example.help_desk_api.mapper;

import com.example.help_desk_api.document.ActivityEvent;
import com.example.help_desk_api.dto.response.ActivityResponse;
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