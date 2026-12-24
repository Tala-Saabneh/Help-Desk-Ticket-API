
package com.example.help_desk_api.scheduler;

import com.example.help_desk_api.document.ActivityEvent;
import com.example.help_desk_api.entity.Ticket;
import com.example.help_desk_api.enums.ActivityType;
import com.example.help_desk_api.enums.TicketStatus;
import com.example.help_desk_api.repository.ActivityRepository;
import com.example.help_desk_api.repository.TicketRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class TicketScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(TicketScheduler.class);

    private final TicketRepository ticketRepository;
    private final ActivityRepository activityRepository;

    public TicketScheduler(TicketRepository ticketRepository,
                           ActivityRepository activityRepository) {
        this.ticketRepository = ticketRepository;
        this.activityRepository = activityRepository;
    }

    // Checks overdue tickets every configured period.
    @Scheduled(fixedDelayString = "${ticket.scheduler.fixed-delay:60000}")
    public void checkOverdueTickets() {

        logger.info("Scheduler started checking overdue tickets");

        List<Ticket> overdueTickets =
                ticketRepository.findByStatusInAndDueAtBefore(
                        List.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS),
                        LocalDateTime.now()
                );

        logger.info("Found {} overdue tickets", overdueTickets.size());

        // Checks each overdue ticket.
        for (Ticket ticket : overdueTickets) {

            try {
                boolean warningExists =
                        activityRepository.existsByTicketIdAndActivityType(
                                ticket.getId(),
                                ActivityType.WARNING
                        );

                // Saves a warning only if one does not already exist.
                if (!warningExists) {

                    ActivityEvent warning = new ActivityEvent(
                            null,
                            ticket.getId(),
                            null,
                            ActivityType.WARNING,
                            "Ticket passed its due date",
                            LocalDateTime.now()
                    );

                    activityRepository.save(warning);

                    logger.info(
                            "WARNING saved successfully for ticket ID {}",
                            ticket.getId()
                    );

                } else {
                    logger.info(
                            "WARNING already exists for ticket ID {}",
                            ticket.getId()
                    );
                }

            } catch (Exception ex) {

                // Logs the full exception so the next scheduled run can retry.
                logger.error(
                        "Failed to save warning for ticket ID {}",
                        ticket.getId(),
                        ex
                );
            }
        }
    }
}
