package com.example.help_desk_api.event;

import com.example.help_desk_api.document.ActivityEvent;
import com.example.help_desk_api.repository.ActivityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ActivityEventListener {

    private static final Logger logger = LoggerFactory.getLogger(ActivityEventListener.class);

    private final ActivityRepository activityRepository;

    public ActivityEventListener(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    // Saves the activity in MongoDB only after SQL Server commits successfully.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleActivityEvent(TicketActivityEvent event) {

        try {
            ActivityEvent activity = new ActivityEvent(
                    null,
                    event.getTicketId(),
                    event.getActorId(),
                    event.getActivityType(),
                    event.getDescription(),
                    event.getCreatedAt()
            );

            activityRepository.save(activity);

        } catch (Exception ex) {
            // Logs the failure without exposing database credentials or details.
            logger.error("Failed to save ticket activity for ticket ID {}",event.getTicketId());
        }
    }
}