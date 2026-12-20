package com.example.helpdesk.repository;

import com.example.helpdesk.document.ActivityEvent;
import com.example.helpdesk.enums.ActivityType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ActivityRepository extends MongoRepository<ActivityEvent, String> {

    List<ActivityEvent> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

    // Checks whether a warning already exists for this ticket.
    boolean existsByTicketIdAndActivityType( Long ticketId, ActivityType activityType);
}