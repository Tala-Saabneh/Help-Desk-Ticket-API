package com.example.help_desk_api.repository;

import com.example.help_desk_api.document.ActivityEvent;
import com.example.help_desk_api.enums.ActivityType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ActivityRepository extends MongoRepository<ActivityEvent, String> {

    List<ActivityEvent> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

    // Checks whether a warning already exists for this ticket.
    boolean existsByTicketIdAndActivityType( Long ticketId, ActivityType activityType);
}