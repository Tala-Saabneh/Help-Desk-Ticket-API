package com.example.helpdesk.repository;

import com.example.helpdesk.entity.Ticket;
import com.example.helpdesk.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Finds unresolved tickets whose due date has passed.
    List<Ticket> findByStatusInAndDueAtBefore(List<TicketStatus> statuses, LocalDateTime now);
}