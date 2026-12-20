package com.example.help_desk_api.repository;

import com.example.help_desk_api.entity.Ticket;
import com.example.help_desk_api.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Finds unresolved tickets whose due date has passed.
    List<Ticket> findByStatusInAndDueAtBefore(List<TicketStatus> statuses, LocalDateTime now);
}