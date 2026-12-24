
package com.example.help_desk_api.repository;

import com.example.help_desk_api.entity.Ticket;
import com.example.help_desk_api.enums.Priority;
import com.example.help_desk_api.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatusInAndDueAtBefore(
            List<TicketStatus> statuses,
            LocalDateTime now
    );

    @Query("""
            SELECT t FROM Ticket t
            WHERE (:status IS NULL OR t.status = :status)
            AND (:priority IS NULL OR t.priority = :priority)
            """)
    Page<Ticket> findByFilters(
            @Param("status") TicketStatus status,
            @Param("priority") Priority priority,
            Pageable pageable
    );
}
