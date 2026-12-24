package com.example.help_desk_api.service;

import com.example.help_desk_api.dto.request.CreateTicketRequest;
import com.example.help_desk_api.entity.Ticket;
import com.example.help_desk_api.entity.User;
import com.example.help_desk_api.enums.ActivityType;
import com.example.help_desk_api.enums.Priority;
import com.example.help_desk_api.enums.TicketStatus;
import com.example.help_desk_api.enums.UserRole;
import com.example.help_desk_api.event.TicketActivityEvent;
import com.example.help_desk_api.repository.TicketCommentRepository;
import com.example.help_desk_api.repository.TicketRepository;
import com.example.help_desk_api.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TicketCommentRepository commentRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TicketService ticketService;


    // ==================== Create Ticket Test ====================

    // Tests successful ticket creation.
    @Test
    void createTicketSuccessfully() {

        User requester = new User(
                "Tala",
                "tala@example.com",
                UserRole.REQUESTER
        );

        requester.setId(1L);

        CreateTicketRequest request = new CreateTicketRequest();
        request.setTitle("Login Problem");
        request.setDescription("Cannot log in to my account");
        request.setPriority(Priority.HIGH);

        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = ticketService.createTicket(request, 1L);

        assertNotNull(result);
        assertEquals("Login Problem", result.getTitle());
        assertEquals(TicketStatus.OPEN, result.getStatus());
        assertEquals(Priority.HIGH, result.getPriority());
        assertEquals(requester, result.getRequester());
        assertNotNull(result.getDueAt());

        verify(ticketRepository).save(any(Ticket.class));

        verify(eventPublisher).publishEvent(
                any(TicketActivityEvent.class)
        );
    }


    // ==================== Claim Ticket Test ====================

    // Tests successful ticket claiming by an agent.
    @Test
    void claimTicketSuccessfully() {

        User agent = new User(
                "Agent",
                "agent@example.com",
                UserRole.AGENT
        );

        agent.setId(2L);

        Ticket ticket = new Ticket();
        ticket.setStatus(TicketStatus.OPEN);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(agent));

        when(ticketRepository.findById(10L))
                .thenReturn(Optional.of(ticket));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = ticketService.claimTicket(10L, 2L);

        assertNotNull(result);
        assertEquals(agent, result.getAssignedAgent());
        assertEquals(TicketStatus.OPEN, result.getStatus());

        verify(ticketRepository).save(ticket);

        verify(eventPublisher).publishEvent(
                any(TicketActivityEvent.class)
        );
    }
}